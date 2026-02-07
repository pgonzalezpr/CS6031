package expressivo;

import java.util.Map;

/**
 * An immutable variable expression.
 *
 * <p>Rep invariant:
 * <ul>
 *   <li>name is nonempty</li>
 *   <li>name consists only of letters (A–Z, a–z)</li>
 * </ul>
 *
 * <p>Abstraction function:
 * <pre>
 *   AF(name) = the variable with identifier name
 * </pre>
 *
 * <p>Safety from rep exposure:
 * <ul>
 *   <li>{@code name} is a String, which is immutable in Java</li>
 * </ul>
 */
public final class Variable implements Expression {

    private final String name;

    public Variable(String name) {
        this.name = name;
        checkRep();
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object thatObject) {
        if (!(thatObject instanceof Variable that)) return false;
        return this.name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public Expression differentiate(String variable) {
        return variable.equals(this.name) ? new Constant(1) : new Constant(0);
    }

    @Override
    public Double evaluate() {
        return null;
    }

    @Override
    public Expression simplify(Map<String, Double> environment) {
        Double value = environment.get(this.name);
        return value != null ?  new Constant(value) : new Variable(this.name);
    }

    private void checkRep() {
        assert name != null : "name cannot be null";
        assert !name.isEmpty() : "name cannot be empty";
        assert name.matches("[A-Za-z]+") : "name must contain only letters A–Z or a–z";
    }
}


