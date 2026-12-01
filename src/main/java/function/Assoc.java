package function;

import evaluator.env.Environment;
import exception.EvaluationException;
import value.ConsCell;
import value.ConsCellValue;
import value.SymbolValue;
import value.Value;

import java.util.List;

public class Assoc implements Function {
    @Override
    public Value<?> apply(List<Value<?>> operands, Environment environment) {
        // arg 1 is the symbol value for the item being looked up
        Value<?> argValue = operands.getFirst();

        Value<?> consArg = operands.get(1);
        if (consArg instanceof ConsCellValue consCellValue) {
            return getMatchingConsCellOrNil(consCellValue, argValue);
        } else if (consArg instanceof SymbolValue symbolValue) {
            Value<?> possibleEvaldConsValue = environment.getVariable(symbolValue.getValue()).orElseThrow(() -> new EvaluationException("assoc: Could not resolve symbol for cons"));
            if (possibleEvaldConsValue instanceof ConsCellValue evaldConsCellValue) {
                return getMatchingConsCellOrNil(evaldConsCellValue, argValue);
            }
        } else {
            throw new EvaluationException("assoc: expect cons value for second arg");
        }
        return Value.nil();
    }

    private static Value<?> getMatchingConsCellOrNil(ConsCellValue consCellValue, Value<?> argValue) {
        ConsCell consCell = consCellValue.getValue();
        for (Value<?> pairValue : consCell) {
            if (pairValue instanceof ConsCellValue pairConsCellValue) {
                Value<?> carValue = pairConsCellValue.getValue().car();
                if (carValue.equals(argValue)) {
                    return pairValue;
                }
            }
        }
        return Value.nil();
    }
}
