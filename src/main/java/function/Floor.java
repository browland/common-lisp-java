package function;

import evaluator.env.Environment;
import value.FloatValue;
import value.IntegerValue;
import value.Value;
import value.ValuesValue;

import java.util.List;

public class Floor implements Function {
    @Override
    public Value<?> apply(List<Value<?>> operands, Environment environment) {
        int floor = 0;
        double remainder = 0;

        // We should handle either integral or floating point operand
        if (operands.getFirst() instanceof FloatValue floatValue) {
            double val = floatValue.getValue();

            floor = (int)val;
            remainder = val - floor;
        }
        else if (operands.getFirst() instanceof IntegerValue intValue) {
            floor = intValue.getValue();
            remainder = 0;
        }

        List<Value<?>> returnValues = List.of(new IntegerValue(floor), new FloatValue(remainder));
        return new ValuesValue(returnValues);
    }
}

