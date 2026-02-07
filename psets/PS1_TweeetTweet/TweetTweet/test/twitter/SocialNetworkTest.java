package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.*;

import org.junit.Test;

public class SocialNetworkTest {

    // -------------------------------
    // Sample tweets
    // -------------------------------
    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alice", "Hello @bob", d1);
    private static final Tweet tweet2 = new Tweet(2, "bob", "Replying to @alice", d2);
    private static final Tweet tweet3 = new Tweet(3, "charlie", "No mentions here", d1);
    private static final Tweet tweet4 = new Tweet(4, "alice", "Another tweet mentioning @charlie and @bob", d2);

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // check -ea
    }

    // ------------------------------------------------------------
    // guessFollowsGraph
    // ------------------------------------------------------------

    /*
     * Testing strategy for guessFollowsGraph(tweets):
     *
     * Partition on number of tweets:
     * - 0 tweets
     * - 1 tweet
     * - multiple tweets
     *
     * Partition on mentions:
     * - no mentions
     * - single mention
     * - multiple mentions
     * - repeated mentions by the same author
     *
     * Partition on case sensitivity:
     * - mentions and authors with different cases
     *
     * Partition on authors not mentioning anyone
     * - should appear as key with empty set or not at all
     */

    @Test
    public void testGuessFollowsGraphEmpty() {
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(Collections.emptyList());
        assertTrue(graph.isEmpty());
    }

    @Test
    public void testGuessFollowsGraphSingleMention() {
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(Arrays.asList(tweet1));
        assertTrue(graph.containsKey("alice"));
        assertEquals(Collections.singleton("bob"), graph.get("alice"));
    }

    @Test
    public void testGuessFollowsGraphMultipleMentions() {
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(Arrays.asList(tweet1, tweet2, tweet3, tweet4));

        // alice mentions bob and charlie
        assertTrue(graph.containsKey("alice"));
        assertEquals(new HashSet<>(Arrays.asList("bob", "charlie")), graph.get("alice"));

        // bob mentions alice
        assertTrue(graph.containsKey("bob"));
        assertEquals(Collections.singleton("alice"), graph.get("bob"));

        // charlie mentions nobody → key may not exist or empty set
        assertTrue(!graph.containsKey("charlie") || graph.get("charlie").isEmpty());
    }

    @Test
    public void testGuessFollowsGraphCaseInsensitive() {
        Tweet tweetUpper = new Tweet(5, "ALICE", "Mentioning @BOB", d1);
        Tweet tweetLower = new Tweet(6, "Alice", "Hello @bob", d2);
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(Arrays.asList(tweetUpper, tweetLower));
        assertTrue(graph.containsKey("alice")); // normalized to lower case
        assertEquals(Collections.singleton("bob"), graph.get("alice"));
    }

    // ------------------------------------------------------------
    // influencers
    // ------------------------------------------------------------

    /*
     * Testing strategy for influencers(followsGraph):
     *
     * Partition on number of people:
     * - 0 people
     * - 1 person
     * - multiple people
     *
     * Partition on follower counts:
     * - all equal
     * - some have more followers
     * - tie on follower counts
     *
     * Partition on people with zero followers
     * - should appear in the list
     */

    @Test
    public void testInfluencersEmptyGraph() {
        List<String> result = SocialNetwork.influencers(Collections.emptyMap());
        assertTrue(result.isEmpty());
    }

    @Test
    public void testInfluencersSinglePerson() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", Collections.emptySet());
        List<String> result = SocialNetwork.influencers(graph);
        assertEquals(1, result.size());
        assertEquals("alice", result.get(0));
    }

    @Test
    public void testInfluencersMultiplePeople() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", new HashSet<>(Arrays.asList("bob", "charlie")));
        graph.put("bob", new HashSet<>(Collections.singletonList("charlie")));
        graph.put("charlie", Collections.emptySet());

        List<String> result = SocialNetwork.influencers(graph);

        // charlie has 2 followers, bob has 1, alice has 0
        assertEquals(Arrays.asList("charlie", "bob", "alice"), result);
    }

    @Test
    public void testInfluencersTieFollowers() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", new HashSet<>(Collections.singletonList("bob")));
        graph.put("bob", new HashSet<>(Collections.singletonList("alice")));

        List<String> result = SocialNetwork.influencers(graph);
        // both alice and bob have 1 follower; order may vary
        assertTrue(result.contains("alice"));
        assertTrue(result.contains("bob"));
        assertEquals(2, result.size());
    }

    // ------------------------------------------------------------
    // getFollowerCount
    // ------------------------------------------------------------

    /*
     * Testing strategy for getFollowerCount(followsGraph):
     *
     * Partitions to test:
     * - Number of users in the graph: 0, 1, multiple
     * - Users with zero followers
     * - Users with multiple followers
     * - Case-insensitive usernames
     * - Users who follow nobody
     * - Graph where a user appears only as a followed user, not as a key
     */

    @Test
    public void testFollowerCountEmptyGraph() {
        Map<String, Set<String>> graph = Collections.emptyMap();
        Map<String, Integer> count = SocialNetwork.getFollowerCount(graph);
        assertTrue(count.isEmpty());
    }

    @Test
    public void testFollowerCountSingleUserNoFollow() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", Collections.emptySet());
        Map<String, Integer> count = SocialNetwork.getFollowerCount(graph);

        assertEquals(1, count.size());
        assertEquals((Integer) 0, count.get("alice"));
    }

    @Test
    public void testFollowerCountSingleFollower() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", Collections.singleton("bob"));

        Map<String, Integer> count = SocialNetwork.getFollowerCount(graph);

        assertEquals(2, count.size()); // alice + bob
        assertEquals((Integer) 0, count.get("alice"));
        assertEquals((Integer) 1, count.get("bob"));
    }

    @Test
    public void testFollowerCountMultipleFollowers() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", new HashSet<>(Arrays.asList("bob", "charlie")));
        graph.put("bob", Collections.singleton("charlie"));
        graph.put("dave", Collections.singleton("charlie"));

        Map<String, Integer> count = SocialNetwork.getFollowerCount(graph);

        assertEquals((Integer) 0, count.get("alice"));
        assertEquals((Integer) 1, count.get("bob"));
        assertEquals((Integer) 3, count.get("charlie"));
        assertEquals((Integer) 0, count.get("dave"));
    }

    @Test
    public void testFollowerCountCaseInsensitive() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("Alice", new HashSet<>(Arrays.asList("Bob", "CHARLIE")));
        graph.put("BOB", Collections.singleton("charlie"));

        Map<String, Integer> count = SocialNetwork.getFollowerCount(graph);

        assertEquals((Integer) 0, count.get("alice"));
        assertEquals((Integer) 1, count.get("bob"));
        assertEquals((Integer) 2, count.get("charlie"));
    }

    @Test
    public void testFollowerCountUserOnlyFollowed() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", Collections.singleton("bob"));
        // bob does not follow anyone; appears only as followed
        Map<String, Integer> count = SocialNetwork.getFollowerCount(graph);

        assertTrue(count.containsKey("bob"));
        assertEquals((Integer) 1, count.get("bob"));
    }
}

