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

        // TODO handle arbitrary forms in the 'delta' node, not just integer literals
        int delta = 1;
        if (rlist.size() == 3 && rlist.get(2) instanceof Atom deltaAtom) {
            TypedAtom<?> typedAtom = TypeCoercer.coerceType(deltaAtom);
            if (typedAtom instanceof IntAtom intAtom) {
                delta = intAtom.getValue();
            }
        }

        // If global var then load pointer to start of symbol entry
        if (isGlobalVariable) {
            backend.handleSymbolOperandNoLookup(symbolValue);
            backend.writeLongToRegister(delta, 1);
            backend.callFunction("_inc_global");
        }
        else {
            // We increment the long - we know its stack offset
            int offset = optionalOffset.get();
            backend.writeAsm("""
                    ldr x0, [fp, #%d]
                    mov x1, #%d
                    bl _inc_long
                    str x0, [fp, #%d]
                    """.formatted(offset, delta, offset));
        }

        // Load resulting value of symbol (works for either binding or global)
        backend.handleSymbolOperand(symbolValue, Namespace.VARIABLE);
    }
}
