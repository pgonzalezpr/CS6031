package expressivo;

import java.util.Map;

/**
 * An immutable constant expression.
 *
 * <p>Rep invariant:
 * <ul>
 *   <li>value is finite (not NaN, not ±Infinity)</li>
 *   <li>value >= 0</li>
 * </ul>
 *
 * <p>Abstraction function:
 * <pre>
 *   AF(value) = the constant nonnegative number represented by this expression
 * </pre>
 *
 * <p>Safety from rep exposure:
 * <ul>
 *   <li>{@code value} is a primitive, so no rep exposure</li>
 * </ul>
 */
public final class Constant implements Expression {

    private final double value;

    public Constant(double value) {
        this.value = value;
        checkRep();
    }

    @Override
    public String toString() {
        if (value == (long) value) {       // value is a whole number
            return String.valueOf((long) value);
        } else {
            return String.valueOf(value);
        }
    }

    @Override
    public boolean equals(Object thatObject) {
        if (!(thatObject instanceof Constant that)) return false;
        return Double.compare(this.value, that.value) == 0;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(value);
    }

    @Override
    public Expression differentiate(String variable) {
        return new Constant(0);
    }

    @Override
    public Double evaluate() {
        return this.value;
    }

    @Override
    public Expression simplify(Map<String, Double> environment) {
        return new Constant(this.value);
    }

    private void checkRep() {
        assert !Double.isNaN(value);
        assert !Double.isInfinite(value);
        assert value >= 0;
    }
}

