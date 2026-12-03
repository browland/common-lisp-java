package evaluator;

import evaluator.env.Environment;
import evaluator.env.Symbols;
import exception.EvaluationException;
import syntaxtree.Atom;
import value.*;

import java.util.List;
import java.util.Optional;

public class AtomEvaluator {
    Value<?> atomToValueWithLookup(Atom atom,
                                   Environment environment) {
        String atomStringValue = atom.value();
        if(atomStringValue.startsWith(":")) {
            // keyword symbol - a literal symbol which evaluates to itself
            Symbol symbol = Symbols.internSymbol(atomStringValue);
            return new SymbolValue(symbol);
        }
        else if(atomStringValue.startsWith("\"") && atomStringValue.endsWith("\"")) {
            String stringWithoutQuotes = atomStringValue.substring(1, atomStringValue.length()-1);
            return new StringValue(stringWithoutQuotes);
        }
        else if(atomStringValue.startsWith("#\\")) {
            if (atomStringValue.length() != 3) {
                throw new EvaluationException("Character literal too long: " + atomStringValue);
            }

            return new CharValue(atomStringValue.charAt(2));
        }
        else {
            // could be in the environment; otherwise fall back to int
            Symbol symbol = Symbols.internSymbol(atomStringValue);
            Optional<Value<?>> possibleValue = environment.getVariable(symbol);
            if(possibleValue.isPresent()) {
                Value<?> value = possibleValue.get();
                return toPrimaryValue(value);
            }

            try {
                int intValue = Integer.parseInt(atomStringValue);
                return new IntegerValue(intValue);
            } catch (NumberFormatException e) {}  // unhandled

            try {
                double doubleValue = Double.parseDouble(atomStringValue);
                return new FloatValue(doubleValue);
            } catch (NumberFormatException e) {
                throw new EvaluationException("Unbound variable %s".formatted(atomStringValue));
            }
        }
    }

    public Value<?> atomToValueNoLookup(String atomStringValue) {
        if(atomStringValue.startsWith(":")) {
            // keyword symbol - a literal symbol which evaluates to itself
            Symbol symbol = Symbols.internSymbol(atomStringValue);
            return new SymbolValue(symbol);
        }
        else if(atomStringValue.startsWith("\"") && atomStringValue.endsWith("\"")) {
            String stringWithoutQuotes = atomStringValue.substring(1, atomStringValue.length()-1);
            return new StringValue(stringWithoutQuotes);
        }
        else if(isNumeric(atomStringValue)) {
            int intValue = Integer.parseInt(atomStringValue);
            return new IntegerValue(intValue);
        }
        else {
            // treat as symbol
            Symbol symbol = Symbols.internSymbol(atomStringValue);
            return new SymbolValue(symbol);
        }
    }

    private boolean isNumeric(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    Value<?> toPrimaryValue(Value<?> value) {
        if(value.getType() == ValueType.VALUES) {
            return ((List<Value<?>>) value.getValue()).getFirst();
        }
        return value;
    }
}
