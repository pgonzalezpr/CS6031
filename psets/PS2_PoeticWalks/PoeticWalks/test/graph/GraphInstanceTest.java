package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 *
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {

    // Testing strategy
    //
    // add(vertex):
    //   Variable: whether vertex already exists in the graph
    //     - vertex not in graph → add succeeds, returns true
    //     - vertex already in graph → add fails, returns false
    //   Variable: number of distinct vertices added
    //     - multiple distinct vertices can be added
    //
    // set(source, target, weight):
    //   Variable: weight value
    //     - weight > 0, no previous edge → new edge added
    //     - weight > 0, edge exists → edge weight updated
    //     - weight == 0, edge exists → edge removed
    //     - weight == 0, edge does not exist → no effect
    //   Variable: presence of source/target in graph
    //     - both missing → both added implicitly
    //     - one missing → that one added implicitly
    //
    // remove(vertex):
    //   Variable: whether vertex exists in graph
    //     - vertex exists with edges → removed, edges cleaned
    //     - vertex exists without edges → removed cleanly
    //     - vertex does not exist → no effect
    //
    // vertices():
    //   Variable: number of vertices in graph
    //     - 0 → empty set
    //     - >0 → set of vertices returned
    //     - after removal → set updated
    //
    // sources(target):
    //   Variable: number of incoming edges to target
    //     - target not in graph → empty map
    //     - target in graph with 0 incoming edges → empty map
    //     - target in graph with 1 incoming edge → singleton map
    //     - target in graph with multiple incoming edges → multi-entry map
    //
    // targets(source):
    //   Variable: number of outgoing edges from source
    //     - source not in graph → empty map
    //     - source in graph with 0 outgoing edges → empty map
    //     - source in graph with 1 outgoing edge → singleton map
    //     - source in graph with multiple outgoing edges → multi-entry map

    /**
     * Overridden by implementation-specific test classes.
     *
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    // add(vertex) tests
    @Test
    public void testAddVertexOnceAndTwice() {
        Graph<String> g = emptyInstance();
        assertTrue("should return true when adding new vertex", g.add("A"));
        assertFalse("should return false when adding duplicate vertex", g.add("A"));
        assertEquals("graph should contain only one vertex",
                Collections.singleton("A"), g.vertices());
    }

    // set(source, target, weight) tests
    @Test
    public void testSetNewEdgeAndUpdateAndRemove() {
        Graph<String> g = emptyInstance();
        // new edge
        assertEquals("no previous edge", 0, g.set("A", "B", 5));
        assertEquals("weight should be updated",
                Integer.valueOf(5), g.targets("A").get("B"));
        // update edge
        assertEquals("previous weight should be returned", 5, g.set("A", "B", 10));
        assertEquals("new weight should be reflected",
                Integer.valueOf(10), g.targets("A").get("B"));
        // remove edge
        assertEquals("previous weight should be returned", 10, g.set("A", "B", 0));
        assertFalse("edge should be removed", g.targets("A").containsKey("B"));
    }

    @Test
    public void testSetImplicitVertexAddition() {
        Graph<String> g = emptyInstance();
        g.set("X", "Y", 7);
        assertTrue("graph should contain implicitly added source", g.vertices().contains("X"));
        assertTrue("graph should contain implicitly added target", g.vertices().contains("Y"));
    }

    @Test
    public void testSetRemoveNonexistentEdge() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals("removing nonexistent edge should return 0", 0, g.set("A", "B", 0));
    }

    // remove(vertex) tests
    @Test
    public void testRemoveVertexWithEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.set("C", "A", 4);
        assertTrue("vertex A should be removed", g.remove("A"));
        assertFalse("removed vertex should not appear in vertices", g.vertices().contains("A"));
        assertFalse("edges from A should be removed", g.targets("A").containsKey("B"));
        assertFalse("edges to A should be removed", g.sources("A").containsKey("C"));
    }

    @Test
    public void testRemoveNonExistentVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse("removing non-existent vertex should return false", g.remove("B"));
        assertEquals("vertex A should still exist",
                Collections.singleton("A"), g.vertices());
    }

    // sources(target) and targets(source) tests
    @Test
    public void testSourcesAndTargets() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("C", "B", 2);
        g.set("A", "D", 3);

        assertEquals("sources of B should be A and C with weights",
                Map.of("A", 1, "C", 2), g.sources("B"));
        assertEquals("targets of A should be B and D with weights",
                Map.of("B", 1, "D", 3), g.targets("A"));
    }

    @Test
    public void testSourcesAndTargetsEmptyCases() {
        Graph<String> g = emptyInstance();
        assertTrue("sources of non-existent vertex should be empty", g.sources("X").isEmpty());
        assertTrue("targets of non-existent vertex should be empty", g.targets("Y").isEmpty());

        g.add("Z");
        assertTrue("sources of isolated vertex should be empty", g.sources("Z").isEmpty());
        assertTrue("targets of isolated vertex should be empty", g.targets("Z").isEmpty());
    }
}
