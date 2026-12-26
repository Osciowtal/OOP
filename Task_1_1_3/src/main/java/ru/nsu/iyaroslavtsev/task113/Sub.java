package ru.nsu.iyaroslavtsev.task113;

import java.util.Map;
import java.util.Objects;

/**
 * Subtraction class.
 */
class Sub extends Expression {

    private final Expression left;
    private final Expression right;

    /**
     * Sets l & r.
     *
     * @param l - l.
     * @param r - r.
     */
    public Sub(Expression l, Expression r) {
        left = l;
        right = r;
    }

    @Override public void insert(StringBuilder expr) {
        expr.append('(');
        left.insert(expr);
        expr.append('-');
        right.insert(expr);
        expr.append(')');
    }

    @Override public Expression derivative(String var) {
        return new Sub(left.derivative(var), right.derivative(var));
    }

    @Override public double eval(Map<String, Double> vars) {
        return left.eval(vars) - right.eval(vars);
    }

    @Override public Expression simplify() {
        Expression l = left.simplify();
        Expression r = right.simplify();

        if (l instanceof Numberr && r instanceof Numberr) {
            return new Numberr(((Numberr) l).getValue() - ((Numberr) r).getValue());
        }
        if (l.equals(r)) {
            return new Numberr(0);
        }
        return new Sub(l, r);
    }

    @Override public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Sub)) {
            return false;
        }
        Sub sub = (Sub) o;
        return Objects.equals(left, sub.left) && Objects.equals(right, sub.right);
    }

    @Override public int hashCode() {
        return Objects.hash(left, right);
    }
}
