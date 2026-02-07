/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.*;

/**
 * An implementation of Graph using a list of edges and a set of vertices.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph<L> implements Graph<L> {

    private final Set<L> vertices = new HashSet<>();
    private final List<Edge<L>> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = a weighted directed graph with
    //   vertex set = vertices
    //   and edge set = { (e.source, e.target, e.weight) | e in edges }.
    //
    // Representation invariant:
    //   - vertices contains all endpoints of all edges
    //   - edges contains no duplicate edges with same source & target
    //   - all edge weights are > 0
    //
    // Safety from rep exposure:
    //   - vertices and edges are private
    //   - vertices() returns a defensive copy
    //   - sources() and targets() return fresh maps
    //   - Edge is immutable, so safe to share

    public ConcreteEdgesGraph() {
        checkRep();
    }

    /**
     * Checks the representation invariant of this graph.
     *
     * <p>Ensures that:
     * - all edges reference vertices in the vertex set
     * - all edge weights are positive
     * - no duplicate edges with the same source and target exist
     *
     * <p>This method is private and called internally after any mutation.
     * It throws an AssertionError if the invariant is violated. Assertions
     * must be enabled (-ea) for this check to be active.
     */
    private void checkRep() {
        for (Edge<L> e : edges) {
            assert vertices.contains(e.getSource());
            assert vertices.contains(e.getTarget());
            assert e.getWeight() > 0;
        }
        Set<Edge<L>> seen = new HashSet<>();
        for (Edge<L> e : edges) {
            assert !seen.contains(e);
            seen.add(e);
        }
    }

    @Override
    public boolean add(L vertex) {
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(L source, L target, int weight) {
        int index = findEdgeIndex(source, target);
        if (weight == 0) {
            if (index == -1) {
                return 0; // nothing to remove
            } else {
                int prev = edges.get(index).getWeight();
                edges.remove(index);
                checkRep();
                return prev;
            }
        }
        if (index != -1) {
            int prev = edges.get(index).getWeight();
            edges.set(index, new Edge<L>(source, target, weight));
            checkRep();
            return prev;
        } else {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge<L>(source, target, weight));
            checkRep();
            return 0;
        }
    }

    @Override
    public boolean remove(L vertex) {
        if (!vertices.contains(vertex)) {
            return false;
        }
        vertices.remove(vertex);
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }

    @Override
    public Set<L> vertices() {
        return new HashSet<>(vertices); // defensive copy
    }

    @Override
    public Map<L, Integer> sources(L target) {
        Map<L, Integer> map = new HashMap<>();
        for (Edge<L> e : edges) {
            if (e.getTarget().equals(target)) {
                map.put(e.getSource(), e.getWeight());
            }
        }
        return map;
    }

    @Override
    public Map<L, Integer> targets(L source) {
        Map<L, Integer> map = new HashMap<>();
        for (Edge<L> e : edges) {
            if (e.getSource().equals(source)) {
                map.put(e.getTarget(), e.getWeight());
            }
        }
        return map;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Graph:\n");
        for (Edge<L> e : edges) {
            sb.append("  ").append(e.toString()).append("\n");
        }
        return sb.toString();
    }

    /**
     * Finds the index of the edge from the given source to target in the
     * edges list.
     *
     * @param source the label of the source vertex
     * @param target the label of the target vertex
     * @return the index of the edge in the edges list if it exists, or -1 if
     *         no such edge exists
     *
     * <p>This is a private helper method used internally by set() to locate
     * edges for updates or removal.
     */
    private int findEdgeIndex(L source, L target) {
        for (int i = 0; i < edges.size(); i++) {
            if (edges.get(i).getSource().equals(source) && edges.get(i).getTarget().equals(target)) {
                return i;
            }
        }
        return -1;
    }
}

/**
 * Immutable weighted directed edge in a graph.
 * This class is internal to the rep of ConcreteEdgesGraph.
 */
class Edge<L> {

    private final L source;
    private final L target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = a directed edge from source to target
    //   with weight = weight.
    //
    // Representation invariant:
    //   - source != null
    //   - target != null
    //   - weight > 0
    //
    // Safety from rep exposure:
    //   - all fields are private and final
    //   - no mutators, only accessors
    //   - Strings are immutable, so no rep exposure

    /**
     * Constructs an edge from source to target with the given weight.
     *
     * @param source the source vertex, must not be null
     * @param target the target vertex, must not be null
     * @param weight the positive weight of the edge (> 0)
     * @throws NullPointerException if source or target is null
     */
    public Edge(L source, L target, int weight) {
        this.source = Objects.requireNonNull(source);
        this.target = Objects.requireNonNull(target);
        this.weight = weight;
        checkRep();
    }

    /**
     * Checks the representation invariant of this edge.
     *
     * <p>Ensures that weight > 0.
     * Throws AssertionError if violated.
     */
    private void checkRep() {
        assert weight > 0;
    }

    public L getSource() {
        return source;
    }

    public L getTarget() {
        return target;
    }

    public int getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return source.toString() + " -> " + target.toString() + " : " + weight;
    }
}

