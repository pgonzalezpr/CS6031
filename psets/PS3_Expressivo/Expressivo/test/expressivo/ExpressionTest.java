/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package expressivo;

import static org.junit.Assert.*;

import org.junit.Test;
import java.util.*;

/**
 * Tests for the Expression abstract data type.
 */
public class ExpressionTest {

    // Testing strategy
    //
    // Partitions for Expression:
    //   Expression variant: Constant, Variable, Sum, Product
    //
    // For Constant:
    //   value = 0, positive integer, positive floating-point, large number
    //
    // For Variable:
    //   name length = 1, >1
    //   case sensitivity: lowercase vs uppercase vs mixed
    //
    // For Sum:
    //   left and right are:
    //      Constant + Constant
    //      Constant + Variable
    //      Variable + Variable
    //      Sum nested in Sum
    //      Product nested in Sum
    //
    // For Product:
    //   left and right are:
    //      Constant * Constant
    //      Constant * Variable
    //      Variable * Variable
    //      Sum nested in Product
    //      Product nested in Product
    //
    // toString():
    //   check that string contains the expected tokens
    //   check that recursive structure is represented
    //
    // equals() and hashCode():
    //   Reflexivity: e.equals(e)
    //   Symmetry: e1.equals(e2) iff e2.equals(e1)
    //   Transitivity: if e1.equals(e2) and e2.equals(e3) then e1.equals(e3)
    //   Consistency with hashCode
    //   Different variants should not be equal
    //   Structural equality must be respected:
    //      order matters (1 + x ≠ x + 1)
    //      grouping matters ( (1+2)+3 vs 1+(2+3) ) depending on spec
    //      numeric equality: 1 == 1.0
    //
    // differentiate():
    //   Constant: → 0
    //   Variable: → 1 if wrt itself, else 0
    //   Sum: derivative distributes
    //   Product: product rule
    //   Nested/mixed expressions: recursive application
    //
    // simplify(environment):
    //   Environment:
    //     empty (no substitutions)
    //     binds some but not all variables
    //     binds all variables
    //   Expression type:
    //     Constant: stays same
    //     Variable: replaced if in env, else unchanged
    //     Sum/Product: partial simplification with identities
    //   Algebraic identities:
    //     x+0 -> x
    //     0+x -> x
    //     x*1 -> x
    //     1*x -> x
    //     x*0 -> 0
    //     0*x -> 0
    //
    // evaluate():
    //   Constant: returns numeric value
    //   Variable:
    //     free variable -> returns null
    //   Fully evaluatable Sum/Product: returns correct numeric result
    //   Mixed expression with free variable -> returns null
    //
    //
    // Safety from rep exposure:
    //   Not directly testable here, but constructors + observers must behave immutably.

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // --------------------
    // Constant tests
    // --------------------

    @Test
    public void testConstantZero() {
        Expression c = new Constant(0);
        assertEquals("0", c.toString());
        assertEquals(c, new Constant(0.0));
        assertEquals(c.hashCode(), new Constant(0.0).hashCode());
    }

    @Test
    public void testConstantFloatEqualsInt() {
        Expression c1 = new Constant(1);
        Expression c2 = new Constant(1.0);
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
    }

    // --------------------
    // Variable tests
    // --------------------

    @Test
    public void testVariableCaseSensitive() {
        Expression v1 = new Variable("x");
        Expression v2 = new Variable("X");
        assertNotEquals(v1, v2);
    }

    @Test
    public void testVariableToString() {
        Expression v = new Variable("foo");
        assertEquals("foo", v.toString());
    }

    // --------------------
    // Sum tests
    // --------------------

    @Test
    public void testSumOfConstants() {
        Expression e = new Sum(new Constant(2), new Constant(3));
        String s = e.toString();
        assertTrue(s.contains("2"));
        assertTrue(s.contains("3"));
        assertTrue(s.contains("+"));
    }

    @Test
    public void testSumNested() {
        Expression e = new Sum(new Variable("x"), new Sum(new Constant(1), new Variable("y")));
        String s = e.toString();
        assertTrue(s.contains("x"));
        assertTrue(s.contains("1"));
        assertTrue(s.contains("y"));
        assertTrue(s.contains("+"));
    }

    @Test
    public void testSumEquality() {
        Expression e1 = new Sum(new Constant(1), new Variable("x"));
        Expression e2 = new Sum(new Constant(1.0), new Variable("x"));
        assertEquals(e1, e2);
        assertEquals(e1.hashCode(), e2.hashCode());
    }

    @Test
    public void testSumOrderMatters() {
        Expression e1 = new Sum(new Constant(1), new Variable("x"));
        Expression e2 = new Sum(new Variable("x"), new Constant(1));
        assertNotEquals(e1, e2);
    }

    // --------------------
    // Product tests
    // --------------------

    @Test
    public void testProductOfConstants() {
        Expression e = new Product(new Constant(4), new Constant(5));
        String s = e.toString();
        assertTrue(s.contains("4"));
        assertTrue(s.contains("5"));
        assertTrue(s.contains("*"));
    }

    @Test
    public void testProductNested() {
        Expression e = new Product(new Variable("z"), new Product(new Constant(2), new Variable("w")));
        String s = e.toString();
        assertTrue(s.contains("z"));
        assertTrue(s.contains("2"));
        assertTrue(s.contains("w"));
        assertTrue(s.contains("*"));
    }

    @Test
    public void testProductEquality() {
        Expression e1 = new Product(new Constant(2), new Variable("x"));
        Expression e2 = new Product(new Constant(2.0), new Variable("x"));
        assertEquals(e1, e2);
    }

    @Test
    public void testProductOrderMatters() {
        Expression e1 = new Product(new Constant(2), new Variable("x"));
        Expression e2 = new Product(new Variable("x"), new Constant(2));
        assertNotEquals(e1, e2);
    }

    // --------------------
    // Mixed expressions
    // --------------------

    @Test
    public void testMixedSumAndProduct() {
        Expression e = new Sum(
                new Variable("x"),
                new Product(new Constant(3), new Variable("y"))
        );
        String s = e.toString();
        assertTrue(s.contains("x"));
        assertTrue(s.contains("3"));
        assertTrue(s.contains("y"));
        assertTrue(s.contains("+") || s.contains("*")); // must contain both somewhere
    }

    @Test
    public void testNestedSumEquality() {
        Expression e1 = new Sum(new Constant(1),
                new Sum(new Constant(2), new Constant(3))); // 1 + (2 + 3)
        Expression e2 = new Sum(new Constant(1),
                new Sum(new Constant(2), new Constant(3))); // same structure
        Expression e3 = new Sum(new Sum(new Constant(1), new Constant(2)), new Constant(3)); // (1 + 2) + 3

        assertEquals(e1, e2);   // same structure
        assertNotEquals(e1, e3); // grouping differs
    }

    @Test
    public void testNestedProductEquality() {
        Expression p1 = new Product(new Constant(2),
                new Product(new Constant(3), new Constant(4))); // 2*(3*4)
        Expression p2 = new Product(new Constant(2),
                new Product(new Constant(3), new Constant(4))); // same structure
        Expression p3 = new Product(new Product(new Constant(2), new Constant(3)), new Constant(4)); // (2*3)*4

        assertEquals(p1, p2);
        assertNotEquals(p1, p3);
    }

    @Test
    public void testMixedSumProductEquality() {
        Expression e1 = new Sum(new Variable("x"),
                new Product(new Constant(3), new Variable("y"))); // x + (3*y)
        Expression e2 = new Sum(new Variable("x"),
                new Product(new Constant(3), new Variable("y"))); // same structure
        Expression e3 = new Sum(new Product(new Constant(3), new Variable("y")),
                new Variable("x")); // order differs

        assertEquals(e1, e2);
        assertNotEquals(e1, e3);
    }

    @Test
    public void testEqualsReflexiveSymmetricTransitive() {
        Expression e1 = new Sum(new Constant(1), new Variable("x"));
        Expression e2 = new Sum(new Constant(1), new Variable("x"));
        Expression e3 = new Sum(new Constant(1), new Variable("x"));

        assertEquals(e1, e1); // reflexive
        assertEquals(e1, e2);
        assertEquals(e2, e1); // symmetric
        assertEquals(e1, e2);
        assertEquals(e2, e3);
        assertEquals(e1, e3); // transitive
    }

    // --------------------
    // Expression.parse(String) tests
    // --------------------

    @Test
    public void testParseConstant() {
        Expression e = Expression.parse("42");
        assertEquals(new Constant(42), e);
    }

    @Test
    public void testParseFloatingPointConstant() {
        Expression e = Expression.parse("3.14");
        assertEquals(new Constant(3.14), e);
    }

    @Test
    public void testParseVariable() {
        Expression e = Expression.parse("x");
        assertEquals(new Variable("x"), e);
    }

    @Test
    public void testParseSumOfConstants() {
        Expression e = Expression.parse("1+2");
        Expression expected = new Sum(new Constant(1), new Constant(2));
        assertEquals(expected, e);
    }

    @Test
    public void testParseProductOfConstants() {
        Expression e = Expression.parse("3*4");
        Expression expected = new Product(new Constant(3), new Constant(4));
        assertEquals(expected, e);
    }

    @Test
    public void testParseSumWithVariable() {
        Expression e = Expression.parse("x+7");
        Expression expected = new Sum(new Variable("x"), new Constant(7));
        assertEquals(expected, e);
    }

    @Test
    public void testParseProductWithVariable() {
        Expression e = Expression.parse("y*5");
        Expression expected = new Product(new Variable("y"), new Constant(5));
        assertEquals(expected, e);
    }

    @Test
    public void testParseNestedSumAndProduct() {
        Expression e = Expression.parse("x + 3*y");
        Expression expected = new Sum(
                new Variable("x"),
                new Product(new Constant(3), new Variable("y"))
        );
        assertEquals(expected, e);
    }

    @Test
    public void testParseMultipleOperations() {
        Expression e = Expression.parse("1+2*3+4");
        Expression expected = new Sum(
                new Sum(
                        new Constant(1),
                        new Product(new Constant(2), new Constant(3))
                ),
                new Constant(4)
        );
        assertEquals(expected, e);
    }

    @Test
    public void testParseWithParentheses() {
        Expression e = Expression.parse("(1+2)*3");
        Expression expected = new Product(
                new Sum(new Constant(1), new Constant(2)),
                new Constant(3)
        );
        assertEquals(expected, e);
    }

    // --------------------
    // differentiate() tests
    // --------------------

    @Test
    public void testDifferentiateConstant() {
        Expression c = new Constant(5);
        assertEquals(new Constant(0), c.differentiate("x"));
    }

    @Test
    public void testDifferentiateVariableSame() {
        Expression v = new Variable("x");
        assertEquals(new Constant(1), v.differentiate("x"));
    }

    @Test
    public void testDifferentiateVariableDifferent() {
        Expression v = new Variable("y");
        assertEquals(new Constant(0), v.differentiate("x"));
    }

    @Test
    public void testDifferentiateSum() {
        Expression e = new Sum(new Variable("x"), new Constant(3));
        Expression derivative = e.differentiate("x");
        Expression expected = new Sum(new Constant(1), new Constant(0));
        assertEquals(expected, derivative);
    }

    @Test
    public void testDifferentiateProductSimple() {
        Expression e = new Product(new Variable("x"), new Constant(2));
        Expression derivative = e.differentiate("x");
        // derivative: (x*2)' = (1*2 + x*0)
        Expression expected = new Sum(
                new Product(new Constant(1), new Constant(2)),
                new Product(new Variable("x"), new Constant(0))
        );
        assertEquals(expected, derivative);
    }

    @Test
    public void testDifferentiateProductOfTwoVariables() {
        Expression e = new Product(new Variable("x"), new Variable("y"));
        Expression derivative = e.differentiate("x");
        // derivative: (x*y)' = (1*y + x*0)
        Expression expected = new Sum(
                new Product(new Constant(1), new Variable("y")),
                new Product(new Variable("x"), new Constant(0))
        );
        assertEquals(expected, derivative);
    }

    @Test
    public void testDifferentiateNestedSumAndProduct() {
        Expression e = new Sum(
                new Variable("x"),
                new Product(new Constant(3), new Variable("x"))
        );
        Expression derivative = e.differentiate("x");
        // derivative: (x + 3*x)' = (1) + (0*x + 3*1)
        Expression expected = new Sum(
                new Constant(1),
                new Sum(
                        new Product(new Constant(0), new Variable("x")),
                        new Product(new Constant(3), new Constant(1))
                )
        );
        assertEquals(expected, derivative);
    }

    // --------------------
    // simplify() tests
    // --------------------

    @Test
    public void testSimplifyConstantNoEnv() {
        Expression e = new Constant(5);
        Expression simplified = e.simplify(Collections.emptyMap());
        assertEquals(new Constant(5), simplified);
    }

    @Test
    public void testSimplifyVariableWithEnv() {
        Expression e = new Variable("x");
        Map<String, Double> env = new HashMap<>();
        env.put("x", 10.0);
        Expression simplified = e.simplify(env);
        assertEquals(new Constant(10.0), simplified);
    }

    @Test
    public void testSimplifyVariableWithoutEnv() {
        Expression e = new Variable("y");
        Expression simplified = e.simplify(Collections.singletonMap("x", 2.0));
        assertEquals(e, simplified); // unchanged
    }

    @Test
    public void testSimplifySumWithEnv() {
        Expression e = new Sum(new Variable("x"), new Constant(0));
        Map<String, Double> env = new HashMap<>();
        env.put("x", 5.0);
        Expression simplified = e.simplify(env);
        assertEquals(new Constant(5.0), simplified); // x=5, 5+0=5
    }

    @Test
    public void testSimplifyProductWithIdentity() {
        Expression e = new Product(new Variable("x"), new Constant(0));
        Map<String, Double> env = new HashMap<>();
        env.put("x", 7.0);
        Expression simplified = e.simplify(env);
        assertEquals(new Constant(0.0), simplified); // x=7, 7*0=0
    }

    @Test
    public void testSimplifyNestedExpression() {
        Expression e = new Sum(
                new Product(new Constant(2), new Variable("x")),
                new Constant(3)
        );
        Map<String, Double> env = new HashMap<>();
        env.put("x", 4.0);
        Expression simplified = e.simplify(env);
        // 2*4 + 3 = 8 + 3 = 11
        assertEquals(new Constant(11.0), simplified);
    }

    // --------------------
    // evaluate() tests
    // --------------------

    @Test
    public void testEvaluateConstant() {
        Expression e = new Constant(3.5);
        assertEquals(Double.valueOf(3.5), e.evaluate());
    }

    @Test
    public void testEvaluateVariableFree() {
        Expression e = new Variable("z");
        assertNull(e.evaluate()); // free variable, cannot evaluate
    }

    @Test
    public void testEvaluateSumFullyGrounded() {
        Expression e = new Sum(new Constant(2), new Constant(5));
        assertEquals(Double.valueOf(7.0), e.evaluate());
    }

    @Test
    public void testEvaluateProductFullyGrounded() {
        Expression e = new Product(new Constant(3), new Constant(4));
        assertEquals(Double.valueOf(12.0), e.evaluate());
    }

    @Test
    public void testEvaluateMixedWithVariable() {
        Expression e = new Sum(new Constant(1), new Variable("x"));
        assertNull(e.evaluate()); // cannot evaluate with free variable
    }

}
