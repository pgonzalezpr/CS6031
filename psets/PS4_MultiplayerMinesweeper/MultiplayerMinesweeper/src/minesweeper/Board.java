/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package minesweeper;

import java.util.Objects;
import java.util.Random;

/**
 * Represents a Minesweeper board of size sizeX x sizeY.
 *
 * <p>Abstraction function (AF):
 *   AF(board) = a Minesweeper board where each Square at (i,j) has:
 *     - state = board[i][j].state
 *     - hasBomb = board[i][j].hasBomb
 *     - neighboursCount = board[i][j].neighboursCount
 *
 * <p>Representation invariant (RI):
 *   RI(board):
 *     - board != null
 *     - board.length == sizeX
 *     - board[i] != null && board[i].length == sizeY for all 0 <= i < sizeX
 *     - Each Square satisfies its own RI:
 *         - neighboursCount >= 0 && neighboursCount <= 8
 *         - state ∈ {UNTOUCHED, FLAGGED, DUG}
 *
 * <p>Rep exposure:
 *   - The internal board array and Square objects are never exposed outside the class.
 *   - All access to squares is done via synchronized methods or controlled internally.
 *
 * <p>Thread safety:
 *   - All public methods that mutate state are synchronized.
 *   - Board can be safely used by multiple threads for reading and mutating.
 */
public class Board {

    private final Square[][] board;
    private final int sizeX;
    private final int sizeY;

    // ------------------------
    // Constructors
    // ------------------------

    /**
     * Creates a board with the given binary matrix representation.
     *
     * @param matrixRep a non-empty matrix of size sizeX x sizeY containing only 0 or 1
     *                  (1 indicates a bomb, 0 indicates empty)
     * @param sizeX width of the board, must match matrixRep.length
     * @param sizeY height of the board, must match matrixRep[0].length
     * @throws NullPointerException if matrixRep is null
     * @throws IllegalArgumentException if dimensions mismatch
     */
    public Board(int[][] matrixRep, int sizeX, int sizeY) {
        Objects.requireNonNull(matrixRep, "matrixRep cannot be null");
        if (matrixRep.length != sizeX || matrixRep[0].length != sizeY) {
            throw new IllegalArgumentException("Matrix dimensions mismatch");
        }
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.board = new Square[sizeX][sizeY];
        fillBoard(matrixRep);
        checkRep();
    }

    /**
     * Creates a board of the given size and fills it randomly with bombs.
     * Each cell has a 50% chance of having a bomb.
     *
     * @param sizeX width of the board (>=1)
     * @param sizeY height of the board (>=1)
     */
    public Board(int sizeX, int sizeY) {
        this(buildRandomMatrix(sizeX, sizeY), sizeX, sizeY);
    }

    // ------------------------
    // Private helpers
    // ------------------------

    /**
     * Builds a random matrix of 0s and 1s representing bombs for the board.
     *
     * @param sizeX number of rows
     * @param sizeY number of columns
     * @return a matrix of 0s and 1s
     */
    private static int[][] buildRandomMatrix(int sizeX, int sizeY) {
        Random random = new Random();
        int[][] matrix = new int[sizeX][sizeY];
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                matrix[i][j] = random.nextInt(2);
            }
        }
        return matrix;
    }

    /**
     * Fills the board array with Square objects based on a 0/1 matrix.
     *
     * @param matrix matrix of 0 (empty) and 1 (bomb)
     */
    private void fillBoard(int[][] matrix) {
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                boolean hasBomb = matrix[i][j] == 1;
                int neighbourCount = countNeighbours(matrix, i, j);
                board[i][j] = new Square(hasBomb, neighbourCount);
            }
        }
    }

    /**
     * Counts the number of bombs adjacent to a given square.
     *
     * @param matrix the matrix representing bombs
     * @param row the row index of the square
     * @param col the column index of the square
     * @return number of neighboring bombs
     */
    private int countNeighbours(int[][] matrix, int row, int col) {
        int count = 0;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int r = row + dr, c = col + dc;
                if (r >= 0 && r < sizeX && c >= 0 && c < sizeY && matrix[r][c] == 1) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Checks whether the given coordinates are within the board.
     *
     * @param x row index
     * @param y column index
     * @return true if coordinates are valid, false otherwise
     */
    private boolean validateCoordinates(int x, int y) {
        return x >= 0 && x < sizeX && y >= 0 && y < sizeY;
    }

    // ------------------------
    // Public methods
    // ------------------------

    /**
     * Digs at square (x, y).
     * <ul>
     *   <li>If the square is untouched and contains a bomb, removes the bomb and returns true (BOOM).</li>
     *   <li>If the square is safe, recursively digs neighbors with zero adjacent bombs (flood fill) and returns false.</li>
     *   <li>If the square is invalid or already dug/flagged, does nothing and returns false.</li>
     * </ul>
     *
     * @param x row index
     * @param y column index
     * @return true if a bomb was dug (BOOM), false otherwise
     */
    public synchronized boolean dig(int x, int y) {
        if (!validateCoordinates(x, y)) return false;
        Square square = board[x][y];
        if (square.getState() != SquareState.UNTOUCHED) return false;

        square.setState(SquareState.DUG);
        boolean hasBomb = square.getHasBomb();
        if (hasBomb) {
            square.removeBomb();
            updateNeighboursBombCount(x, y);
            return true;
        }

        digExpansion(x, y);
        return false;
    }

    /**
     * Recursively digs neighbors with zero adjacent bombs.
     * Requires that board[x][y] is already dug.
     *
     * @param x row index
     * @param y column index
     */
    private void digExpansion(int x, int y) {
        if (board[x][y].getNeighboursCount() != 0) return;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int r = x + dx, c = y + dy;
                if (validateCoordinates(r, c) && board[r][c].getState() == SquareState.UNTOUCHED) {
                    board[r][c].setState(SquareState.DUG);
                    digExpansion(r, c);
                }
            }
        }
    }

    /**
     * Updates neighbor counts after a bomb is removed at (x, y).
     *
     * @param x row index of removed bomb
     * @param y column index of removed bomb
     */
    private void updateNeighboursBombCount(int x, int y) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                int r = x + dx, c = y + dy;
                if (validateCoordinates(r, c)) {
                    board[r][c].removeNeighbour();
                }
            }
        }
    }

    /**
     * Flags a square as potentially containing a bomb.
     *
     * @param x row index
     * @param y column index
     * @return true if square successfully flagged, false if invalid coordinates or square not untouched
     */
    public synchronized boolean flag(int x, int y) {
        if (!validateCoordinates(x, y) || board[x][y].getState() != SquareState.UNTOUCHED)
            return false;
        board[x][y].setState(SquareState.FLAGGED);
        checkRep();
        return true;
    }

    /**
     * Removes a flag from a square.
     *
     * @param x row index
     * @param y column index
     * @return true if square successfully deflagged, false if invalid coordinates or square not flagged
     */
    public synchronized boolean deflag(int x, int y) {
        if (!validateCoordinates(x, y) || board[x][y].getState() != SquareState.FLAGGED)
            return false;
        board[x][y].setState(SquareState.UNTOUCHED);
        checkRep();
        return true;
    }

    /**
     * Checks the board representation invariant.
     * Throws AssertionError if the invariant is violated.
     */
    private synchronized void checkRep() {
        assert board != null : "board cannot be null";
        assert board.length == sizeX : "board width mismatch";
        for (int i = 0; i < sizeX; i++) {
            assert board[i] != null && board[i].length == sizeY : "board row invalid";
            for (int j = 0; j < sizeY; j++) {
                board[i][j].checkRep();
            }
        }
    }

    @Override
    public synchronized String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizeX; i++) {
            for (int j = 0; j < sizeY; j++) {
                sb.append(board[i][j].toString());
            }
            sb.append("\n");
        }
        sb.deleteCharAt(sb.length() - 1);
        return sb.toString();
    }

    public int getSizeX() { return sizeX; }

    public int getSizeY() { return sizeY; }

    // ------------------------
    // Inner types
    // ------------------------

    /** Possible states of a square */
    private enum SquareState {
        UNTOUCHED,
        FLAGGED,
        DUG
    }

    /** Represents a single square in the board. */
    private static class Square {
        // AF(state, hasBomb, neighboursCount) = Minesweeper square with given state, bomb presence, and adjacent bomb count
        // RI: neighboursCount ∈ [0,8], state ∈ {UNTOUCHED, FLAGGED, DUG}
        // Thread safety: always accessed via Board's synchronized methods → safe
        private SquareState state;
        private boolean hasBomb;
        private int neighboursCount;

        /**
         * Creates a square with given bomb presence and neighbour count.
         *
         * @param hasBomb true if the square has a bomb
         * @param neighboursCount number of bombs adjacent to this square
         */
        public Square(boolean hasBomb, int neighboursCount) {
            this.state = SquareState.UNTOUCHED;
            this.hasBomb = hasBomb;
            this.neighboursCount = neighboursCount;
            checkRep();
        }

        public SquareState getState() { return state; }

        public boolean getHasBomb() { return hasBomb; }

        public int getNeighboursCount() { return neighboursCount; }

        public void setState(SquareState state) { this.state = state; checkRep(); }

        public void removeBomb() { this.hasBomb = false; }

        public void removeNeighbour() { if (neighboursCount > 0) neighboursCount--; }

        @Override
        public String toString() {
            return switch (state) {
                case UNTOUCHED -> "-";
                case FLAGGED -> "F";
                case DUG -> neighboursCount == 0 ? " " : Integer.toString(neighboursCount);
                default -> "";
            };
        }

        /** Checks the square representation invariant */
        private void checkRep() {
            assert state != null : "state cannot be null";
            assert neighboursCount >= 0 && neighboursCount <= 8 : "invalid neighbour count";
        }
    }
}


