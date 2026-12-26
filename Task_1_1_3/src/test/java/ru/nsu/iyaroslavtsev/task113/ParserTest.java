package ru.nsu.iyaroslavtsev.task113;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ParserTest {

    @BeforeEach
    void resetGlobalFlag() {
        Main.variabled = 0;
    }

    @Test
    void parsesNumber() {
        StringBuilder sb = new StringBuilder();
        Parser.parse("42").insert(sb);
        assertEquals("42.0", sb.toString());
    }

    @Test
    void parsesFraction() {
        StringBuilder sb = new StringBuilder();
        Parser.parse("3.1").insert(sb);
        assertEquals("3.1", sb.toString());
    }

    @Test
    void parsesVariable() {
        StringBuilder sb = new StringBuilder();
        Parser.parse("varname").insert(sb);
        assertEquals("varname", sb.toString());
        assertEquals(1, Main.variabled);
    }

    @Test
    void parsesSimpleAdd() {
        StringBuilder sb = new StringBuilder();
        Parser.parse("(1+2)").insert(sb);
        assertEquals("(1.0+2.0)", sb.toString());
    }

    @Test
    void parsesAllOperators() {
        StringBuilder sb = new StringBuilder();
        Parser.parse("(1-2)").insert(sb);
        assertEquals("(1.0-2.0)", sb.toString());

        sb = new StringBuilder();
        Parser.parse("(1*2)").insert(sb);
        assertEquals("(1.0*2.0)", sb.toString());

        sb = new StringBuilder();
        Parser.parse("(1/2)").insert(sb);
        assertEquals("(1.0/2.0)", sb.toString());
    }

    @Test
    void parsesNestedExpression() {
        Expression e = Parser.parse("(3+(2*x))");
        StringBuilder sb = new StringBuilder();
        e.insert(sb);
        assertEquals("(3.0+(2.0*x))", sb.toString());
    }

    @Test
    void parsesDeepNesting() {
        Expression e = Parser.parse("((1+2)*(3-4))");
        StringBuilder sb = new StringBuilder();
        e.insert(sb);
        assertEquals("((1.0+2.0)*(3.0-4.0))", sb.toString());
    }

    @Test
    void skipsWhitespace() {
        Expression e = Parser.parse("  ( 3 + ( 2 * x ) )  ");
        StringBuilder sb = new StringBuilder();
        e.insert(sb);
        assertEquals("(3.0+(2.0*x))", sb.toString());
    }

    @Test
    void computedResult_matchesParsedExpression() {
        Expression e = Parser.parse("(3+(2*x))");
        assertEquals(23.0, e.eval("x=10"));
    }

    @Test
    void setsGlobalFlagOnVariable() {
        Main.variabled = 0;
        Parser.parse("x");
        assertEquals(1, Main.variabled);
    }

    @Test
    void doesNotSetGlobalFlagOnNumber() {
        Main.variabled = 0;
        Parser.parse("42");
        assertEquals(0, Main.variabled);
    }

    @Test
    void parsesInsideExpression() {
        Expression e = Parser.parse("(1.5+2.25)");
        StringBuilder sb = new StringBuilder();
        e.insert(sb);
        assertEquals("(1.5+2.25)", sb.toString());
        assertEquals(3.75, e.eval(""));
    }

    @Test
    void parsesDecimalWithVariable() {
        Expression e = Parser.parse("(x*1.5)");
        assertEquals(15.0, e.eval("x=10"));
    }

    @Test
    void parsesMultiLetterVariable() {
        Expression e = Parser.parse("(counter+1)");
        assertEquals(11.0, e.eval("counter=10"));
    }

    @Test
    void parsesVariableWithUnderscore() {
        Expression e = Parser.parse("(my_var+2)");
        assertEquals(7.0, e.eval("my_var=5"));
    }

    @Test
    void parsesVariableWithDigits() {
        Expression e = Parser.parse("(x1+x2)");
        assertEquals(30.0, e.eval("x1=10; x2=20"));
    }

    @Test
    void rejectsUnknownOperator() {
        assertThrows(IllegalArgumentException.class,
                () -> Parser.parse("(3&2)"));
    }

    @Test
    void rejectsOperatorWithoutRightOperand() {
        assertThrows(IllegalArgumentException.class,
                () -> Parser.parse("(3+)"));
    }

    @Test
    void rejectsStartingWithOperator() {
        assertThrows(IllegalArgumentException.class,
                () -> Parser.parse("+5"));
    }

    @Test
    void differentVariablesAreDistinguished() {
        Expression e = Parser.parse("(abc+xyz)");
        assertEquals(3.0, e.eval("abc=1; xyz=2"));
    }

    @Test
    void parseDoesNotAffectSecondParse() {
        Main.variabled = 0;
        Parser.parse("x");
        assertEquals(1, Main.variabled);
        Main.variabled = 0;
        Parser.parse("42");
        assertEquals(0, Main.variabled);
    }

    // New tests for parsing without outer parentheses

    @Test
    void parsesWithoutParens_respectsPrecedence() {
        Expression e = Parser.parse("3 + 2 * x");
        StringBuilder sb = new StringBuilder();
        e.insert(sb);
        assertEquals("(3.0+(2.0*x))", sb.toString());
        assertEquals(23.0, e.eval("x=10"));
    }

    @Test
    void parsesWithoutParens_leftAssociativeSubAndDiv() {
        Expression sub = Parser.parse("10 - 3 - 2");
        StringBuilder sb1 = new StringBuilder();
        sub.insert(sb1);
        assertEquals("((10.0-3.0)-2.0)", sb1.toString());
        assertEquals(5.0, sub.eval(""));

        Expression div = Parser.parse("24 / 6 / 2");
        StringBuilder sb2 = new StringBuilder();
        div.insert(sb2);
        assertEquals("((24.0/6.0)/2.0)", sb2.toString());
        assertEquals(2.0, div.eval(""));
    }

    @Test
    void parsesMixedParensAndFlatExpression() {
        Expression e = Parser.parse("(1 + 2) * 3 - 4 / x");
        StringBuilder sb = new StringBuilder();
        e.insert(sb);
        assertEquals("(((1.0+2.0)*3.0)-(4.0/x))", sb.toString());
        assertEquals(7.0, e.eval("x=2"));
    }

    @Test
    void parsesUnaryMinus() {
        Expression e = Parser.parse("-5 + x");
        assertEquals(2.0, e.eval("x=7"));
    }
}
