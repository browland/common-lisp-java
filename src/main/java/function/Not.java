package function;

import evaluator.env.Environment;
import evaluator.env.Symbols;
import value.*;

import java.util.List;

public class Not implements Function {
    @Override
    public Value<?> apply(List<Value<?>> operands, Environment environment) {
        Symbol sym = SymbolValue.expectSymbolValue(operands.getFirst(), "not").getValue();
        if (sym.equals(Symbols.t())) {
            return new SymbolValue(Symbols.nil());
        }
        else {
            return new SymbolValue(Symbols.t());
        }
    }
}
