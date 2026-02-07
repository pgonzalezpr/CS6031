/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Map;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 *
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteVerticesGraph for tests in GraphInstanceTest.
     */
    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph<>();
    }

    /*
     * Testing ConcreteVerticesGraph...
     */

    // Testing strategy for ConcreteVerticesGraph.toString()
    //   Variable: number of vertices and edges
    //     - 0 vertices
    //     - 1 vertex, no edges
    //     - multiple vertices with edges
    //   Variable: edge weights and labels → verify they appear in string

    @Test
    public void testToStringEmptyGraph() {
        Graph<String> g = emptyInstance();
        assertEquals("Graph:\n", g.toString());
    }

    @Test
    public void testToStringSingleVertexNoEdge() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertEquals("Graph:\n", g.toString()); // no edges to display
    }

    @Test
    public void testToStringSingleEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        String s = g.toString();
        assertTrue(s.contains("A -> B : 5"));
        assertTrue(s.startsWith("Graph:"));
    }

    @Test
    public void testToStringMultipleEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.set("C", "D", 10);
        String s = g.toString();
        assertTrue(s.contains("A -> B : 5"));
        assertTrue(s.contains("C -> D : 10"));
        assertTrue(s.startsWith("Graph:"));
    }

    @Test
    public void testSetAddsVerticesAndEdges() {
        Graph<String> g = emptyInstance();
        g.set("P", "Q", 3);
        assertTrue(g.vertices().contains("P"));
        assertTrue(g.vertices().contains("Q"));
        assertEquals(3, g.targets("P").get("Q").intValue());
    }

    @Test
    public void testSetEdgeUpdatesWeight() {
        Graph<String> g = emptyInstance();
        g.set("X", "Y", 2);
        int prev = g.set("X", "Y", 7);
        assertEquals(2, prev);
        assertEquals(7, g.targets("X").get("Y").intValue());
    }

    @Test
    public void testSetEdgeZeroRemovesEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        int prev = g.set("A", "B", 0);
        assertEquals(5, prev);
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
    }

    @Test
    public void testRemoveVertex() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.set("B", "C", 3);
        boolean removed = g.remove("B");
        assertTrue(removed);
        assertFalse(g.vertices().contains("B"));
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("C").isEmpty());
    }

    /*
     * Testing Vertex...
     */

    // Testing strategy for Vertex
    //   Variable: label
    //     - normal non-null label
    //     - null label should throw NullPointerException
    //   Variable: edges map
    //     - empty initially
    //     - add edges
    //     - remove edges
    //   Variable: immutability / defensive copies
    //     - getEdges() returns a copy

    @Test
    public void testVertexConstructionAndGetters() {
        Vertex<String> v = new Vertex("A");
        assertEquals("A", v.getLabel());
        assertTrue(v.getEdges().isEmpty());
    }

    @Test
    public void testAddEdgeAndRemoveEdge() {
        Vertex<String> v = new Vertex("A");
        v.addEdge("B", 5);
        Map<String, Integer> edges = v.getEdges();
        assertEquals(5, edges.get("B").intValue());
        v.removeEdge("B");
        assertTrue(v.getEdges().isEmpty());
    }

    @Test
    public void testEdgesDefensiveCopy() {
        Vertex<String> v = new Vertex("X");
        v.addEdge("Y", 2);
        Map<String, Integer> edges = v.getEdges();
        edges.put("Z", 99); // should not affect the vertex
        assertFalse(v.getEdges().containsKey("Z"));
    }

    @Test
    public void testVertexToString() {
        Vertex<String> v = new Vertex("A");
        v.addEdge("B", 5);
        String s = v.toString();
        assertTrue(s.contains("A"));
        assertTrue(s.contains("B"));
        assertTrue(s.contains("5"));
    }

    @Test
    public void testVertexImmutability() {
        Vertex<String> v = new Vertex("M");
        v.addEdge("N", 3);
        assertEquals("M", v.getLabel());
        assertEquals(3, v.getEdges().get("N").intValue());
    }

    @Test(expected = NullPointerException.class)
    public void testVertexConstructorNullLabel() {
        new Vertex(null);
    }
}
