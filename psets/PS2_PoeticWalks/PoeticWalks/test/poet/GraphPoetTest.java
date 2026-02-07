/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package poet;

import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import org.junit.Test;

/**
 * Tests for GraphPoet.
 */
public class GraphPoetTest {

    // Testing strategy:
    //  GraphPoet constructor:
    //    - single word corpus (no edges)
    //    - repeated adjacent words (self-loop edge)
    //    - multiple words with punctuation
    //
    //  poem(input):
    //    - no possible bridges → input unchanged
    //    - one possible bridge → insert correctly
    //    - multiple candidate bridges → pick max weight
    //    - preserves input case, bridge is lowercase
    //    - empty input
    //
    //  toString():
    //    - includes vertices/edges of the graph

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    /** Helper: write a temporary corpus file with given text. */
    private File makeCorpus(String text) throws IOException {
        File tmp = File.createTempFile("corpus", ".txt");
        tmp.deleteOnExit();
        try (FileWriter writer = new FileWriter(tmp)) {
            writer.write(text);
        }
        return tmp;
    }

    @Test
    public void testCorpusSingleWord() throws IOException {
        File corpus = makeCorpus("Hello");
        GraphPoet poet = new GraphPoet(corpus);
        String poem = poet.poem("Hello world");
        // no edges → no bridges
        assertEquals("Hello world", poem);
    }

    @Test
    public void testCorpusRepeatedWordSelfLoop() throws IOException {
        File corpus = makeCorpus("Hello hello hello");
        GraphPoet poet = new GraphPoet(corpus);
        String poem = poet.poem("Hello hello");
        // should insert "hello" once as bridge
        assertEquals("Hello hello hello", poem);
    }

    @Test
    public void testCorpusWithPunctuation() throws IOException {
        File corpus = makeCorpus("This is a test of the system.");
        GraphPoet poet = new GraphPoet(corpus);
        String poem = poet.poem("Test the system.");
        assertEquals("Test of the system.", poem);
    }

    @Test
    public void testNoBridgePossible() throws IOException {
        File corpus = makeCorpus("alpha beta gamma");
        GraphPoet poet = new GraphPoet(corpus);
        String poem = poet.poem("delta epsilon");
        // no connection from delta->epsilon in corpus
        assertEquals("delta epsilon", poem);
    }

    @Test
    public void testMultipleBridgeCandidatesChooseMaxWeight() throws IOException {
        File corpus = makeCorpus("a b c a d c a b c");
        GraphPoet poet = new GraphPoet(corpus);
        // input "a c" → possible bridges: b and d
        // a->b->c appears 2 times, a->d->c appears 1 time
        String poem = poet.poem("a c");
        assertEquals("a b c", poem);
    }

    @Test
    public void testCaseSensitivityPreserved() throws IOException {
        File corpus = makeCorpus("Hello world");
        GraphPoet poet = new GraphPoet(corpus);
        String poem = poet.poem("HELLO WORLD");
        // bridge insertion irrelevant, but input case must be preserved
        assertEquals("HELLO WORLD", poem);
    }

    @Test
    public void testEmptyInput() throws IOException {
        File corpus = makeCorpus("This is irrelevant");
        GraphPoet poet = new GraphPoet(corpus);
        String poem = poet.poem("");
        assertEquals("", poem);
    }

    @Test
    public void testToStringIncludesEdges() throws IOException {
        File corpus = makeCorpus("x y z");
        GraphPoet poet = new GraphPoet(corpus);
        String rep = poet.toString();
        assertTrue("string should mention x", rep.contains("x"));
        assertTrue("string should mention y", rep.contains("y"));
        assertTrue("string should mention z", rep.contains("z"));
    }

    @Test
    public void testCorpusWithMultipleLines() throws IOException {
        File corpus = makeCorpus("red green\nblue yellow");
        GraphPoet poet = new GraphPoet(corpus);

        // input with bridge: "red blue"
        // red -> green, but no red -> blue directly
        // green -> blue is in corpus (crossing lines),
        // so best bridge between red and blue should be green.
        String poem = poet.poem("red blue");
        assertEquals("red green blue", poem);
    }

    @Test
    public void testCorpusMultiLineWithPunctuation() throws IOException {
        File corpus = makeCorpus("one fish,\ntwo fish.");
        GraphPoet poet = new GraphPoet(corpus);

        // "one two" should bridge through "fish,"
        String poem = poet.poem("one two");
        assertEquals("one fish, two", poem);
    }

    @Test
    public void testCorpusMultipleLinesSelfLoop() throws IOException {
        File corpus = makeCorpus("jump jump\njump run");
        GraphPoet poet = new GraphPoet(corpus);

        // input: "jump run"
        // possible bridge "jump" because jump->jump and jump->run both exist
        String poem = poet.poem("jump run");
        assertEquals("jump jump run", poem);
    }

    @Test
    public void testCorpusMultiLineNoBridge() throws IOException {
        File corpus = makeCorpus("alpha beta\ngamma delta");
        GraphPoet poet = new GraphPoet(corpus);

        // input "beta gamma" has no bridge, since beta->gamma not present
        String poem = poet.poem("beta gamma");
        assertEquals("beta gamma", poem);
    }

}

