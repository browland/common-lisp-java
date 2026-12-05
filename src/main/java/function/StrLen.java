package function;

import evaluator.env.Environment;
import exception.EvaluationException;
import value.CharValue;
import value.IntegerValue;
import value.StringValue;
import value.Value;

import java.util.List;

// TODO temporary built-in, invoked via %str-len
public class StrLen implements Function {
    @Override
    public Value<?> apply(List<Value<?>> operands, Environment environment) {
        String str = StringValue.expectStringValue(operands.getFirst(), "%char-at").getValue();

        return new IntegerValue(str.length());
    }
}
