package compiler.specialform;

import compiler.Namespace;
import compiler.treewalker.*;
import syntaxtree.Atom;
import syntaxtree.Node;
import syntaxtree.RList;

import java.util.Optional;

/**
 * Very similar to setq so is based off that code.
 */
public class IncfSpecialForm implements SpecialForm {
    @Override
    public void walkTree(RList rlist, TreeWalker treeWalker, CompilerBackend backend) {
        Node symbolNode = rlist.get(1);
        SymbolAtom symbolAtom = TypedAtom.toSymbolAtom(symbolNode);
        String symbolValue = symbolAtom.getValue();

        // Step 1: Look for symbol in current lexical scope or as global
        Optional<Integer> optionalOffset = backend.findOffsetInLexicalScope(symbolValue);
        boolean isLexicallyBound = optionalOffset.isPresent();
        boolean isGlobalVariable = backend.getDeclaredVariableNames().contains(symbolValue);

        // Step 2: Check symbol exists somehow
        if (!isLexicallyBound && !isGlobalVariable) {
            throw new IllegalArgumentException("incf: symbol is not bound");
        }

        int delta = 1;
        boolean deltaFormSupplied = false;
        if (rlist.size() == 3) {
            if (rlist.get(2) instanceof Atom deltaAtom) {
                TypedAtom<?> typedAtom = TypeCoercer.coerceType(deltaAtom);
                if (typedAtom instanceof IntAtom intAtom) {
                    delta = intAtom.getValue();
                }
            }
            else {
                // eval delta form - delta will be in x0
                treeWalker.walkTree(rlist.get(2));
                deltaFormSupplied = true;
            }
        }

        // If global var then load pointer to start of symbol entry
        if (isGlobalVariable) {
            if (deltaFormSupplied) {
                backend.writeAsm("mov x1, x0  ; incf: move evaluated delta into x1 before loading current variable value into x0");
                backend.writeLongToRegister(1, 2);  // Declare we're using a boxed delta
            }

            backend.handleSymbolOperandNoLookup(symbolValue);

            if (!deltaFormSupplied) {
                backend.writeLongToRegister(delta, 1);
                backend.writeLongToRegister(0, 2);  // Declare we're not using a boxed delta
            }
            backend.callFunction("_inc_global");
        }
        else {
            // We increment the long - we know its stack offset
            int offset = optionalOffset.get();

            if (deltaFormSupplied) {
                backend.writeAsm("""
                    mov x1, x0  ; incf: move evaluated delta into x1 before loading current binding value into x0
                    ldr x0, [fp, #%d]
                    mov x2, #1  ; incf: declare that we're using a boxed delta
                    bl _inc_long
                    str x0, [fp, #%d]
                    """.formatted(offset, offset));
            }
            else {
                backend.writeAsm("""
                    ldr x0, [fp, #%d]
                    mov x1, #%d
                    mov x2, #0  ; incf: declare that we're not using a boxed delta
                    bl _inc_long
                    str x0, [fp, #%d]
                    """.formatted(offset, delta, offset));
            }
        }

        // Load resulting value of symbol (works for either binding or global)
        backend.handleSymbolOperand(symbolValue, Namespace.VARIABLE);
    }
}
