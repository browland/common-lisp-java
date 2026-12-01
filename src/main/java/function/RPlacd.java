package function;

import evaluator.env.Environment;
import value.ConsCell;
import value.ConsCellValue;
import value.Value;

import java.util.List;

public class RPlacd implements Function {
    @Override
    public Value<?> apply(List<Value<?>> operands, Environment environment) {
        if(operands.size() == 2) {
            Value<?> val1 = operands.get(0);
            Value<?> replacementCdr = operands.get(1);

            if(val1 instanceof ConsCellValue consCellValue) {
                replaceCdr(consCellValue, replacementCdr);
                return consCellValue;
            }
            else {
                throw new IllegalArgumentException("Expect args cons, replacement cdr");
            }
        }
        else {
            throw new IllegalArgumentException("Expect 2 args for rplaca");
        }
    }

    private void replaceCdr(ConsCellValue consCellValue, Value<?> newCdr) {
        ConsCell cons = consCellValue.getValue();
        cons.setCdr(newCdr);
    }
}
