package function;

import evaluator.env.Environment;
import evaluator.env.Symbols;
import value.*;

import java.util.List;

public class Nth implements Function {
    @Override
    public Value<?> apply(List<Value<?>> operands, Environment environment) {
        int index = IntegerValue.expectIntegerValue(operands.getFirst(), "nth").getValue();
        ConsCell consCell = ConsCellValue.expectConsCellValue(operands.get(1), "nth").getValue();

        int i = 0;
        for (Value<?> value : consCell) {
            if (i == index) {
                return value;
            }
            i++;
        }

        return new SymbolValue(Symbols.nil());
    }
}
