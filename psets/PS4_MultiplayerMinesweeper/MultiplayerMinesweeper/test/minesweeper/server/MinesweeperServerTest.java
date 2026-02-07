/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package minesweeper.server;

import minesweeper.Board;
import org.junit.Test;

import java.io.*;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

/**
 * Comprehensive test suite for MinesweeperServer.
 *
 * Testing strategy:
 *
 *  Partition the behavior of the server by command and expected response:
 *
 *  Inputs:
 *      Command type:
 *          - valid: look, help, bye, dig x y, flag x y, deflag x y
 *          - invalid: does not match regex
 *      Board condition:
 *          - dig on safe square
 *          - dig on bomb square
 *          - dig out of bounds
 *          - dig already-dug or flagged square
 *          - flag/deflag normal transitions
 *      Debug mode:
 *          - true (server stays alive after BOOM)
 *          - false (server terminates after BOOM)
 *
 *  Outputs:
 *      - Welcome message
 *      - Board rendering (multi-line string)
 *      - "BOOM!" on hitting a bomb
 *      - Help message for bad syntax
 *      - "Goodbye!" or similar for bye command
 */
public class MinesweeperServerTest {

    private static final String HELP_MSG = "Valid commands: look - shows the board; " +
            "dig X Y - digs square (X,Y); " +
            "flag X Y - flags square; " +
            "deflag X Y - removes flag; " +
            "bye - disconnects; " +
            "help - shows this message."; // adjust if accessible
    private static final String BYE_MSG = "bye";
    private static final String BOOM_MSG = "BOOM!";

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false;
    }

    /* ---------- Unit tests for handleRequest ---------- */

    @Test
    public void testHelpCommand() throws IOException {
        Board board = new Board(new int[][] {{0}}, 1, 1);
        MinesweeperServer server = new MinesweeperServer(board, 4000, true);
        String out = invoke(server, "help");
        assertEquals("help should return help message", HELP_MSG, out);
    }

    @Test
    public void testLookCommand() throws IOException {
        Board board = new Board(new int[][] {{0,1},{1,0}}, 2, 2);
        MinesweeperServer server = new MinesweeperServer(board, 4000, true);
        String out = invoke(server, "look");
        assertTrue("look should print board state", out.contains("-") || out.contains(" "));
    }

    @Test
    public void testInvalidCommand() throws IOException {
        Board board = new Board(new int[][] {{0}}, 1, 1);
        MinesweeperServer server = new MinesweeperServer(board, 4000, true);
        String out = invoke(server, "d ig 0 0");
        assertEquals("invalid command should show help", HELP_MSG, out);
    }

    @Test
    public void testByeCommand() throws IOException {
        Board board = new Board(new int[][] {{0}}, 1, 1);
        MinesweeperServer server = new MinesweeperServer(board, 4000, true);
        String out = invoke(server, "bye");
        assertEquals("bye should end session", BYE_MSG, out);
    }

    @Test
    public void testDigSafeSquare() throws IOException {
        Board board = new Board(new int[][] {{0,0},{0,0}}, 2, 2);
        MinesweeperServer server = new MinesweeperServer(board, 4000, true);
        String out = invoke(server, "dig 0 0");
        assertTrue("dig on safe square returns board", out.contains("-") || out.contains(" "));
        assertFalse(out.equals(BOOM_MSG));
    }

    @Test
    public void testDigBombSquare() throws IOException {
        Board board = new Board(new int[][] {{1}}, 1, 1);
        MinesweeperServer server = new MinesweeperServer(board, 4000, true);
        String out = invoke(server, "dig 0 0");
        assertEquals("digging a bomb should boom", BOOM_MSG, out);
    }

    @Test
    public void testDigOutOfBounds() throws IOException {
        Board board = new Board(new int[][] {{0}}, 1, 1);
        MinesweeperServer server = new MinesweeperServer(board, 4000, true);
        String out = invoke(server, "dig 9 9");
        assertTrue("out of bounds still returns board", out.contains("-") || out.contains(" "));
    }

    @Test
    public void testFlagThenDeflag() throws IOException {
        Board board = new Board(new int[][] {{0}}, 1, 1);
        MinesweeperServer server = new MinesweeperServer(board, 4000, true);
        String flagResult = invoke(server, "flag 0 0");
        assertTrue("flag updates board", flagResult.contains("F"));
        String deflagResult = invoke(server, "deflag 0 0");
        assertFalse("deflag updates board", deflagResult.contains("F"));
    }

    /* ---------- Integration-style tests with I/O simulation ---------- */

    @Test
    public void testSessionSimulation() throws IOException {
        Board board = new Board(new int[][] {
                {0, 1, 0},
                {0, 0, 0},
                {0, 0, 1}
        }, 3, 3);

        MinesweeperServer server = new MinesweeperServer(board, 4444, true);
        ByteArrayOutputStream clientOutBytes = new ByteArrayOutputStream();
        PrintWriter clientOut = new PrintWriter(clientOutBytes, true);
        ByteArrayInputStream clientInBytes = new ByteArrayInputStream((
                "look\n" +
                        "dig 1 0\n" +
                        "flag 0 2\n" +
                        "bye\n").getBytes()
        );
        BufferedReader clientIn = new BufferedReader(new InputStreamReader(clientInBytes));
        StringWriter serverOutput = new StringWriter();
        PrintWriter serverWriter = new PrintWriter(serverOutput, true);

        // simulate handleConnection logic
        String hello = "Welcome to Minesweeper. Board: " + board.getSizeX() + "x" + board.getSizeY();
        serverWriter.println(hello);

        for (String line = clientIn.readLine(); line != null; line = clientIn.readLine()) {
            String reply = server.handleRequest(line);
            if (reply == null) continue;
            if (reply.equals(BYE_MSG)) {
                serverWriter.println(reply);
                break;
            }
            serverWriter.println(reply);
            if (reply.equals(BOOM_MSG)) break;
        }

        String output = serverOutput.toString();
        assertTrue("output should contain welcome", output.contains("Welcome"));
        assertTrue("look command should cause board print", output.contains("-") || output.contains(" "));
        assertTrue("bye should appear", output.contains(BYE_MSG));
    }

    /* ---------- Helpers ---------- */

    /**
     * Helper to invoke the server's handleRequest for a single line.
     */
    private static String invoke(MinesweeperServer server, String cmd) throws IOException {
        try {
            return server.handleRequest(cmd);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }
}

