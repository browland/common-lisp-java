package compiler.treewalker;

import compiler.Namespace;
import compiler.specialform.SpecialForm;
import reader.NodeBuilder;
import syntaxtree.Atom;
import syntaxtree.Node;
import syntaxtree.RList;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

// Beginnings of compiler and might end up being retro-fitted to the existing interpreter as a general case of tree-
// walking.
public class TreeWalker {
    private final CompilerBackend backend = new CompilerBackend();
    private final MacroTranslator macroTranslator;

    public TreeWalker(boolean loadScripts) {
        macroTranslator = new MacroTranslator(loadScripts);
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        NodeBuilder nodeBuilder = new NodeBuilder();
        TreeWalker walker = new TreeWalker(true);

        String program;
        if (args.length > 0) {
            String filename = args[0];
            List<String> lines = Files.readAllLines(Path.of(filename));
            program = String.join("\n", lines);
        }
        else {
            program = "(+ 1 2)";
        }

        List<Node> nodes = nodeBuilder.build(program);
        walker.walkTopLevelNodes(nodes);

        // Assemble
        // We use -falign-functions=8 to ensure we can use pointer tagging for our built-in functions.  We could mark
        // each function with __attribute__((aligned(8))) but this seems a cleaner option and less likely to forget
        // a case.  At the cost of a larger executable due to the extra padding needed.
        Process clangProcess = Runtime.getRuntime().exec(new String[] {"clang", "-falign-functions=8", "-fsanitize=address", "./src/main/asm/my-asm.s", "./src/main/c/runtime.c"});
        InputStream clangStandardError = clangProcess.getErrorStream();
        InputStreamReader clangStandardErrorReader = new InputStreamReader(clangStandardError);
        BufferedReader clangStandardErrorBufferedReader = new BufferedReader(clangStandardErrorReader);
        String line;
        while ((line = clangStandardErrorBufferedReader.readLine()) != null) {
            System.out.println(line);
        }
        int clangExitCode = clangProcess.waitFor();
        if (clangExitCode != 0) {
            System.out.println("assemble step failed, exit code: " + clangExitCode);
            System.exit(0);
        }
        else {
            System.out.println("assemble step successful");
        }

    }

    // We walk through each node in turn at this level, recursing for any list encountered in any of the Node positions.
    // Once we end up with the evaluated list of nodes, then we evaluate the "flattened" list at this level as a form.
    // We call into our NodeListener for individual atoms as well as the overall form at each level while we still
    // evolve the design.
    public void walkTopLevelNodes(List<Node> nodes) {
        // Expand macros.
        // Go through top-level nodes.  If we see a defmacro then use similar code to DefMacro to create a Macro object (just breaks out bindings, body nodes, name).
        // Keep names of defined macros somewhere.
        // Now for all nodes which follow which are rlists, look for an invocation for an existing macro.
        // We now use similar code to MacroExpand1 except much simpler as no need to deal with Value; it's just nodes.
        // List<Node> transformedNodes = macroExpander.expand(nodes);
        List<Node> expandedNodes = macroTranslator.transformMacros(nodes);
        Set<String> declaredMacroNames = macroTranslator.getMacroNames();
        backend.registerMacros(declaredMacroNames);

        backend.startProgram();

        for (Node node : expandedNodes) {
            walkTree(node);
        }

        backend.endProgram();
    }

    public void walkTree(Node node) {
        if (node instanceof Atom atom) {
            handleAtom(atom);
        }
        else if (node instanceof RList rlist) {
            walkTree(rlist);
        }
    }

    private TypedAtom<?> handleAtom(Atom atom) {
        TypedAtom<?> typedAtom = TypedAtom.fromAtom(atom);
        if (typedAtom instanceof SymbolAtom symbolAtom) {
            String symbol = symbolAtom.getValue();
            // If this is a keyword then record in symbol table if not already there
            if (symbol.startsWith(":")) {
                backend.initialiseSymbol(symbol, true);
            }

            // Look up symbol value from variable namespace - the result of evaluating the symbol atom.
            backend.handleSymbolOperand(symbol, Namespace.VARIABLE);
        }
        else if (typedAtom instanceof IntAtom intAtom) {
            // Operand index 0 since this is a bare atom
            backend.handleIntOperand(intAtom);
        }
        else if (typedAtom instanceof FloatAtom floatAtom) {
            // Operand index 0 since this is a bare atom
            backend.handleFloatOperand(floatAtom);
        }
        else if (typedAtom instanceof StringAtom stringAtom) {
            backend.handleStringLiteral(stringAtom);
        }
        else if (typedAtom instanceof CharAtom charAtom) {
            backend.handleCharLiteral(charAtom);
        }
        else {
            throw new UnsupportedOperationException("unsupported to eval other types of atoms");

        }
        return typedAtom;
    }

    private void walkTree(RList rlist) {
        if (rlist.nodes().getFirst() instanceof Atom operatorAtom) {
            TypedAtom<?> ta = TypedAtom.fromAtom(operatorAtom);
            if (ta instanceof SymbolAtom sa) {
                handleFormWithSymbolOperator(rlist, sa);
            }
            else {
                throw new UnsupportedOperationException("can't coerce type of operator atom");
            }

        }
        else if (rlist.nodes().getFirst() instanceof RList expectedLambda) {
            handleFormWithLambdaOperator(rlist, expectedLambda);
        }
    }

    private void handleFormWithSymbolOperator(RList rlist, SymbolAtom sa) {
        System.out.println("Handling form with symbol operator");

        // Check for ignored special operators which are only consumed by the macro expansion pass
        if ("defmacro".equals(sa.getValue())) {
            return;
        }

        // First check operator symbol for match on special forms which are statically defined.
        SpecialForm specialForm = backend.findSpecialForm(sa.getValue());
        if (specialForm != null) {
            System.out.println("Found special form for symbol " + sa.getValue());
            specialForm.walkTree(rlist, this, backend);
        }
        else {
            Function function = backend.findFunction(sa.getValue());
            if (function != null) {
                System.out.println("Found function for symbol " + sa.getValue());
                walkTreeForFunctionCall(rlist, function);
            }
            else {
                throw new UnsupportedOperationException("Could not find symbol for operator " + sa.getValue());
            }
        }
    }

    private void handleFormWithLambdaOperator(RList rlist, RList expectedLambda) {
        System.out.println("Handling form with lambda operator");

        if (expectedLambda.nodes().getFirst() instanceof Atom lambdaAtom) {
            if ("lambda".equals(lambdaAtom.value())) {
                walkTreeForLambdaApply(rlist);
            }
            else {
                throw new IllegalArgumentException("Invalid operator, not a lambda expression: " + expectedLambda);
            }
        }
        else {
            throw new IllegalArgumentException("Invalid operator, not a lambda expression: " + expectedLambda);
        }
    }

    private void walkTreeForFunctionCall(RList rlist, Function functionToCall) {
        // We're evaluating a form.
        // Depending on the operand count, we know how much stack to reserve to hold them.
        int numOperands = rlist.size()-1;

        // Reserve stack for operands plus function pointer for our the operator being applied
        int stackBytesAllocated = backend.reserveStackForVariables(numOperands + 1);

        // Record allocation in case we drop out via a 'go' form while evaluating arguments
        backend.recordStackAllocation(stackBytesAllocated);

        // This doubles as the stack slot index, and also the node index of the list we're walking
        int slot = 0;

        for (Node childNode : rlist.nodes()) {
            if (childNode instanceof Atom atom) {
                TypedAtom<?> typedAtom = TypedAtom.fromAtom(atom);
                switch (typedAtom) {
                    case IntAtom intAtom -> {
                        backend.handleIntOperand(intAtom);
                        backend.storeResultToStack(slot);
                        slot++;
                    }
                    case FloatAtom floatAtom -> {
                        backend.handleFloatOperand(floatAtom);
                        backend.storeResultToStack(slot);
                        slot++;
                    }
                    case SymbolAtom symbolAtom -> {
                        if (slot == 0) {
                            // operator position; look up symbol from function namespace.  This will return a function ptr.
                            // we'll then write the function pointer after the operands (stackSlot was already post-incremented on last operand)
                            backend.handleSymbolOperand(functionToCall.getSymbolStringName(), Namespace.FUNCTION);
                            backend.untagAndAccessFunctionPointer();
                            backend.storeResultToStack(slot++);
                        } else {
                            String symbol = symbolAtom.getValue();
                            // If this is a keyword then record in symbol table if not already there
                            if (symbol.startsWith(":")) {
                                backend.initialiseSymbol(symbol, true);
                            }

                            // Look up symbol value from variable namespace - the result of evaluating the symbol atom.
                            backend.handleSymbolOperand(symbol, Namespace.VARIABLE);
                            backend.storeResultToStack(slot++);
                        }
                    }
                    case StringAtom stringAtom -> {
                        backend.handleStringLiteral(stringAtom);
                        backend.storeResultToStack(slot++);
                    }
                    case CharAtom charAtom -> {
                        backend.handleCharLiteral(charAtom);
                        backend.storeResultToStack(slot++);
                    }
                    default -> throw new IllegalStateException("Unexpected value: " + typedAtom);
                }
            }
            else if (childNode instanceof RList innerRList) {
                // We have a form to evaluate.
                // Processing of the inner form will recursively write assembly like we are here; the result will be in
                // x0 so we write it to the next pos on our stack of evaluated operands for this form.
                walkTree(innerRList);
                backend.storeResultToStack(slot++);
            }
        }

        // Now the evaluated operands are on the stack, load them into registers ready for our operator call
        // Operands will be stored in registers in incrementing order as per usual calling convention
        // TODO redundant for variadic calls (we already set up the only 3 registers needed in the else case below
        for (int operandNum = 0; operandNum<numOperands; operandNum++) {
            // Zero-indexed operands are aligned with registers, but stack pos is one pos higher (above the function ptr slot)
            backend.loadVariableFromStackIntoRegister(operandNum+1, operandNum);
        }

        int functionPtrRegister;
        if (! functionToCall.isVariadicArgs()) {
            // Load function ptr into next available register
            // We use operandNum as it's already incremented to next register num (it's not an operand but we need it in
            // some register for the jump).
            functionPtrRegister = numOperands; // Function ptr will be stored in the next register after those used by the operands
            backend.loadVariableFromStackIntoRegister(0, functionPtrRegister);
        }
        else {
            // Load function ptr from bottom of stack to x2
            functionPtrRegister = 2;
            backend.loadVariableFromStackIntoRegister(0, functionPtrRegister);

            // Load ptr to start of variables on stack (second slot, right after the function ptr) into x0 so it can be passed
            // as an array to our 'list' C API fxn.
            backend.moveStackPointerToRegister(8, 0);

            // Set the length of args into x1 for the second arg to the 'list' C function
            backend.writeLongToRegister(numOperands, 1);
        }

        backend.callFunction(functionPtrRegister);

        // Free space on stack for operands plus function pointer for our the operator being applied
        backend.freeStackForVariables(numOperands + 1);
        backend.recordStackAllocation(-1 * stackBytesAllocated);
    }

    private void walkTreeForLambdaApply(RList rlist) {
        // We're evaluating a form.
        // Depending on the operand count, we know how much stack to reserve to hold them.
        int numOperands = rlist.size()-1;

        // Reserve stack space for each operand plus one for the function pointer
        backend.reserveStackForVariables(numOperands + 1);

        // This doubles as the stack slot index, and also the node index of the list we're walking
        int slot = 0;

        for (Node childNode : rlist.nodes()) {
            if (childNode instanceof Atom atom) {
                TypedAtom<?> typedAtom = TypedAtom.fromAtom(atom);
                if (typedAtom instanceof  IntAtom intAtom) {
                    backend.handleIntOperand(intAtom);
                    backend.storeResultToStack(slot);
                    slot++;
                }
                else if (typedAtom instanceof SymbolAtom symbolAtom) {
                    String symbol = symbolAtom.getValue();
                    backend.handleSymbolOperand(symbol, Namespace.VARIABLE);
                    backend.storeResultToStack(slot++);
                }
            }
            else if (childNode instanceof RList innerRList) {
                // We have a form to evaluate.
                // Processing of the inner form will recursively write assembly like we are here; the result will be in
                // x0 so we write it to the next pos on our stack of evaluated operands for this form.
                walkTree(innerRList);
                if (slot == 0) {
                    // We saw a list and we're in position 0 so we must have just evaluated a lambda.
                    // We should have a tagged pointer for a closure, which when untagged will point to our Closure struct on the heap.

                    backend.storeResultToStack(slot++);

                    // We have a tagged closure ptr, and we want the untagged raw fxn ptr.
                    backend.closureToFunctionPtr();

                    // The tagged pointer will be the return value of the last generated instruction so we can  push that to the stack as we normally would for a function lookup.
                }
                backend.storeResultToStack(slot++);
            }
        }

        // Now the evaluated operands are on the stack, load them into registers ready for our operator call
        // Operands will be stored in registers in incrementing order as per usual calling convention
        for (int operandNum = 0; operandNum<numOperands; operandNum++) {
            // Zero-indexed operands are aligned with registers, but stack pos is two pos higher (above the function ptr and captures ptr slots)
            backend.loadVariableFromStackIntoRegister(operandNum+2, operandNum);
        }

        // Load closure ptr into next register
        backend.loadVariableFromStackIntoRegister(0, numOperands);

        // Load function ptr into next register
        int functionPtrRegister = numOperands+1; // Function ptr will be stored in the next register after those used by the operands
        backend.loadVariableFromStackIntoRegister(1, functionPtrRegister);

        backend.callFunction(functionPtrRegister);

        // Free stack space for each operand plus one for the function pointer
        backend.freeStackForVariables(numOperands + 1);
    }
}
