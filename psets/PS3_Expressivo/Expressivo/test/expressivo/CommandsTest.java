/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package expressivo;

import static org.junit.Assert.*;

import org.junit.Test;
import java.util.*;

/**
 * Tests for the static methods of Commands.
 */
public class CommandsTest {

    // Testing strategy
    //   Partition the input expression into:
    //     - constants
    //     - single variables
    //     - sums
    //     - products
    //     - nested expressions
    //   Partition the variable argument (for differentiate) into:
    //     - variable appears in expression
    //     - variable does not appear in expression
    //   Partition the environment argument (for simplify) into:
    //     - empty environment
    //     - environment binds some variables
    //     - environment binds all variables
    //   Also test invalid input for expression and variable

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    /* Helper to compare two expressions structurally */
    private static void assertExpressionEquals(String expected, String actual) {
        Expression expectedExpr = Expression.parse(expected);
        Expression actualExpr = Expression.parse(actual);
        assertEquals(expectedExpr, actualExpr);
    }

    // --- Tests for Commands.differentiate() ---

    @Test public void testDifferentiateConstant() {
        assertExpressionEquals("0", Commands.differentiate("5", "x"));
    }

    @Test public void testDifferentiateVariableSame() {
        assertExpressionEquals("1", Commands.differentiate("x", "x"));
    }

    @Test public void testDifferentiateVariableDifferent() {
        assertExpressionEquals("0", Commands.differentiate("y", "x"));
    }

    @Test public void testDifferentiateSum() {
        assertExpressionEquals("(1 + 0)", Commands.differentiate("(x + 2)", "x"));
    }

    @Test public void testDifferentiateProduct() {
        assertExpressionEquals("((1 * x) + (x * 1))", Commands.differentiate("(x * x)", "x"));
    }

    @Test public void testDifferentiateNested() {
        assertExpressionEquals("(((1 + 0) * x) + ((x + 2) * 1))",
                Commands.differentiate("((x + 2) * x)", "x"));
    }

    @Test(expected=IllegalArgumentException.class)
    public void testDifferentiateInvalidExpression() {
        Commands.differentiate("x +", "x");
    }

    @Test(expected=IllegalArgumentException.class)
    public void testDifferentiateInvalidVariable() {
        Commands.differentiate("x", "");
    }

    // --- Tests for Commands.simplify() ---

    @Test public void testSimplifyConstantNoEnv() {
        assertExpressionEquals("5", Commands.simplify("5", Collections.emptyMap()));
    }

    @Test public void testSimplifyVariableBound() {
        Map<String,Double> env = Map.of("x", 10.0);
        assertExpressionEquals("10", Commands.simplify("x", env));
    }

    @Test public void testSimplifyVariableUnbound() {
        Map<String,Double> env = Map.of("y", 5.0);
        assertExpressionEquals("x", Commands.simplify("x", env)); // x not in env, stays
    }

    @Test public void testSimplifySumWithEnv() {
        Map<String,Double> env = Map.of("x", 3.0);
        assertExpressionEquals("5", Commands.simplify("(x + 2)", env)); // 3 + 2 = 5
    }

    @Test public void testSimplifyProductWithEnv() {
        Map<String,Double> env = Map.of("x", 4.0);
        assertExpressionEquals("0", Commands.simplify("(x * 0)", env)); // 4*0 = 0
    }

    @Test public void testSimplifyNestedExpression() {
        Map<String,Double> env = Map.of("x", 4.0);
        assertExpressionEquals("11", Commands.simplify("((2 * x) + 3)", env)); // 2*4 + 3 = 11
    }

    @Test(expected=IllegalArgumentException.class)
    public void testSimplifyInvalidExpression() {
        Commands.simplify("x +", Map.of("x", 1.0));
    }
}



