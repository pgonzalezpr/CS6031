package expressivo.parser;

import expressivo.*;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.List;
import java.util.Stack;

/**
 * A listener that constructs an {@link Expression} AST from a parse tree
 * produced by ANTLR for arithmetic expressions.
 *
 * <p>This class uses a stack to build the AST in a bottom-up manner: as the
 * listener exits each parse tree node, it pops sub-expressions from the stack
 * and combines them into {@link Sum}, {@link Product}, {@link Variable}, or
 * {@link Constant} objects. After walking the entire parse tree, the root
 * {@link Expression} can be retrieved via {@link #getExpression()}.</p>
 *
 * <p>Representation Invariant:</p>
 * <ul>
 *   <li>{@code stack} contains zero or more {@link Expression} objects.</li>
 *   <li>At any call to exit a parse rule, the stack contains at least as many
 *       {@link Expression} objects as there are children of the parse rule.</li>
 * </ul>
 *
 * <p>Usage example:</p>
 * <pre>
 *   ExpressionParser parser = ...;   // ANTLR parser
 *   ParseTreeWalker walker = new ParseTreeWalker();
 *   MakeExpression listener = new MakeExpression();
 *   walker.walk(listener, parser.root());
 *   Expression expr = listener.getExpression();
 * </pre>
 */
public class MakeExpression extends ExpressionBaseListener {

    /**
     * Stack used to build the {@link Expression} AST bottom-up.
     * Each node in the parse tree pushes one or more {@link Expression} objects.
     */
    private final Stack<Expression> stack = new Stack<>();

    /**
     * Returns the {@link Expression} corresponding to the entire parse tree.
     *
     * @return the root {@link Expression} of the AST
     * @throws IllegalStateException if the stack is empty
     */
    public Expression getExpression() {
        return stack.getFirst();
    }

    @Override
    public void exitSum(ExpressionParser.SumContext ctx) {
        List<ExpressionParser.ProductContext> products = ctx.product();

        Expression sum = stack.get(stack.size() - products.size()); // first element
        for (int i = 1; i < products.size(); i++) {
            sum = new Sum(sum, stack.get(stack.size() - products.size() + i));
        }

        // remove the elements used from stack
        for (int i = 0; i < products.size(); i++) stack.pop();

        stack.push(sum);
    }


    @Override
    public void exitProduct(ExpressionParser.ProductContext ctx) {
        List<ExpressionParser.PrimitiveContext> primitives = ctx.primitive();

        Expression product = stack.get(stack.size() - primitives.size());
        for (int i = 1; i < primitives.size(); i++) {
            product = new Product(product, stack.get(stack.size() - primitives.size() + i));
        }

        for (int i = 0; i < primitives.size(); i++) stack.pop();

        stack.push(product);
    }


    @Override
    public void exitPrimitive(ExpressionParser.PrimitiveContext ctx) {
        if (ctx.NUMBER() != null) {
            stack.push(new Constant(Double.parseDouble(ctx.getText())));
        }
        else if (ctx.VARIABLE() != null) {
            stack.push(new Variable(ctx.getText()));
        }
    }
}
