/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package minesweeper.server;

import minesweeper.Board;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Multiplayer Minesweeper server.
 *
 * <p>This server listens for TCP client connections and lets multiple clients play
 * cooperatively on a shared {@link Board}. Each client runs in its own thread and
 * may send commands like {@code look}, {@code dig x y}, {@code flag x y}, etc.
 *
 * <p>Thread safety argument:
 * <ul>
 *   <li>Each client is handled in its own thread via {@link #serve()} spawning new
 *       threads for {@link #handleConnection(Socket)}.</li>
 *   <li>The shared mutable state is:
 *       <ul>
 *         <li>{@code board}, representing the shared game board.</li>
 *         <li>{@code playerCount}, counting connected players.</li>
 *       </ul>
 *   </li>
 *   <li>{@code playerCount} is an {@link AtomicInteger}, so increments/decrements are atomic
 *       and visible to all threads without synchronization.</li>
 *   <li>{@code board} is thread-safe by construction: its public mutators
 *       ({@code dig()}, {@code flag()}, {@code deflag()}, and {@code toString()})
 *       are {@code synchronized} methods, ensuring mutual exclusion during access
 *       by concurrent threads.</li>
 *   <li>Each thread handles its own {@link Socket}, {@link BufferedReader}, and
 *       {@link PrintWriter} — all of which are confined to a single thread, avoiding
 *       race conditions on network I/O.</li>
 * </ul>
 * Therefore, the overall system is thread-safe: the shared mutable state is properly protected.
 */
public class MinesweeperServer {

    // ===============================
    // == System thread safety argument ==
    // ===============================
    //
    // - Board: Thread-safe because all public methods that mutate or observe it
    //   (dig, flag, deflag, toString) are synchronized on the Board instance.
    // - playerCount: Thread-safe via AtomicInteger (atomic operations, visibility guarantees).
    // - Each client connection runs in a separate thread with no shared
    //   reader/writer/socket objects.
    // - serverSocket.accept() is run by only one thread.
    //
    // -> Therefore, MinesweeperServer is thread-safe.

    /** Default server port. */
    private static final int DEFAULT_PORT = 4444;
    /** Maximum port number as defined by ServerSocket. */
    private static final int MAXIMUM_PORT = 65535;
    /** Default square board size. */
    private static final int DEFAULT_SIZE = 10;

    private static final String HELP_SERVER_MSG = "Valid commands: look - shows the board; " +
            "dig X Y - digs square (X,Y); " +
            "flag X Y - flags square; " +
            "deflag X Y - removes flag; " +
            "bye - disconnects; " +
            "help - shows this message.";

    private static final String BYE_USER_MSG = "bye";

    private static final String BOOM_MSG = "BOOM!";

    /** Socket for receiving incoming connections. */
    private final ServerSocket serverSocket;
    /** True if the server should *not* disconnect a client after a BOOM message. */
    private final boolean debug;

    /** Shared game board, accessed by all threads. */
    private final Board board;

    /** Number of currently connected players. */
    private final AtomicInteger playerCount;


    // ===============================
    // == Abstraction Function, RI, Exposure ==
    // ===============================
    //
    // Abstraction Function (AF):
    //   AF(this) = a Minesweeper server that listens for TCP clients on `serverSocket`,
    //              coordinates shared access to the board `board`, tracks `playerCount`
    //              active clients, and disconnects clients after "BOOM!" unless in debug mode.
    //
    // Representation Invariant (RI):
    //   - serverSocket != null
    //   - 0 <= serverSocket.getLocalPort() <= 65535
    //   - board != null
    //   - playerCount != null
    //
    // Rep Exposure:
    //   - All rep fields are private and final except for AtomicInteger,
    //     which is safely mutable via its atomic methods.
    //   - No rep fields are ever returned or exposed directly.

    /**
     * Make a MinesweeperServer that listens for connections on port.
     *
     * @param board shared Minesweeper board; must be thread-safe
     * @param port port number, requires 0 <= port <= 65535
     * @param debug debug mode flag (true keeps clients alive after BOOM)
     * @throws IOException if an error occurs opening the server socket
     */
    public MinesweeperServer(Board board, int port, boolean debug) throws IOException {
        serverSocket = new ServerSocket(port);
        this.debug = debug;
        this.board = board;
        this.playerCount = new AtomicInteger(0);
        checkRep();
    }

    /** Check the representation invariant. */
    private void checkRep() {
        assert serverSocket != null;
        assert board != null;
        assert playerCount != null;
        assert serverSocket.getLocalPort() >= 0 && serverSocket.getLocalPort() <= MAXIMUM_PORT;
    }

    /**
     * Run the server, listening for client connections and handling them.
     * Never returns unless an exception is thrown.
     *
     * @throws IOException if the main server socket is broken
     *                     (IOExceptions from individual clients do *not* terminate serve()).
     */
    public void serve() throws IOException {
        while (true) {
            Socket socket = serverSocket.accept();

            new Thread(() -> {
                try {
                    playerCount.incrementAndGet();
                    handleConnection(socket);
                } catch (IOException e) {
                    System.err.println("Error handling client: " + e.getMessage());
                } finally {
                    try {
                        socket.close();
                        playerCount.decrementAndGet();
                    } catch (IOException e) {
                        System.err.println("Error closing client socket: " + e.getMessage());
                    }
                }
            }).start();
        }
    }

    /**
     * Handle a single client connection. Returns when client disconnects.
     *
     * @param socket socket where the client is connected
     * @throws IOException if the connection encounters an error or terminates unexpectedly
     */
    private void handleConnection(Socket socket) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        String helloMessage = "Welcome to Minesweeper. Board: " + board.getSizeY() +
                " columns by " + board.getSizeX() + " rows. Players: " + playerCount +
                " including you. Type 'help' for help.";
        out.println(helloMessage);

        try {
            String line;
            while ((line = in.readLine()) != null) {
                String output = handleRequest(line);
                if (output.equals(BYE_USER_MSG)) break;
                out.println(output);
                if (output.equals(BOOM_MSG) && !debug)
                    break;
            }
        } finally {
            out.close();
            in.close();
        }
    }

    /**
     * Handler for client input, performing requested operations and returning an output message.
     *
     * @param input message from client
     * @return message to client, never null
     */
    String handleRequest(String input) {
        String regex = "(look)|(help)|(bye)|"
                + "(dig -?\\d+ -?\\d+)|(flag -?\\d+ -?\\d+)|(deflag -?\\d+ -?\\d+)";
        if (!input.matches(regex)) {
            return HELP_SERVER_MSG;
        }
        String[] tokens = input.split(" ");
        if (tokens[0].equals("look")) {
            return board.toString();
        } else if (tokens[0].equals("help")) {
            return HELP_SERVER_MSG;
        } else if (tokens[0].equals("bye")) {
            return BYE_USER_MSG;
        } else {
            int x = Integer.parseInt(tokens[1]);
            int y = Integer.parseInt(tokens[2]);
            if (tokens[0].equals("dig")) {
                if (board.dig(x, y)) return BOOM_MSG;
            } else if (tokens[0].equals("flag")) {
                board.flag(x, y);
            } else if (tokens[0].equals("deflag")) {
                board.deflag(x, y);
            }
            return board.toString();
        }
    }

    /**
     * Load a board from file, strict grammar: X Y newline, then X lines with Y 0/1 values
     */
    private static Board loadBoardFromFile(Optional<File> file) throws RuntimeException {
        if (file.isEmpty()) throw new RuntimeException("file not found");
        File f = file.get();

        try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
            String header = reader.readLine();
            if (header == null) throw new RuntimeException("Invalid file: missing header line");
            if (!header.matches("\\d+ \\d+"))
                throw new RuntimeException("Invalid header format");
            String[] headerTokens = header.split(" ");
            int sizeX = Integer.parseInt(headerTokens[0]);
            int sizeY = Integer.parseInt(headerTokens[1]);

            int[][] matrix = new int[sizeX][sizeY];
            for (int row = 0; row < sizeX; row++) {
                String line = reader.readLine();
                if (line == null) throw new RuntimeException("Missing board line at " + (row+2));
                String rowRegex = "([01]( [01]){" + (sizeY-1) + "})";
                if (!line.matches(rowRegex))
                    throw new RuntimeException("Invalid board line at " + (row+2));
                String[] tokens = line.split(" ");
                for (int col = 0; col < sizeY; col++) {
                    matrix[row][col] = Integer.parseInt(tokens[col]);
                }
            }

            if (reader.readLine() != null)
                throw new RuntimeException("Extra content after board");
            return new Board(matrix, sizeX, sizeY);
        } catch (IOException e) {
            throw new RuntimeException("Error reading file", e);
        }
    }

    /**
     * Start a Minesweeper server from a board file or random board.
     */
    public static void runMinesweeperServer(boolean debug, Optional<File> file,
                                            int sizeX, int sizeY, int port) throws IOException {
        Board board;
        if (file.isPresent()) {
            board = loadBoardFromFile(file);
        } else {
            board = new Board(sizeX, sizeY);
        }
        MinesweeperServer server = new MinesweeperServer(board, port, debug);
        server.serve();
    }

    /**
     * Command-line entry point for MinesweeperServer.
     */
    public static void main(String[] args) {
        boolean debug = false;
        int port = DEFAULT_PORT;
        int sizeX = DEFAULT_SIZE;
        int sizeY = DEFAULT_SIZE;
        Optional<File> file = Optional.empty();

        Queue<String> arguments = new LinkedList<>(Arrays.asList(args));
        try {
            while (!arguments.isEmpty()) {
                String flag = arguments.remove();
                try {
                    switch (flag) {
                        case "--debug": debug = true; break;
                        case "--no-debug": debug = false; break;
                        case "--port":
                            port = Integer.parseInt(arguments.remove());
                            if (port < 0 || port > MAXIMUM_PORT)
                                throw new IllegalArgumentException("port " + port + " out of range");
                            break;
                        case "--size":
                            String[] sizes = arguments.remove().split(",");
                            sizeX = Integer.parseInt(sizes[0]);
                            sizeY = Integer.parseInt(sizes[1]);
                            file = Optional.empty();
                            break;
                        case "--file":
                            file = Optional.of(new File(arguments.remove()));
                            sizeX = -1;
                            sizeY = -1;
                            if (!file.get().isFile())
                                throw new IllegalArgumentException("file not found: " + file.get());
                            break;
                        default: throw new IllegalArgumentException("unknown option: " + flag);
                    }
                } catch (NoSuchElementException nsee) {
                    throw new IllegalArgumentException("missing argument for " + flag);
                } catch (NumberFormatException nfe) {
                    throw new IllegalArgumentException("unable to parse number for " + flag);
                }
            }
        } catch (IllegalArgumentException iae) {
            System.err.println(iae.getMessage());
            System.err.println("usage: MinesweeperServer [--debug | --no-debug] [--port PORT] [--size SIZE_X,SIZE_Y | --file FILE]");
            return;
        }

        try {
            runMinesweeperServer(debug, file, sizeX, sizeY, port);
        } catch (IOException ioe) {
            throw new RuntimeException(ioe);
        }
    }
}


