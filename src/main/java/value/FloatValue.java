package value;

import exception.EvaluationException;

// TODO should be DoubleValue
public final class FloatValue extends Value<Double> {

    public FloatValue(Double value) {
        super(value, ValueType.FLOAT_LITERAL);
    }

    public static FloatValue expectFloatValue(Value<?> value, String operatorName) {
        if (value instanceof FloatValue) {
            return (FloatValue) value;
        }
        else {
            throw new EvaluationException(operatorName + ": value not a floating-point literal: " + value);
        }
    }

    public String toString() {
        return Double.toString(value);
    }
}
