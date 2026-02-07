/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for static methods of Graph.
 *
 * To facilitate testing multiple implementations of Graph, instance methods are
 * tested in GraphInstanceTest.
 */
public class GraphStaticTest {

    // Testing strategy
    //   empty()
    //     - no inputs, only output is empty graph
    //     - observe with vertices()
    //   generic type L
    //     - String
    //     - Integer
    //     - custom immutable class

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testEmptyVerticesEmpty() {
        assertEquals("expected empty() graph to have no vertices",
                Collections.emptySet(), Graph.empty().vertices());
    }

    @Test
    public void testEmptyGraphWithIntegerLabels() {
        Graph<Integer> g = Graph.empty();
        assertTrue("empty integer graph should have no vertices", g.vertices().isEmpty());
        g.add(42);
        Set<Integer> vertices = g.vertices();
        assertEquals(1, vertices.size());
        assertTrue(vertices.contains(42));
    }

    // Custom immutable class for testing generic vertex labels
    static class Point {
        final int x;
        final int y;
        Point(int x, int y) { this.x = x; this.y = y; }
        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Point)) return false;
            Point p = (Point) o;
            return this.x == p.x && this.y == p.y;
        }
        @Override
        public int hashCode() {
            return 31 * x + y;
        }
        @Override
        public String toString() {
            return "(" + x + "," + y + ")";
        }
    }

    @Test
    public void testEmptyGraphWithCustomLabels() {
        Graph<Point> g = Graph.empty();
        Point p1 = new Point(1, 2);
        Point p2 = new Point(3, 4);
        g.add(p1);
        g.add(p2);
        Set<Point> vertices = g.vertices();
        assertEquals(2, vertices.size());
        assertTrue(vertices.contains(p1));
        assertTrue(vertices.contains(p2));

        // also test adding an edge
        g.set(p1, p2, 10);
        assertEquals(Integer.valueOf(10), g.targets(p1).get(p2));
        assertEquals(Integer.valueOf(10), g.sources(p2).get(p1));
    }
}

