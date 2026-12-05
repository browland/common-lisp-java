package value;

import exception.EvaluationException;

public final class ConsCellValue extends Value<ConsCell> {
    public ConsCellValue(ConsCell value) {
        super(value, ValueType.CONS_CELL);
    }

    public static ConsCellValue expectConsCellValue(Value<?> value, String operatorName) {
        if (value instanceof ConsCellValue) {
            return (ConsCellValue) value;
        }
        else {
            throw new EvaluationException(operatorName + ": value not a cons: " + value);
        }
    }

    public String toString() {
        return value.toString();
    }

    public boolean equals(ConsCellValue other) {
        return this.getValue().equals(other.getValue());
    }
}
