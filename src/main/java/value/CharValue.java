package value;

import exception.EvaluationException;

public final class CharValue extends Value<Character> {
    public CharValue(char c) {
        super(c, ValueType.CHARACTER);
    }

    public static CharValue expectCharValue(Value<?> value, String operatorName) {
        if (value instanceof CharValue) {
            return (CharValue) value;
        }
        else {
            throw new EvaluationException(operatorName + ": value not a char: " + value);
        }
    }

    @Override
    public String toString() {
        if(value == '\n') {
            return "#\\Newline";
        }
        return "#\\" + value;
    }
}
