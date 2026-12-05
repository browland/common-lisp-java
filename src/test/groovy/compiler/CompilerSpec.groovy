package compiler

import spock.lang.Specification

import java.nio.file.Files
import java.nio.file.Path

class CompilerSpec extends Specification {

    def "failure tests"() {
        when:
        compile(program)

        then:
        thrown(IllegalArgumentException)

        where:
        program || _
        "(defvar *x* 1) (defvar *x* 2)"                    || _
        "(setq x 1)"                                       || _
        "(block (+ 1 1))"                                  || _
        "(block 1)"                                        || _
        "(defun foo () (go start)) (tagbody start (foo))"  || _
        // TODO add a failure-mode test for a 'go' issued from within a closure which is evaluated after the tagbody has exited
        //      (probably needs funcall to be impl'd).
    }

    def "compilation tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                              || expectedResult
        "(1+ 1)"                                             || "2"
        "(defvar two (+ 1 1)) (if t two (+ 1 2))"            || "2"
        "(defvar *x* 2) (if nil nil *x*)"                    || "2"
        "(defvar *x* 1) (setq *x* 2) *x*"                    || "2"
        "(defvar hello-world 1) hello-world"                 || "1"
    }

    def "symbol tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                              || expectedResult
        "nil"                                                || "nil"
        "t"                                                  || "t"
        "'hello-world"                                       || "hello-world"
    }

    def "let tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                              || expectedResult
        "(let ((x 1)) (+ x 1))"                              || "2"
        "(let ((x 1)) (let ((y 2)) (+ x y)))"                || "3"
        "(let ((x 1)) (setq x 2) x)"                         || "2"
    }

    def "add tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                              || expectedResult
        "(+ 1 2)"                                            || "3"
        "(+ 1 2)"                                            || "3"
        "(+ 1 (+ 1 2))"                                      || "4"
    }

    def "gt tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                              || expectedResult
        "(> 2 1)"                                            || "t"
        "(> 1 2)"                                            || "nil"
    }

    def "lt tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                              || expectedResult
        "(< 2 1)"                                            || "nil"
        "(< 1 2)"                                            || "t"
    }

    def "integer tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                              || expectedResult
        "2"                                                  || "2"
        "-2"                                                 || "-2"
    }

    def "float tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                              || expectedResult
        "1.1"                                                || "1.100000"
    }

    def "division tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                              || expectedResult
        "(/ 10 5)"                                           || "2.000000"
        "(/ 5 2)"                                            || "2.500000"
    }

    def "floor tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                              || expectedResult
        "(floor 1.1)"                                        || "1"
        "(floor 1)"                                          || "1"
    }

    def "string tests"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program                                              || expectedResult
        "\"hello world\""                                    || "\"hello world\""
        "(subseq \"hello world\" 2 5)"                       || "\"llo\""
        "(subseq \"hello world\" 2)"                         || "\"llo world\""
        "(string= \"hello\" \"hello\")"                      || "t"
        "(string= \"hello\" \"hello1\")"                     || "nil"
        "(parse-integer \"2\")"                              || "2"
        "(%char-at \"hello\" 1)"                             || "#\\e"
        "(%str-len \"hello\")"                               || "5"
        "(defvar *str* \"hello\") *str*"                     || "\"hello\""
    }

    def "conditionals tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                              || expectedResult
        "(if t 1 2)"                                         || "1"
        "(if nil 1 2)"                                       || "2"
        "(+ 1 (if t 1 2))"                                   || "2"
        "(if t 'true)"                                       || "true"
        "(if 1 'true)"                                       || "true"
        "(if nil 'neverseethis)"                             || "nil"
        "(if '(1) 'true 'false)"                             || "true"
        "(not t)"                                            || "nil"
        "(not nil)"                                          || "t"
    }

    def "and macro tests"() {
        when:
        compile(program, true)

        then:
        run() ==  expectedResult

        where:
        program                     || expectedResult
        "(and t t)"                 || "t"
        "(and nil nil)"             || "nil"
        "(and t nil)"               || "nil"
        "(and nil t)"               || "nil"
        "(and nil nil nil)"         || "nil"
        "(and t nil nil)"           || "nil"
        "(and nil t nil)"           || "nil"
        "(and nil nil t)"           || "nil"
        "(and t t nil)"             || "nil"
        "(and nil t t)"             || "nil"
        "(and t t t)"               || "t"
        "(and (eq 1 1) (eq 2 2))"   || "t"
        "(and (eq 1 2) (eq 2 2))"   || "nil"
        "(and (eq 1 1) (eq 1 2))"   || "nil"
    }

    // This previous version of tests below is causing a bug where we try to find the 'quote' symbol at runtime, but
    // quote is a special form, not a runtime function.
    // "(or '(t t))"                 || "t"
    def "or macro tests"() {
        when:
        compile(program, true)

        then:
        run() ==  expectedResult

        where:
        program                    || expectedResult
        "(or t t)"                 || "t"
        "(or nil nil)"             || "nil"
        "(or t nil)"               || "t"
        "(or nil t)"               || "t"
        "(or nil nil nil)"         || "nil"
        "(or t nil nil)"           || "t"
        "(or nil t nil)"           || "t"
        "(or nil nil t)"           || "t"
        "(or t t nil)"             || "t"
        "(or nil t t)"             || "t"
        "(or t t t)"               || "t"
        "(or (eq 1 1) (eq 1 2))"   || "t"
        "(or (eq 1 2) (eq 1 1))"   || "t"
        "(or (eq 1 1) (eq 2 2))"   || "t"
        "(or (eq 1 2) (eq 1 3))"   || "nil"
    }

    def "cons and list tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                                   || expectedResult
        "(cons 1 2)"                                              || "(1 . 2)"
        "(cons 1 (cons 1 2))"                                     || "(1 . (1 . 2))"
        "(cons (+ 1 2) (+ 2 1))"                                  || "(3 . 3)"
        "(list 1 2)"                                              || "(1 . (2 . nil))"
        "(list 1 2 3)"                                            || "(1 . (2 . (3 . nil)))"
        "(let ((x 1) (y 2)) (list x y))"                          || "(1 . (2 . nil))"
        "(cdr (list 1 2 3))"                                      || "(2 . (3 . nil))"
        "(mapcar (function 1+) (list 1 2))"                       || "(2 . (3 . nil))"
        "(mapcar (function 1+) (list 1 2 3 4 5 6 7 8 9 10 11))"   || "(2 . (3 . (4 . (5 . (6 . (7 . (8 . (9 . (10 . (11 . (12 . nil)))))))))))"
        "(mapcar #'1+ (list 1 2))"                                || "(2 . (3 . nil))"
        "'(:foo 1)"                                               || "(:foo . (1 . nil))"
        "'((:foo 1))"                                             || "((:foo . (1 . nil)) . nil)"
        "'((:foo 1) (:bar 2))"                                    || "((:foo . (1 . nil)) . ((:bar . (2 . nil)) . nil))"
        "'()"                                                     || "(nil . nil)"
        "(cons 1 '())"                                            || "(1 . nil)"
        "(nth 0 '(1 2 3))"                                        || "1"
        "(nth 1 '(1 2 3))"                                        || "2"
        "(nth 2 '(1 2 3))"                                        || "3"
        "(nth 3 '(1 2 3))"                                        || "nil"
    }

    def "rplaca tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                            || expectedResult
        "(defvar *x* '(1 2 3)) (rplaca *x* 2) (car *x*)"   || "2"
        "(defvar *x* '(1 2 3)) (rplaca *x* 2) *x*"         || "(2 . (2 . (3 . nil)))"
    }

    def "rplacd tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                             || expectedResult
        "(defvar *x* (cons 1 2)) (rplacd *x* 1) (cdr *x*)"  || "1"
        "(defvar *x* (cons 1 2)) (rplacd *x* 1) *x*"        || "(1 . 1)"
    }

    def "assoc tests"() {
        when:
        compile(program)

        then:
        run() ==  expectedResult

        where:
        program                                                   || expectedResult
        "(assoc :foo '((:foo 1) (:bar 2)))"                       || "(:foo . (1 . nil))"
        "(assoc 1 '((1 1) (2 2)))"                                || "(1 . (1 . nil))"
        "(assoc :bar '((:foo 1) (:bar 2)))"                       || "(:bar . (2 . nil))"
        "(assoc :baz '((:foo 1) (:bar 2)))"                       || "nil"
        "(defvar *x* '((:foo 1) (:bar 2))) (assoc :foo *x*)"      || "(:foo . (1 . nil))"
        "(assoc 1 '())"                                           || "nil"
    }

    def "lambda tests"() {
        when:
        compile(program)

        then:
        checkContains ? run().contains(expectedResult) : run() == expectedResult

        where:
        program                                              || expectedResult     || checkContains
        "((lambda () 1))"                                    || "1"                || false
        "(lambda (x) (+ x 1))"                               || "(lambda (x) ())"  || true
        "((lambda (x) (+ x 1)) 1)"                           || "2"                || false
        "((lambda (x) (setq x 2) (+ x 1)) 1)"                || "3"                || false
        "((lambda (x y) (+ x y)) 1 2)"                       || "3"                || false
        "(let ((x 1)) ((lambda (y) (+ x y)) 2))"             || "3"                || false
        "(let ((x 1) (y 2)) ((lambda () (+ x y))))"          || "3"                || false
        "(let ((x 1)) ((lambda () (+ 1 1) (+ 1 x))))"        || "2"                || false
        "(defvar *x* 1) ((lambda (y) (+ y *x*)) 2)"          || "3"                || false
        "((lambda (x) (if x 'true 'false)) t)"               || "true"             || false
        "(defmacro foo () 1) ((lambda () (+ (foo) 1)))"      || "2"                || false
        "((lambda () (let ((x 1)) (+ x 1))))"                || "2"                || false
        // TODO test for captured variable but it's also shadowed by an inner let, and both vars are in use
    }

    def "function tests"() {
        when:
        compile(program)

        then:
        checkContains ? run().contains(expectedResult) : run() == expectedResult

        where:
        program                                              || expectedResult               || checkContains
        "(defun foo () 2) (foo)"                             || "2"                          || false
        "(defun foo () (+ 1 1)) (if t (foo) (+ 1 2))"        || "2"                          || false
        "(defun first (x y) x) (first 1 2)"                  || "1"                          || false
        "(defun adder (x y) (+ x y)) (adder 1 2)"            || "3"                          || false
        "(function +)"                                       || "#<FUNCTION +>"              || false
        "#'+"                                                || "#<FUNCTION +>"              || false
        "(function (lambda (x) (if x 'true 'false)))"        || "#<FUNCTION (lambda (x) ())" || true
        "(let ((x 1)) ((lambda () (+ 1 x))))"                || "2"                          || false
        "(let ((x 1)) ((lambda () (+ 1 1))) x)"              || "1"                          || false
        "(let ((x 1)) #'(lambda () (+ 1 1)) x)"              || "1"                          || false
        "(defvar x 10) (defun test (x) x) (test 9)"          || "9"                          || false
        "(defun foo () (let ((x 1)) (+ x 1))) (foo)"         || "2"                          || false
        "(defun foo (a) (let ((x 1)) (+ x 1))) (foo 3)"      || "2"                          || false

    }

    def "block tests"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program || expectedResult
        "(block foo (return-from foo))"                      || "nil"
        "(block foo (return-from foo 1))"                    || "1"
        "(block nil (return-from nil 1))"                    || "1"
    }

    def "tagbody tests"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program || expectedResult
        "(let ((x 1)) (tagbody (go end) (setq x 2) end) x)"                                       || "1"
        "(let ((x 1)) (tagbody (go end) (setq x (+ x 1)) end (setq x (+ x 2))) x)"                || "3"
        "(let ((i 0)) (tagbody start (if (eq i 3) (go end) (setq i (+ i 1))) (go start) end) i)"  || "3"
        "(tagbody start (+ 1 (go end)) end)"                                                      || "nil"
    }

    def "eq tests"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program || expectedResult
        "(eq 1 1) "                                       || "t"
        "(eq 1 2) "                                       || "nil"
        "(eq (cons 1 2) (cons 2 1)) "                     || "nil"
        "(let ((x (cons 1 2))) (eq x x))"                 || "t"
        "(let ((x (cons 1 2)) (y (cons 1 2))) (eq x y))"  || "nil"
    }

    def "block and tagbody tests"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program || expectedResult
        "(block foo (tagbody start (return-from foo 7)))"  || "7"
    }

    def "quote tests"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program                  || expectedResult
//        "'nil"                   || "nil"
//        "'1"                     || "1"
//        "'(1 2 3)"               || "(1 . (2 . (3 . nil)))"
//        "(defvar *x* 1) '(*x*)"  || "(*x* . nil)"
//        "'(x)"                   || "(x . nil)"
//        "'done"                  || "done"
        "'(+ 1 1) (+ 1 1)"       || "2"
    }

    def "incf tests"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program                                              || expectedResult
        "(defvar *x* 1) (incf *x*) *x*"                      || "2"
        "(let ((x 1)) (incf x) x)"                           || "2"
        "(defvar *x* 1) (incf *x* 2) *x*"                    || "3"
        "(let ((x 1)) (incf x 2) x)"                         || "3"
        "(defvar *x* 1) (incf *x* (+ 1 1)) *x*"              || "3"
        "(let ((x 1)) (incf x (+ 1 1)) x)"                   || "3"
    }

    def "mod tests"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program           || expectedResult
        "(mod 18 100)"    || "18"
        "(mod 118 100)"   || "18"
        "(mod -18 100)"   || "82"
        "(mod -118 100)"  || "82"
    }

    def "macro tests"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program                                              || expectedResult
        "(defmacro testing (x y) `(+ ,x ,y)) (testing 1 2)"  || "3"
    }

    def "keyword tests"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program                                               || expectedResult
        ":foo"                                                || ":foo"
        "(eq :foo :foo)"                                      || "t"
        "(defun checker (sym) (eq sym :foo)) (checker :foo)"  || "t"
    }

    def "open test"() {
        when:
        def tmpPath = Files.createTempFile("CompilerSpec", "tmp")
        compile("(let ((in (open \"${tmpPath}\"))) in)")
        def result = run()

        then:
        result.matches("#<STREAM 0x.*>")
        Files.delete(tmpPath);
    }

    def "close test"() {
        when:
        def tmpPath = Files.createTempFile("CompilerSpec", "tmp")
        compile("(let ((in (open \"${tmpPath}\"))) (close in))")
        def result = run()

        then:
        result.matches("t")
        Files.delete(tmpPath);
    }

    def "read-line test"() {
        when:
        def tmpPath = Files.createTempFile("CompilerSpec", "tmp")
        Files.write(tmpPath, List.of("hello world"))
        compile("(let ((in (open \"${tmpPath}\")) (line nil)) (setq line (read-line in nil)) (close in) line)")
        def result = run()

        then:
        result == "\"hello world\""
        Files.delete(tmpPath);
    }

    def "with-open-file test"() {
        when:
        def tmpPath = Files.createTempFile("CompilerSpec", "tmp")
        Files.write(tmpPath, List.of("hello world"))

        def program = """
(defmacro with-open-file (file sref_var &rest forms)
    `(let ((,sref_var (open ,file)))
            ,@forms
            (close ,sref_var)))
            
(let ((str nil))
    (with-open-file "${tmpPath}" in
        (setq str (read-line in)))
    str)
        """
        compile(program)
        def result = run()

        then:
        result == "\"hello world\""
        Files.delete(tmpPath);
    }

    def "read lines in loop test"() {
        when:

        def program = """
(defvar *line* nil)
(defvar *lines* nil)

(defmacro with-open-file (file sref_var &rest forms)
    `(let ((,sref_var (open ,file)))
            ,@forms
            (close ,sref_var)))

(with-open-file "/Users/ben/git/lisp/aoc/2025/1/test.txt" infile
    (block fileLoop
        (tagbody
            top
            (setq *line* (read-line infile nil))
            (if (eq *line* nil)
                (go end) t)
            (setq *lines* (cons *line* *lines*))
            (go top)
            end)))
*lines*
        """
        compile(program)
        def result = run()

        then:
        result == "(\"L82\" . (\"R14\" . (\"L99\" . (\"L1\" . (\"L55\" . (\"R60\" . (\"L5\" . (\"R48\" . (\"L30\" . (\"L68\" . nil))))))))))"
    }

    def "format test"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program                                               || expectedResult
        "(format t \"Hello world\")"                          || "Hello world"
        "(format t \"~S\" \"cruel\" )"                        || "cruel"
        "(format t \"1~S2\" \"cruel\" )"                      || "1cruel2"
        "(format t \"Hello ~S world\" \"cruel\" )"            || "Hello cruel world"
        "(format t \"Hello ~S ~S\" \"cruel\" \"world\" )"     || "Hello cruel world"
    }

    def "funcall test"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program                                               || expectedResult
        "(funcall (lambda () (+ 1 1)))"                       || "2"
        "(let ((x 1)) (funcall (lambda () (+ x 1))))"         || "2"
        "(let ((x 1)) (funcall (lambda (foo) (+ foo 1)) x))"  || "2"
    }

    def "progn test"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program                                               || expectedResult
        "(progn (+ 1 1) (+ 1 2))"                             || "3"
        "(if t (progn (+ 1 1) (+ 1 2)) nil)"                  || "3"
    }

    def "char test"() {
        when:
        compile(program)

        then:
        run() == expectedResult

        where:
        program                                || expectedResult
        "#\\a"                                 || "#\\a"
        "#\\#"                                 || "#\\#"
        "(let ((test1 #\\c)) (eq test1 #\\c))" || "t"
    }

    def compile(String program, boolean loadScripts) {
        // Infer scripts dir from cwd
        Path scriptsPath = Path.of("lisp-sources", "lib")
        if (! Files.exists(scriptsPath)) {
            throw new RuntimeException("Could not find scripts dir (tried " + scriptsPath + ")")
        }

        System.setProperty("LISP_LIB_DIR", scriptsPath.toAbsolutePath().toString())

        Compiler compiler = new Compiler(loadScripts)
        compiler.compile(program)

        // Assemble
        // We use -falign-functions=8 to ensure we can use pointer tagging for our built-in functions.  We could mark
        // each function with __attribute__((aligned(8))) but this seems a cleaner option and less likely to forget
        // a case.  At the cost of a larger executable due to the extra padding needed.
        Process clangProcess = Runtime.getRuntime().exec(new String[] {"clang", "-falign-functions=8", "./src/main/asm/my-asm.s", "./src/main/c/runtime.c"})
        InputStream clangStandardError = clangProcess.getErrorStream()
        InputStreamReader clangStandardErrorReader = new InputStreamReader(clangStandardError)
        BufferedReader clangStandardErrorBufferedReader = new BufferedReader(clangStandardErrorReader)

        String line
        while ((line = clangStandardErrorBufferedReader.readLine()) != null) {
            System.out.println(line)
        }

        int clangExitCode = clangProcess.waitFor()
        if (clangExitCode != 0) {
            System.out.println("assemble step failed, exit code: " + clangExitCode)
            System.exit(0)
        }
        else {
            System.out.println("assemble step successful")
        }

    }

    def compile(String program) {
        compile(program, false)
    }

    def run() {
        Process execProcess = Runtime.getRuntime().exec(new String[] {"./a.out"})
        InputStream stdoutInputStream = execProcess.getInputStream()
        InputStreamReader inputStreamReader = new InputStreamReader(stdoutInputStream)

        return inputStreamReader.readLine()
    }
}
