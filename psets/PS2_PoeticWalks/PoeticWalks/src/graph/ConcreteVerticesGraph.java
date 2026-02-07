/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.*;

/**
 * An implementation of Graph using a list of Vertex objects.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph<L> implements Graph<L> {

    private final List<Vertex<L>> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = a weighted directed graph where
    //   vertex set = {v.getLabel() | v in vertices}
    //   and edges are all edges in each Vertex's edge map
    //
    // Representation invariant:
    //   - each Vertex label is unique
    //   - all edge weights > 0
    //   - all edges point to existing vertices
    //
    // Safety from rep exposure:
    //   - vertices list is private and never exposed directly
    //   - vertices() returns a defensive copy
    //   - targets() and sources() return fresh maps

    public ConcreteVerticesGraph() {
        checkRep();
    }

    /**
     * Checks the representation invariant of this graph.
     * Throws AssertionError if violated.
     */
    private void checkRep() {
        Set<L> seenLabels = new HashSet<>();
        for (Vertex<L> v : vertices) {
            assert v != null;
            assert !seenLabels.contains(v.getLabel());
            seenLabels.add(v.getLabel());
            v.checkRep();
            for (L target : v.getEdges().keySet()) {
                assert vertices().contains(target); // edge points to existing vertex
                assert v.getEdges().get(target) > 0;
            }
        }
    }

    @Override
    public boolean add(L vertex) {
        if (findVertexIndex(vertex) != -1) return false;
        vertices.add(new Vertex<L>(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(L source, L target, int weight) {
        add(source);
        add(target);
        int sourceIndex = findVertexIndex(source);
        Vertex<L> srcVertex = vertices.get(sourceIndex);

        Integer prevWeight = srcVertex.getEdges().get(target);
        if (weight == 0) {
            if (prevWeight != null) {
                srcVertex.removeEdge(target);
                checkRep();
                return prevWeight;
            }
            return 0;
        } else {
            srcVertex.addEdge(target, weight);
            checkRep();
            return prevWeight != null ? prevWeight : 0;
        }
    }

    @Override
    public boolean remove(L vertex) {
        int index = findVertexIndex(vertex);
        if (index == -1) return false;

        // remove all edges pointing to this vertex
        for (Vertex<L> v : vertices) {
            v.removeEdge(vertex);
        }
        vertices.remove(index);
        checkRep();
        return true;
    }

    @Override
    public Set<L> vertices() {
        Set<L> set = new HashSet<>();
        for (Vertex<L> v : vertices) {
            set.add(v.getLabel());
        }
        return set;
    }

    @Override
    public Map<L, Integer> sources(L target) {
        Map<L, Integer> map = new HashMap<>();
        for (Vertex<L> v : vertices) {
            Integer w = v.getEdges().get(target);
            if (w != null) map.put(v.getLabel(), w);
        }
        return map;
    }

    @Override
    public Map<L, Integer> targets(L source) {
        int index = findVertexIndex(source);
        if (index == -1) return Collections.emptyMap();
        return new HashMap<>(vertices.get(index).getEdges());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Graph:\n");
        for (Vertex<L> v : vertices) {
            for (Map.Entry<L, Integer> entry : v.getEdges().entrySet()) {
                sb.append("  ").append(v.getLabel())
                        .append(" -> ").append(entry.getKey())
                        .append(" : ").append(entry.getValue())
                        .append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * Finds the index of a vertex with the given label in the list.
     *
     * @param vertex the label to search for
     * @return index if found, -1 if not found
     */
    private int findVertexIndex(L vertex) {
        for (int i = 0; i < vertices.size(); i++) {
            if (vertices.get(i).getLabel().equals(vertex)) return i;
        }
        return -1;
    }
}

/**
 * Represents a vertex in a graph with a label and outgoing edges.
 * Mutable.
 */
class Vertex<L> {

    private L label;
    private Map<L, Integer> edges;

    // Abstraction function:
    //   AF(label, edges) = vertex with label and outgoing edges map
    //
    // Representation invariant:
    //   - label != null
    //   - edges != null
    //   - all weights > 0
    //
    // Safety from rep exposure:
    //   - getEdges() returns a defensive copy for external use
    //   - addEdge and removeEdge modify the internal map

    public Vertex(L label) {
        this.label = Objects.requireNonNull(label);
        this.edges = new HashMap<>();
        checkRep();
    }

    /** Checks the representation invariant of this vertex. */
    public void checkRep() {
        assert label != null;
        assert edges != null;
        for (Integer w : edges.values()) {
            assert w > 0;
        }
    }

    /** Adds or updates an outgoing edge. */
    public void addEdge(L vertex, int weight) {
        edges.put(vertex, weight);
        checkRep();
    }

    /** Removes an outgoing edge. */
    public void removeEdge(L vertex) {
        edges.remove(vertex);
        checkRep();
    }

    public L getLabel() {
        return label;
    }

    /** Returns a copy of the edges map to prevent rep exposure. */
    public Map<L, Integer> getEdges() {
        return new HashMap<>(edges);
    }

    public void setLabel(L label) {
        this.label = label;
        checkRep();
    }

    public void setEdges(Map<L, Integer> edges) {
        this.edges = new HashMap<>(edges);
        checkRep();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Label: ").append(label).append(", {");
        for (Map.Entry<L, Integer> entry : edges.entrySet()) {
            sb.append(entry.getKey()).append(':').append(entry.getValue()).append(", ");
        }
        sb.append("}");
        return sb.toString();
    }
}

