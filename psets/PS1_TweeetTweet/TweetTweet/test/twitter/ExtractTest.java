/* Copyright (c) 2007-2016 MIT 6.005 course staff */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import org.junit.Test;

public class ExtractTest {

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alyssa",
            "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle",
            "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "charlie",
            "hey @Alice, let's meet after class", d3);
    private static final Tweet tweet4 = new Tweet(4, "dave",
            "contact me at dave@example.com", d2);
    private static final Tweet tweet5 = new Tweet(5, "eve",
            "shoutout to @Bob and also @alice!", d1);

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    /*
     * Testing strategy for getTimespan(tweets):
     *
     * Partition on number of tweets:
     *  - 1 tweet
     *  - >1 tweets
     *
     * For >1 tweets, partition on relative timestamps:
     *  - chronological order (earlier → later, fully sorted)
     *  - reverse order (later → earlier, fully sorted)
     *  - unordered (mixed order, e.g. [t2, t1, t3])
     *  - all same timestamp
     *
     * Expected result:
     *  - start == end (single tweet or identical times)
     *  - start < end (span of time)
     */

    @Test
    public void testGetTimespanSingleTweet() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1));
        assertEquals("expected start = end", d1, timespan.getStart());
        assertEquals("expected start = end", d1, timespan.getEnd());
    }

    @Test
    public void testGetTimespanTwoTweetsChronological() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1, tweet2));
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }

    @Test
    public void testGetTimespanTwoTweetsReverseOrder() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet2, tweet1));
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }

    @Test
    public void testGetTimespanUnorderedTweets() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet2, tweet1, tweet3));
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d3, timespan.getEnd());
    }


    @Test
    public void testGetTimespanAllSameTimestamp() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet2, tweet4));
        assertEquals("expected same start and end", d2, timespan.getStart());
        assertEquals("expected same start and end", d2, timespan.getEnd());
    }

    /*
     * Testing strategy for getMentionedUsers(tweets):
     *
     * Partition on number of tweets:
     *  - 0 tweets
     *  - 1 tweet
     *  - multiple tweets
     *
     * Partition on mentions present:
     *  - no mentions
     *  - exactly 1 mention
     *  - multiple distinct mentions
     *  - repeated mentions of the same user
     *
     * Partition on case sensitivity:
     *  - mentions with different capitalizations (e.g. @Alice vs. @alice)
     *
     * Partition on false positives:
     *  - mention inside email address (e.g. bob@mit.edu) → not a mention
     *  - mention-like text with invalid surrounding chars (e.g. abc@alice!) → not a mention
     *
     * Expected result:
     *  - each username appears at most once
     *  - usernames normalized to lowercase
     */

    @Test
    public void testGetMentionedUsersNoTweets() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Collections.emptyList());
        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }

    @Test
    public void testGetMentionedUsersNoMention() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet1));
        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }

    @Test
    public void testGetMentionedUsersSingleMention() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet3));
        assertTrue("expected to contain alice", mentionedUsers.contains("alice"));
    }

    @Test
    public void testGetMentionedUsersMultipleMentions() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet3, tweet5));
        assertTrue("expected to contain alice", mentionedUsers.contains("alice"));
        assertTrue("expected to contain bob", mentionedUsers.contains("bob"));
    }

    @Test
    public void testGetMentionedUsersDuplicateMentionsCaseInsensitive() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet3, tweet5));
        assertEquals("expected only two unique users", 2, mentionedUsers.size());
    }

    @Test
    public void testGetMentionedUsersIgnoresEmailAddress() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet4));
        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }
}

