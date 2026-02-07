/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package poet;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import graph.Graph;

/**
 * A graph-based poetry generator.
 *
 * <p>GraphPoet is initialized with a corpus of text, which it uses to derive a
 * word affinity graph.
 * Vertices in the graph are words (stored in lowercase).
 * Edges in the graph count adjacencies: the number of times "w1" is followed by
 * "w2" in the corpus is the weight of the edge from w1 to w2.
 */
public class GraphPoet {

    private final Graph<String> graph = Graph.empty();

    // Abstraction function:
    //   Represents an affinity graph of words built from the corpus,
    //   where each vertex is a distinct lowercase word, and edge
    //   weights represent how often one word follows another.
    //
    // Representation invariant:
    //   - All vertices are lowercase, non-empty strings with no whitespace
    //   - All edge weights > 0
    //
    // Safety from rep exposure:
    //   - graph is private and final
    //   - no methods return the internal graph directly
    //   - mutable data from graph is only used locally

    /**
     * Create a new poet with the graph from corpus (as described above).
     *
     * @param corpus text file from which to derive the poet's affinity graph
     * @throws IOException if the corpus file cannot be found or read
     */
    public GraphPoet(File corpus) throws IOException {
        try (Scanner scanner = new Scanner(corpus)) {
            String prev = null;
            while (scanner.hasNext()) {
                String word = scanner.next().toLowerCase();
                if (prev != null) {
                    int prevWeight = graph.targets(prev).getOrDefault(word, 0);
                    graph.set(prev, word, prevWeight + 1);
                }
                prev = word;
            }
        }
        checkRep();
    }

    // checkRep: verify rep invariant
    private void checkRep() {
        for (String v : graph.vertices()) {
            assert v.equals(v.toLowerCase()) : "vertex not lowercase";
            assert !v.isEmpty() : "vertex empty string";
            assert !v.matches(".*\\s.*") : "vertex contains whitespace";
            for (int w : graph.targets(v).values()) {
                assert w > 0 : "edge weight must be positive";
            }
        }
    }

    /**
     * Generate a poem.
     *
     * @param input string from which to create the poem
     * @return poem, with bridge words inserted when possible.
     *         Input words retain their original case; bridge words are lowercase.
     */
    public String poem(String input) {
        String[] words = input.trim().split("\\s+");
        if (words.length == 0) return "";

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < words.length - 1; i++) {
            String source = words[i];
            String target = words[i + 1];
            String bridge = findBridgeWord(source, target);

            sb.append(source).append(" ");
            if (!bridge.isEmpty()) {
                sb.append(bridge.toLowerCase()).append(" ");
            }
        }
        sb.append(words[words.length - 1]);

        return sb.toString();
    }

    /**
     * Find the best bridge word between two input words, if any.
     *
     * @param source first word (case preserved from input)
     * @param target second word (case preserved from input)
     * @return bridge word in lowercase if found, otherwise empty string
     */
    private String findBridgeWord(String source, String target) {
        String sourceLc = source.toLowerCase();
        String targetLc = target.toLowerCase();

        String best = "";
        int maxWeight = Integer.MIN_VALUE;

        for (Map.Entry<String, Integer> e : graph.targets(sourceLc).entrySet()) {
            String candidate = e.getKey();
            int firstWeight = e.getValue();
            int secondWeight = graph.targets(candidate).getOrDefault(targetLc, 0);

            if (secondWeight > 0 && firstWeight + secondWeight > maxWeight) {
                best = candidate;
                maxWeight = firstWeight + secondWeight;
            }
        }
        return best;
    }

    /**
     * @return a string representation of the internal affinity graph
     */
    @Override
    public String toString() {
        return "GraphPoet with graph: " + graph.toString();
    }
}

