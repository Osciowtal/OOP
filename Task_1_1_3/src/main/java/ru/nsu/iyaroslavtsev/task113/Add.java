package ru.nsu.iyaroslavtsev.task113;

import java.util.Map;
import java.util.Objects;

/**
 * Addition class.
 */
class Add extends Expression {

    private final Expression left;
    private final Expression right;

    /**
     * Sets left / right expressions.
     *
     * @param l - left.
     * @param r - right.
     */
    public Add(Expression l, Expression r) {
        left = l;
        right = r;
    }

    @Override public void insert(StringBuilder expr) {
        expr.append('(');
        left.insert(expr);
        expr.append('+');
        right.insert(expr);
        expr.append(')');
    }

    @Override public Expression derivative(String var) {
        return new Add(left.derivative(var), right.derivative(var));
    }

    @Override public double eval(Map<String, Double> vars) {
        return left.eval(vars) + right.eval(vars);
    }

    @Override public Expression simplify() {
        Expression l = left.simplify();
        Expression r = right.simplify();

        if (l instanceof Numberr && r instanceof Numberr) {
            return new Numberr(((Numberr) l).getValue() + ((Numberr) r).getValue());
        }
        return new Add(l, r);
    }

    @Override public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Add)) {
            return false;
        }
        Add add = (Add) o;
        return Objects.equals(left, add.left) && Objects.equals(right, add.right);
    }

    @Override public int hashCode() {
        return Objects.hash(left, right);
    }
}
