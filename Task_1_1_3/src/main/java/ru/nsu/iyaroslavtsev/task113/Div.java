package ru.nsu.iyaroslavtsev.task113;

import java.util.Map;
import java.util.Objects;

/**
 * Div class.
 */
class Div extends Expression {

    private final Expression left;
    private final Expression right;

    /**
     * Sets left / right expressions.
     *
     * @param l - left.
     * @param r - right.
     */
    public Div(Expression l, Expression r) {
        left = l;
        right = r;
    }

    @Override public void insert(StringBuilder expr) {
        expr.append('(');
        left.insert(expr);
        expr.append('/');
        right.insert(expr);
        expr.append(')');
    }

    // (u/v)' = (u'*v - u*v') / (v^2)
    @Override public Expression derivative(String var) {
        Expression numerator = new Sub(
                new Mul(left.derivative(var), right),
                new Mul(left, right.derivative(var))
        );
        Expression denominator = new Mul(right, right);
        return new Div(numerator, denominator);
    }

    @Override public double eval(Map<String, Double> vars) {
        return left.eval(vars) / right.eval(vars);
    }

    @Override public Expression simplify() {
        Expression l = left.simplify();
        Expression r = right.simplify();

        if (l instanceof Numberr && r instanceof Numberr) {
            double rightVal = ((Numberr) r).getValue();
            if (rightVal == 0.0) {
                throw new ArithmeticException("Division by zero during simplification");
            }
            return new Numberr(((Numberr) l).getValue() / rightVal);
        }
        return new Div(l, r);
    }

    @Override public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Div)) {
            return false;
        }
        Div div = (Div) o;
        return Objects.equals(left, div.left) && Objects.equals(right, div.right);
    }

    @Override public int hashCode() {
        return Objects.hash(left, right);
    }
}
