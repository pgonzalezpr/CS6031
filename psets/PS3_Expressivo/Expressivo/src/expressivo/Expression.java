/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package expressivo;
import expressivo.parser.ExpressionLexer;
import expressivo.parser.ExpressionListener;
import expressivo.parser.ExpressionParser;
import expressivo.parser.MakeExpression;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;
import org.antlr.v4.gui.TreeViewer;

import javax.swing.*;
import java.util.Arrays;
import java.util.Map;

/**
 * An immutable, recursive abstract data type (ADT) representing a polynomial expression.
 *
 * <p>Expressions are abstract syntax trees (ASTs) consisting of:
 * <ul>
 *   <li>{@code Constant}: nonnegative integer or floating-point number</li>
 *   <li>{@code Variable}: nonempty, case-sensitive string of letters</li>
 *   <li>{@code Sum}: addition of two expressions</li>
 *   <li>{@code Product}: multiplication of two expressions</li>
 * </ul>
 *
 * <p>Concrete syntax like whitespace and parentheses is not represented in the AST.
 *
 * <p>Data type definition (algebraic):
 * <pre>
 * Expression = Constant(value: double)
 *            + Variable(name: String)
 *            + Sum(left: Expression, right: Expression)
 *            + Product(left: Expression, right: Expression)
 * </pre>
 *
 * <p>All implementations of Expression are immutable and recursive.
 * <p>Operations (ADT methods):
 * <ul>
 *   <li>{@code parse(String input)}: parses a string into an Expression AST</li>
 *   <li>{@code toString()}: returns a parsable string representation of this expression</li>
 *   <li>{@code equals(Object thatObject)}: returns true if two expressions are structurally equal</li>
 *   <li>{@code hashCode()}: returns a hash code consistent with equals()</li>
 * </ul>
 */
public interface Expression {

    /**
     * Parse an expression string into an Expression AST.
     * Also prints the parse tree for debugging.
     *
     * @param input expression to parse, as defined in the PS3 handout.
     * @return expression AST for the input
     * @throws IllegalArgumentException if the expression is invalid
     */
    public static Expression parse(String input) {
        try {
            // Create a character stream from the input string
            CharStream charStream = CharStreams.fromString(input);

            // Create the lexer and token stream
            ExpressionLexer lexer = new ExpressionLexer(charStream);
            CommonTokenStream tokens = new CommonTokenStream(lexer);

            // Create the parser
            ExpressionParser parser = new ExpressionParser(tokens);

            // Parse the input starting at the root rule
            ParseTree tree = parser.root();

            // Walk the parse tree to build the AST
            MakeExpression listener = new MakeExpression();
            ParseTreeWalker.DEFAULT.walk(listener, tree);

            // Return the resulting Expression
            return listener.getExpression();
        } catch (RuntimeException e) {
            // Wrap any ANTLR runtime exception as IllegalArgumentException
            throw new IllegalArgumentException("Invalid expression: " + input, e);
        }
    }

    /**
     * @return a parsable representation of this expression, such that
     * for all e:Expression, e.equals(Expression.parse(e.toString())).
     */
    @Override
    public String toString();

    /**
     * @param thatObject any object
     * @return true if and only if this and thatObject are structurally-equal
     * Expressions, as defined in the PS3 handout.
     */
    @Override
    public boolean equals(Object thatObject);

    /**
     * @return hash code value consistent with the equals() definition of structural
     * equality, such that for all e1,e2:Expression,
     *     e1.equals(e2) implies e1.hashCode() == e2.hashCode()
     */
    @Override
    public int hashCode();

    /**
     * Differentiate this expression with respect to a given variable.
     *
     * @param variable case-sensitive name of the variable to differentiate with respect to,
     *                 must be a valid variable name in this expression.
     * @return a new {@code Expression} representing the derivative of this expression
     *         with respect to {@code variable}.
     */
    public Expression differentiate(String variable);

    /**
     * Attempt to fully evaluate this expression to a numeric constant.
     *
     * @return the numeric value of this expression if it contains no variables,
     *         or if all variables appearing in the expression are bound to numeric
     *         values (via simplification beforehand). Returns:
     *         - the exact constant value for a Constant expression
     *         - the arithmetic result for Sums and Products whose operands
     *           are fully evaluatable
     *         - null if the expression contains any free variables that
     *           prevent full evaluation.
     *
     *         Implementations must not throw exceptions for legitimate
     *         expressions with variables; instead they must return null.
     */
    public Double evaluate();

    /**
     * Simplify this expression by applying algebraic rules and substituting known
     * variable values from the given environment.
     *
     * @param environment a mapping from variable names (case-sensitive nonempty strings
     *                    of letters) to their numeric values. Must not be null. Variables
     *                    not in the map are left unchanged.
     * @return an Expression structurally equivalent to this one, but with:
     *         - variables replaced by Constants when bound in the environment
     *         - subexpressions that reduce to a single constant collapsed into
     *           a Constant
     *         - algebraic identities applied where possible, e.g.:
     *             x + 0 → x
     *             0 + x → x
     *             x * 1 → x
     *             1 * x → x
     *             x * 0 → 0
     *         The result is mathematically equivalent to this expression under
     *         the given environment, but not necessarily fully simplified
     *         or in canonical form.
     */
    public Expression simplify(Map<String, Double> environment);
}


