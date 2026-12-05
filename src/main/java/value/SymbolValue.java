package value;

import exception.EvaluationException;

public final class SymbolValue extends Value<Symbol> {
    public SymbolValue(Symbol value) {
        super(value, ValueType.SYMBOL);
    }

    public static SymbolValue expectSymbolValue(Value<?> value, String operatorName) {
        if (value instanceof SymbolValue) {
            return (SymbolValue) value;
        }
        else {
            throw new EvaluationException(operatorName + ": value not a symbol: " + value);
        }
    }

    public String toString() {
        return value.name();
    }
}
