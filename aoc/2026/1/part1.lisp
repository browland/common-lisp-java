(defvar *lines* '())

(defmacro with-open-file ((sref_var file) &rest forms)
    `(let ((,sref_var (open ,file)))
            ,@forms
            (close ,sref_var)))

(with-open-file (infile "/Users/ben/git/lisp/aoc/2026/1/test.txt")
  (do ((line nil line) (done nil done))
    ((eq done t) *lines*)
    (setq line (read-line infile nil))
    (if (eq line nil) (setq done t) (push line *lines*))))

(defvar *reversedLines* '())
(dolist *lines* #'(lambda (x) (setq *reversedLines* (cons x *reversedLines*))))

; mapcar can't deal with lambdas yet
(defvar *numbers* (mapcar #'parse-integer *reversedLines*))

*numbers*


#|
(dolist *numbers* #'(lambda (num)
  (format t "num: ~S" num)))
|#

; a-list for number to count of occurrences
(defvar *numberToCount* '())

(dolist *numbers* #'(lambda (num)
  (let ((entry (assoc num *numberToCount*)))
    (cond
      ((eq nil entry)
        (format t "entry for num ~S is nil" num)
        (let ((newEntry (cons num 1)))
          (push newEntry *numberToCount*)))
      (t
        (format t "entry for num ~S exists: ~S" num entry)
        (let ((currCount (cdr entry)))
          (rplacd entry (+ currCount 1))))))))

*numberToCount*