package ru.nsu.iyaroslavtsev.task113;

import java.util.Map;
import java.util.Objects;

/**
 * Numberr class.
 */
class Numberr extends Expression {

    private final double value;

    /**
     * Sets value.
     *
     * @param value - value.
     */
    public Numberr(double value) {
        this.value = value;
    }

    public double getValue() {
        return value;
    }

    @Override public void insert(StringBuilder expr) {
        expr.append(value);
    }

    @Override public Expression derivative(String var) {
        return new Numberr(0);
    }

    @Override public double eval(Map<String, Double> vars) {
        return value;
    }

    @Override public Expression simplify() {
        return new Numberr(value);
    }

    @Override public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Numberr)) {
            return false;
        }
        Numberr numberr = (Numberr) o;
        return Double.compare(numberr.value + 0.0, value + 0.0) == 0;
    }

    @Override public int hashCode() {
        return Objects.hash(value + 0.0);
    }
}
