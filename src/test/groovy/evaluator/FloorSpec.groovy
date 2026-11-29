package evaluator


import spock.lang.Specification
import value.FloatValue
import value.IntegerValue
import value.Value
import value.ValuesValue

class FloorSpec extends Specification {

    def "no remainder"() {
        given:
        def interpreter = new Interpreter()

        def program = "(floor 3)";

        when:
        Value<?> result = interpreter.interpret(program)

        then:
        result == new ValuesValue(List.of(new IntegerValue(3), new FloatValue(0)))
    }

    def "non-zero remainder"() {
        given:
        def interpreter = new Interpreter()

        def program = "(floor 3.5)";

        when:
        Value<?> result = interpreter.interpret(program)

        then:
        result == new ValuesValue(List.of(new IntegerValue(3), new FloatValue(0.5)))
    }
}
