package function;

import evaluator.env.Environment;
import value.FloatValue;
import value.IntegerValue;
import value.Value;
import value.ValuesValue;

import java.util.List;

public class Divide implements Function {
    @Override
    public Value<?> apply(List<Value<?>> operands, Environment environment) {
        IntegerValue integerValue1 = operands.getFirst().expectInt("/");
        IntegerValue integerValue2 = operands.get(1).expectInt("/");

        int intValue1 = integerValue1.getValue();
        int intValue2 = integerValue2.getValue();

        double result = (double)intValue1 / intValue2;

        return new FloatValue(result);
    }
}

