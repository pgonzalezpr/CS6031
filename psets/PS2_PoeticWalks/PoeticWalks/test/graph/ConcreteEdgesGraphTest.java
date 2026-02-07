/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Map;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 *
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteEdgesGraph for tests in GraphInstanceTest.
     */
    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    /*
     * Testing ConcreteEdgesGraph...
     */

    // Testing strategy for ConcreteEdgesGraph.toString()
    //   Variable: number of edges in the graph
    //     - 0 edges → should print "Graph:\n" only
    //     - 1 edge → should print that edge
    //     - multiple edges → should print all edges
    //   Variable: edge weights and vertices → toString should include source, target, weight

    @Test
    public void testToStringEmptyGraph() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        assertEquals("Graph:\n", g.toString());
    }

    @Test
    public void testToStringSingleEdge() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.set("A", "B", 5);
        String result = g.toString();
        assertTrue(result.contains("A -> B : 5"));
        assertTrue(result.startsWith("Graph:"));
    }

    @Test
    public void testToStringMultipleEdges() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.set("A", "B", 5);
        g.set("C", "D", 10);
        String result = g.toString();
        assertTrue(result.contains("A -> B : 5"));
        assertTrue(result.contains("C -> D : 10"));
        assertTrue(result.startsWith("Graph:"));
    }

    /*
     * Testing Edge...
     */

    // Testing strategy for Edge
    //   Variable: weight value
    //     - positive integer → normal construction
    //     - zero or negative → invalid (should checkRep asserts)
    //   Variable: source and target
    //     - non-null → normal
    //     - null → constructor throws NullPointerException
    //   Variable: immutability
    //     - ensure getters return correct values
    //     - changing retrieved Strings doesn't affect Edge (Strings are immutable)

    @Test
    public void testEdgeConstructionAndGetters() {
        Edge e = new Edge("A", "B", 7);
        assertEquals("A", e.getSource());
        assertEquals("B", e.getTarget());
        assertEquals(7, e.getWeight());
    }

    @Test(expected = AssertionError.class)
    public void testEdgeWeightZeroAssertion() {
        // Requires assertions enabled (-ea)
        new Edge("A", "B", 0); // weight zero should violate checkRep
    }

    @Test(expected = AssertionError.class)
    public void testEdgeWeightNegativeAssertion() {
        // Requires assertions enabled (-ea)
        new Edge("A", "B", -5); // negative weight should violate checkRep
    }

    @Test(expected = NullPointerException.class)
    public void testEdgeConstructorNullSource() {
        new Edge(null, "B", 5);
    }

    @Test(expected = NullPointerException.class)
    public void testEdgeConstructorNullTarget() {
        new Edge("A", null, 5);
    }

    @Test
    public void testEdgeToString() {
        Edge e = new Edge("X", "Y", 12);
        String s = e.toString();
        assertTrue(s.contains("X"));
        assertTrue(s.contains("Y"));
        assertTrue(s.contains("12"));
    }

    // Additional test: ensure ConcreteEdgesGraph enforces positive weights
    @Test
    public void testSetEdgeWithZeroWeightRemovesEdge() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.set("A", "B", 5);
        int prev = g.set("A", "B", 0);
        assertEquals(5, prev);
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
    }

    @Test
    public void testSetEdgeAddsVerticesIfMissing() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.set("P", "Q", 2);
        assertTrue(g.vertices().contains("P"));
        assertTrue(g.vertices().contains("Q"));
    }
}

