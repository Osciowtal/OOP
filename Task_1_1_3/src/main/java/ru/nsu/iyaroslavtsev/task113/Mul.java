package ru.nsu.iyaroslavtsev.task113;

import java.util.Map;
import java.util.Objects;

/**
 * Mul class.
 */
class Mul extends Expression {

    private final Expression left;
    private final Expression right;

    /**
     * Sets left / right expressions.
     *
     * @param l - left.
     * @param r - right.
     */
    public Mul(Expression l, Expression r) {
        left = l;
        right = r;
    }

    @Override public void insert(StringBuilder expr) {
        expr.append('(');
        left.insert(expr);
        expr.append('*');
        right.insert(expr);
        expr.append(')');
    }

    // (u*v)' = u'*v + u*v'
    @Override public Expression derivative(String var) {
        return new Add(
                new Mul(left.derivative(var), right),
                new Mul(left, right.derivative(var))
        );
    }

    @Override public double eval(Map<String, Double> vars) {
        return left.eval(vars) * right.eval(vars);
    }

    @Override public Expression simplify() {
        Expression l = left.simplify();
        Expression r = right.simplify();

        if (l instanceof Numberr && r instanceof Numberr) {
            return new Numberr(((Numberr) l).getValue() * ((Numberr) r).getValue());
        }
        if (l instanceof Numberr) {
            double val = ((Numberr) l).getValue();
            if (val == 0.0) {
                return new Numberr(0);
            }
            if (val == 1.0) {
                return r;
            }
        }
        if (r instanceof Numberr) {
            double val = ((Numberr) r).getValue();
            if (val == 0.0) {
                return new Numberr(0);
            }
            if (val == 1.0) {
                return l;
            }
        }
        return new Mul(l, r);
    }

    @Override public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Mul)) {
            return false;
        }
        Mul mul = (Mul) o;
        return Objects.equals(left, mul.left) && Objects.equals(right, mul.right);
    }

    @Override public int hashCode() {
        return Objects.hash(left, right);
    }
}
