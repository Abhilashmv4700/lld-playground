package com.lldplayground.game.xox.model;

public class XoxSession {
    private final String roomId;
    private final String[] board; // size 9
    private String playerX;
    private String playerO;
    private String currentPlayer; // "X" or "O"
    private String winner; // null, "X", "O", "Draw"
    private boolean isLocal;

    public XoxSession(String roomId, String playerXName, boolean isLocal) {
        this.roomId = roomId;
        this.board = new String[9];
        for (int i = 0; i < 9; i++) {
            board[i] = "";
        }
        this.playerX = playerXName;
        this.playerO = isLocal ? "Player O" : null;
        this.currentPlayer = "X";
        this.winner = null;
        this.isLocal = isLocal;
    }

    public synchronized void joinPlayerO(String playerOName) {
        if (this.isLocal) return;
        this.playerO = playerOName;
    }

    public synchronized void makeMove(String playerName, int position) {
        if (winner != null) return;
        if (position < 0 || position >= 9 || !board[position].isEmpty()) return;

        // Validation for online mode
        if (!isLocal) {
            if (playerO == null) return; // Wait for Player O to join
            if (currentPlayer.equals("X") && !playerName.equals(playerX)) return;
            if (currentPlayer.equals("O") && !playerName.equals(playerO)) return;
        }

        // Apply move
        board[position] = currentPlayer;

        // Check winner
        if (checkWin(currentPlayer)) {
            winner = currentPlayer;
        } else if (isBoardFull()) {
            winner = "Draw";
        } else {
            // Switch player
            currentPlayer = currentPlayer.equals("X") ? "O" : "X";
        }
    }

    private boolean checkWin(String player) {
        int[][] winPositions = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8}, // Rows
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, // Columns
            {0, 4, 8}, {2, 4, 6}             // Diagonals
        };
        for (int[] pos : winPositions) {
            if (board[pos[0]].equals(player) && board[pos[1]].equals(player) && board[pos[2]].equals(player)) {
                return true;
            }
        }
        return false;
    }

    private boolean isBoardFull() {
        for (String cell : board) {
            if (cell.isEmpty()) return false;
        }
        return true;
    }

    public synchronized void resetGame() {
        for (int i = 0; i < 9; i++) {
            board[i] = "";
        }
        this.currentPlayer = "X";
        this.winner = null;
    }

    // Getters and Setters
    public String getRoomId() {
        return roomId;
    }

    public String[] getBoard() {
        return board;
    }

    public String getPlayerX() {
        return playerX;
    }

    public String getPlayerO() {
        return playerO;
    }

    public String getCurrentPlayer() {
        return currentPlayer;
    }

    public String getWinner() {
        return winner;
    }

    public boolean isLocal() {
        return isLocal;
    }
}
