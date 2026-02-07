package expressivo;

import java.util.Map;

/**
 * An immutable addition expression.
 *
 * <p>Rep invariant:
 * <ul>
 *   <li>left != null</li>
 *   <li>right != null</li>
 * </ul>
 *
 * <p>Abstraction function:
 * <pre>
 *   AF(left, right) = left + right
 * </pre>
 *
 * <p>Safety from rep exposure:
 * <ul>
 *   <li>Fields are private and final</li>
 *   <li>Expression is immutable, so references to subexpressions are safe</li>
 * </ul>
 */
public final class Sum implements Expression {

    private final Expression left;
    private final Expression right;

    public Sum(Expression left, Expression right) {
        this.left = left;
        this.right = right;
        checkRep();
    }

    @Override
    public String toString() {
        return "(" + left.toString() + " + " + right.toString() + ")";
    }

    @Override
    public boolean equals(Object thatObject) {
        if (!(thatObject instanceof Sum that)) return false;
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
        return new Sum(left.differentiate(variable), right.differentiate(variable));
    }

    @Override
    public Double evaluate() {
        Double leftEval = left.evaluate();
        Double rightEval = right.evaluate();
        if (leftEval == null || rightEval == null) return null;
        return leftEval + rightEval;
    }

    @Override
    public Expression simplify(Map<String, Double> environment) {
        // Simplify left and right recursively
        Expression simpleLeft = left.simplify(environment);
        Expression simpleRight = right.simplify(environment);

        // If both sides can be evaluated, return a constant
        Double leftVal = simpleLeft.evaluate();
        Double rightVal = simpleRight.evaluate();
        if (leftVal != null && rightVal != null) {
            return new Constant(leftVal + rightVal);
        }

        // If either side is zero, return the other side
        if (leftVal != null && Double.compare(leftVal, 0.0) == 0) return simpleRight;
        if (rightVal != null && Double.compare(rightVal, 0.0) == 0) return simpleLeft;

        // Otherwise return a new Sum
        return new Sum(simpleLeft, simpleRight);
    }

    private void checkRep() {
        assert left != null;
        assert right != null;
    }
}


