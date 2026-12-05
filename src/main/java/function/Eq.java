package function;

import evaluator.env.Environment;
import evaluator.env.Symbols;
import value.*;

import java.util.List;

/**
 * Works like Java's == operator (tests for reference equality, so makes most sense to compare
 * strings, symbols, integers etc.
 */
public class Eq implements Function {
    @Override
    public Value<?> apply(List<Value<?>> operands, Environment environment) {
        Value<?> operand1 = operands.get(0);
        Value<?> operand2 = operands.get(1);

        if (operand1.getClass() != operand2.getClass()) {
            return new SymbolValue(Symbols.nil());
        }

        return switch (operand1) {
            case SymbolValue symbolValue ->
                    symbolsEqual(operand1, operand2) ? new SymbolValue(Symbols.t()) : new SymbolValue(Symbols.nil());
            case IntegerValue integerValue ->
                    intsEqual(operand1, operand2) ? new SymbolValue(Symbols.t()) : new SymbolValue(Symbols.nil());
            case ConsCellValue consCellValue ->
                    consCellsEqual(operand1, operand2) ? new SymbolValue(Symbols.t()) : new SymbolValue(Symbols.nil());
            case CharValue charValue ->
                    charsEqual(operand1, operand2) ? new SymbolValue(Symbols.t()) : new SymbolValue(Symbols.nil());
            default -> throw new IllegalArgumentException("eq not fully implemented");
        };
    }

    private boolean symbolsEqual(Value<?> value1, Value<?> value2) {
        SymbolValue symbolValue1 = SymbolValue.expectSymbolValue(value1, "eq");
        SymbolValue symbolValue2 = SymbolValue.expectSymbolValue(value2, "eq");

        Symbol sym1 = symbolValue1.getValue();
        Symbol sym2 = symbolValue2.getValue();

        return sym1.equals(sym2);
    }

    private boolean intsEqual(Value<?> value1, Value<?> value2) {
        IntegerValue integerValue1 = IntegerValue.expectIntegerValue(value1, "eq");
        IntegerValue integerValue2 = IntegerValue.expectIntegerValue(value2, "eq");

        return integerValue1.getValue().equals(integerValue2.getValue());
    }

    private boolean consCellsEqual(Value<?> value1, Value<?> value2) {
        ConsCellValue consCellValue1 = ConsCellValue.expectConsCellValue(value1, "eq");
        ConsCellValue consCellValue2 = ConsCellValue.expectConsCellValue(value2, "eq");

        return consCellValue1.equals(consCellValue2);
    }

    private boolean charsEqual(Value<?> value1, Value<?> value2) {
        CharValue charValue1 = CharValue.expectCharValue(value1, "eq");
        CharValue charValue2 = CharValue.expectCharValue(value2, "eq");

        return charValue1.getValue().equals(charValue2.getValue());
    }
}
