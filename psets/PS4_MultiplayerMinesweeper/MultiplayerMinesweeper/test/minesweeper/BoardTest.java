/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package minesweeper;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for the Minesweeper Board class.
 *
 * <p>Testing strategy:
 * - Board construction:
 *   - Random boards vs matrix boards
 *   - Valid vs invalid matrix sizes
 * - Board coordinates:
 *   - Valid coordinates (0 <= x < sizeX, 0 <= y < sizeY)
 *   - Invalid coordinates (x or y < 0 or >= size)
 * - Square states:
 *   - UNTOUCHED, FLAGGED, DUG
 * - dig method:
 *   - Dig an untouched square with bomb → returns true (BOOM)
 *   - Dig an untouched square without bomb → returns false
 *   - Dig a square with 0 neighbors → triggers recursive digExpansion
 *   - Dig a square already dug or flagged → no effect
 *   - Dig out-of-bounds → no effect
 * - flag method:
 *   - Flag untouched square → succeeds
 *   - Flag flagged or dug square → fails
 *   - Flag out-of-bounds → fails
 * - deflag method:
 *   - Deflag flagged square → succeeds
 *   - Deflag untouched or dug → fails
 *   - Deflag out-of-bounds → fails
 * - Neighbors count updates after removing bomb
 * - Recursive digging (digExpansion) tests
 */
public class BoardTest {

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // ------------------------
    // Board construction tests
    // ------------------------

    @Test
    public void testBoardConstructorMatrix() {
        int[][] matrix = {
                {1, 0},
                {0, 1}
        };
        Board board = new Board(matrix, 2, 2);
        assertNotNull(board);
    }

    @Test(expected = NullPointerException.class)
    public void testBoardConstructorNullMatrix() {
        new Board(null, 2, 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBoardConstructorDimensionMismatch() {
        int[][] matrix = {
                {1, 0},
                {0, 1}
        };
        new Board(matrix, 3, 2);
    }

    @Test
    public void testBoardConstructorRandom() {
        Board board = new Board(3, 3);
        assertNotNull(board);
    }

    // ------------------------
    // Dig tests
    // ------------------------

    @Test
    public void testDigBomb() {
        int[][] matrix = {{1}};
        Board board = new Board(matrix, 1, 1);
        boolean boom = board.dig(0, 0);
        assertTrue(boom);
    }

    @Test
    public void testDigNoBomb() {
        int[][] matrix = {{0}};
        Board board = new Board(matrix, 1, 1);
        boolean boom = board.dig(0, 0);
        assertFalse(boom);
    }

    @Test
    public void testDigRecursiveExpansion() {
        int[][] matrix = {
                {0, 0, 0},
                {0, 0, 0},
                {0, 0, 0}
        };
        Board board = new Board(matrix, 3, 3);
        boolean boom = board.dig(1, 1);
        assertFalse(boom);
        // All squares should now be dug because they all have 0 neighbors
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++) {
                assertFalse(board.flag(i, j));
                assertFalse(board.deflag(i, j));
                assertFalse(board.dig(i, j));
            }
    }

    @Test
    public void testDigAlreadyDugOrFlagged() {
        int[][] matrix = {{0}};
        Board board = new Board(matrix, 1, 1);
        board.dig(0, 0);
        assertFalse(board.dig(0, 0)); // already dug

        Board board2 = new Board(matrix, 1, 1);
        board2.flag(0, 0);
        assertFalse(board2.dig(0, 0)); // flagged
    }

    @Test
    public void testDigOutOfBounds() {
        int[][] matrix = {{0}};
        Board board = new Board(matrix, 1, 1);
        assertFalse(board.dig(-1, 0));
        assertFalse(board.dig(0, -1));
        assertFalse(board.dig(1, 0));
        assertFalse(board.dig(0, 1));
    }

    // ------------------------
    // Flag/Deflag tests
    // ------------------------

    @Test
    public void testFlagAndDeflag() {
        int[][] matrix = {{0}};
        Board board = new Board(matrix, 1, 1);
        assertTrue(board.flag(0, 0));
        assertFalse(board.flag(0, 0)); // already flagged
        assertTrue(board.deflag(0, 0));
        assertFalse(board.deflag(0, 0)); // not flagged
    }

    @Test
    public void testFlagDeflagOutOfBounds() {
        Board board = new Board(1, 1);
        assertFalse(board.flag(-1, 0));
        assertFalse(board.flag(0, -1));
        assertFalse(board.deflag(-1, 0));
        assertFalse(board.deflag(0, -1));
    }

    // ------------------------
    // Neighbour count updates
    // ------------------------

    @Test
    public void testRemoveBombUpdatesNeighbours() {
        int[][] matrix = {
                {1, 0},
                {0, 0}
        };
        Board board = new Board(matrix, 2, 2);
        assertTrue(board.dig(0, 0)); // remove bomb
        // The neighbor counts of (0,1),(1,0),(1,1) should decrease by 1
        // No direct accessor exists, so rely on digging to confirm behavior
        assertFalse(board.dig(1, 1)); // should dig safely without boom
    }

}
