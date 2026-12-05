package function;

import evaluator.env.Environment;
import exception.EvaluationException;
import value.CharValue;
import value.IntegerValue;
import value.StringValue;
import value.Value;

import java.util.List;

// TODO temporary built-in, invoked via %char-at.
public class CharAt implements Function {
    @Override
    public Value<?> apply(List<Value<?>> operands, Environment environment) {
        String str = StringValue.expectStringValue(operands.getFirst(), "%char-at").getValue();
        int index = IntegerValue.expectIntegerValue(operands.get(1), "%char-at").getValue();

        if (index < 0 || index > str.length()-1) {
            throw new EvaluationException("%char-at: index " + index + " invalid for string " + str);
        }

        char c = str.charAt(index);

        return new CharValue(c);
    }
}
