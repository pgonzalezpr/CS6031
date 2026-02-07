/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class FilterTest {

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alice", "Hello world", d1);
    private static final Tweet tweet2 = new Tweet(2, "bob", "I like Java and Python", d2);
    private static final Tweet tweet3 = new Tweet(3, "alice", "Testing is fun", d3);
    private static final Tweet tweet4 = new Tweet(4, "charlie", "hellohello repeated hello", d2);
    private static final Tweet tweet5 = new Tweet(5, "dave", "Partlymatchword", d2);

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // check -ea
    }

    // ------------------------------------------------------------
    // writtenBy
    // ------------------------------------------------------------

    /*
     * Partitions for writtenBy(tweets, username):
     * - number of tweets: 0, 1, >1
     * - username matches: 0, 1, multiple
     * - case sensitivity
     * - order preserved
     */

    @Test
    public void testWrittenByNoTweets() {
        List<Tweet> result = Filter.writtenBy(Collections.emptyList(), "alice");
        assertTrue(result.isEmpty());
    }

    @Test
    public void testWrittenBySingleMatch() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1), "alice");
        assertEquals(1, result.size());
        assertEquals(tweet1, result.get(0));
    }

    @Test
    public void testWrittenByMultipleTweetsSomeMatch() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "alice");
        assertEquals(2, result.size());
        assertEquals(tweet1, result.get(0));
        assertEquals(tweet3, result.get(1));
    }

    @Test
    public void testWrittenByCaseInsensitive() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1), "ALICE");
        assertEquals(1, result.size());
        assertEquals(tweet1, result.get(0));
    }

    @Test
    public void testWrittenByNoMatch() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "eve");
        assertTrue(result.isEmpty());
    }

    // ------------------------------------------------------------
    // inTimespan
    // ------------------------------------------------------------

    /*
     * Partitions for inTimespan(tweets, timespan):
     * - number of tweets: 0, 1, >1
     * - relation to timespan: all before, all after, all inside, some inside/some outside
     * - timestamp edges: exactly at start, exactly at end, strictly inside
     * - order preserved
     */

    @Test
    public void testInTimespanNoTweets() {
        Timespan span = new Timespan(d1, d3);
        List<Tweet> result = Filter.inTimespan(Collections.emptyList(), span);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testInTimespanSingleTweetInside() {
        Timespan span = new Timespan(d1, d2);
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1), span);
        assertEquals(1, result.size());
        assertEquals(tweet1, result.get(0));
    }

    @Test
    public void testInTimespanMultipleTweetsMixed() {
        Timespan span = new Timespan(d1, d2);
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), span);
        assertEquals(2, result.size());
        assertEquals(tweet1, result.get(0));
        assertEquals(tweet2, result.get(1));
    }

    @Test
    public void testInTimespanAllBefore() {
        Timespan span = new Timespan(d3.plusSeconds(1), d3.plusSeconds(10));
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), span);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testInTimespanAllAfter() {
        Timespan span = new Timespan(d1.minusSeconds(10), d1.minusSeconds(1));
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), span);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testInTimespanAllInside() {
        Timespan span = new Timespan(d1, d3);
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), span);
        assertEquals(3, result.size());
        assertEquals(tweet1, result.get(0));
        assertEquals(tweet2, result.get(1));
        assertEquals(tweet3, result.get(2));
    }

    @Test
    public void testInTimespanTweetStrictlyInside() {
        Timespan span = new Timespan(d1, d3);
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet2), span);
        assertEquals(1, result.size());
        assertEquals(tweet2, result.get(0));
    }

    // ------------------------------------------------------------
    // containing
    // ------------------------------------------------------------

    /*
     * Partitions for containing(tweets, words):
     * - number of tweets: 0, 1, >1
     * - number of words: 0, 1, >1
     * - matches: no match, one word, multiple words, multiple occurrences
     * - case-insensitive
     * - word boundaries: whole word, substring (no match)
     * - order preserved
     */

    @Test
    public void testContainingNoTweets() {
        List<Tweet> result = Filter.containing(Collections.emptyList(), Arrays.asList("hello"));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testContainingNoWords() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Collections.emptyList());
        assertTrue(result.isEmpty());
    }

    @Test
    public void testContainingSingleWordMatch() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1), Arrays.asList("hello"));
        assertEquals(1, result.size());
        assertEquals(tweet1, result.get(0));
    }

    @Test
    public void testContainingMultipleTweetsSomeMatch() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2, tweet3),
                Arrays.asList("hello", "java"));
        assertEquals(2, result.size());
        assertEquals(tweet1, result.get(0));
        assertEquals(tweet2, result.get(1));
    }

    @Test
    public void testContainingCaseInsensitive() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1), Arrays.asList("HELLO"));
        assertEquals(1, result.size());
        assertEquals(tweet1, result.get(0));
    }

    @Test
    public void testContainingNoMatch() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("PythonX"));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testContainingMultipleWordsInTweet() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet2), Arrays.asList("Java", "Python"));
        assertEquals(1, result.size());
        assertEquals(tweet2, result.get(0));
    }

    @Test
    public void testContainingMultipleOccurrencesSameWord() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet4), Arrays.asList("hello"));
        assertEquals(1, result.size());
        assertEquals(tweet4, result.get(0));
    }

    @Test
    public void testContainingWordAsSubstringDoesNotMatch() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet5), Arrays.asList("match"));
        assertTrue(result.isEmpty());
    }
}


