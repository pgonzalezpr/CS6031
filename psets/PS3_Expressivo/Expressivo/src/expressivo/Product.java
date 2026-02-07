package expressivo;

import java.util.Map;

/**
 * An immutable multiplication expression.
 *
 * <p>Rep invariant:
 * <ul>
 *   <li>left != null</li>
 *   <li>right != null</li>
 * </ul>
 *
 * <p>Abstraction function:
 * <pre>
 *   AF(left, right) = left * right
 * </pre>
 *
 * <p>Safety from rep exposure:
 * <ul>
 *   <li>Fields are private and final</li>
 *   <li>Expression is immutable, so references to subexpressions are safe</li>
 * </ul>
 */
public final class Product implements Expression {

    private final Expression left;
    private final Expression right;

    public Product(Expression left, Expression right) {
        this.left = left;
        this.right = right;
        checkRep();
    }

    @Override
    public String toString() {
        return "(" + left.toString() + " * " + right.toString() + ")";
    }

    @Override
    public boolean equals(Object thatObject) {
        if (!(thatObject instanceof Product that)) return false;
        return this.left.equals(that.left) && this.right.equals(that.right);
    }

    @Override
    public int hashCode() {
        int result = 17; // arbitrary non-zero seed
        result = 31 * result + left.hashCode();
        result = 31 * result + right.hashCode();
        return result;
    }

    @Override
    public Expression differentiate(String variable) {
        Expression first = new Product(left.differentiate(variable), right);
        Expression second = new Product(left, right.differentiate(variable));
        return new Sum(first, second);
    }

    @Override
    public Double evaluate() {
        Double leftEval = left.evaluate();
        Double rightEval = right.evaluate();
        if (leftEval == null || rightEval == null) return null;
        else return leftEval * rightEval;
    }

    @Override
    public Expression simplify(Map<String, Double> environment) {
        // Simplify left and right recursively
        Expression simpleLeft = left.simplify(environment);
        Expression simpleRight = right.simplify(environment);

        // Try to evaluate both sides
        Double leftVal = simpleLeft.evaluate();
        Double rightVal = simpleRight.evaluate();

        // If either side is 0, the product is 0
        if ((leftVal != null && Double.compare(leftVal, 0.0) == 0) ||
                (rightVal != null && Double.compare(rightVal, 0.0) == 0)) {
            return new Constant(0);
        }

        // If both sides can be evaluated, return a Constant
        if (leftVal != null && rightVal != null) {
            return new Constant(leftVal * rightVal);
        }

        // If either side is 1, return the other side
        if (leftVal != null && Double.compare(leftVal, 1.0) == 0) return simpleRight;
        if (rightVal != null && Double.compare(rightVal, 1.0) == 0) return simpleLeft;

        // Otherwise return a new Product with simplified subexpressions
        return new Product(simpleLeft, simpleRight);
    }

    private void checkRep() {
        assert left != null;
        assert right != null;
    }
}

