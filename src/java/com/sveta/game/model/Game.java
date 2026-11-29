package com.sveta.game.model;

import com.sveta.game.model.record.GameResult;
import com.sveta.game.model.record.GameSettings;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game {
    public static final int MIN_ROWS_NUMBER = 2;
    public static final int MIN_COLS_NUMBER = 2;
    public static final int DEFAULT_ROWS = 4;
    public static final int DEFAULT_COLS = 4;
    public static final int EMPTY = 0;

    private static final int MOVE_NUMBER = 3;

    private int rows = DEFAULT_ROWS;
    private int cols = DEFAULT_COLS;
    private String playerName = "";
    private int[][] board;
    private int emptyRow;
    private int emptyCol;
    private long startNanos;
    private boolean finished = true;

    public Game() {
        resetBoard();
    }

    public void start(GameSettings settings) {
        if (settings.rows() < MIN_ROWS_NUMBER || settings.cols() < MIN_COLS_NUMBER) {
            throw new IllegalArgumentException("Field must be at least 2x2");
        }

        rows = settings.rows();
        cols = settings.cols();
        playerName = settings.playerName();

        resetBoard();
        mixField();

        startNanos = System.nanoTime();
        finished = false;
    }

    public boolean move(int row, int col) {
        if (finished) {
            return false;
        }

        int distance = Math.abs(row - emptyRow) + Math.abs(col - emptyCol);
        if (distance != 1) {
            return false;
        }

        board[emptyRow][emptyCol] = board[row][col];
        board[row][col] = EMPTY;
        emptyRow = row;
        emptyCol = col;

        if (isWin()) {
            finished = true;
        }
        return true;
    }

    public int getCell(int row, int col) {
        return board[row][col];
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public String getPlayerName() {
        return playerName;
    }

    public boolean isFinished() {
        return finished;
    }

    public long elapsedSeconds() {
        return startNanos == 0 ? 0 : (System.nanoTime() - startNanos) / 1_000_000_000L;
    }

    public GameSettings getSettings() {
        return new GameSettings(rows, cols, playerName);
    }

    public GameResult toResult() {
        return new GameResult(playerName, elapsedSeconds(), rows, cols);
    }

    private void resetBoard() {
        board = new int[rows][cols];

        int value = 1;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (i == rows - 1 && j == cols - 1) {
                    board[i][j] = EMPTY;
                } else {
                    board[i][j] = value++;
                }
            }
        }

        emptyRow = rows - 1;
        emptyCol = cols - 1;
        startNanos = 0;
        finished = true;
    }

    private void mixField() {
        Random random = new Random();
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        int prevRow = -1;
        int prevCol = -1;

        for (int k = 0; k < MOVE_NUMBER; k++) {
            List<int[]> neighbors = new ArrayList<>();

            for (int[] direction : directions) {
                int nextRow = emptyRow + direction[0];
                int nextCol = emptyCol + direction[1];

                if (nextRow >= 0 && nextRow < rows
                        && nextCol >= 0 && nextCol < cols
                        && !(nextRow == prevRow && nextCol == prevCol)) {
                    neighbors.add(new int[]{nextRow, nextCol});
                }
            }

            int[] pick = neighbors.get(random.nextInt(neighbors.size()));
            prevRow = emptyRow;
            prevCol = emptyCol;

            board[emptyRow][emptyCol] = board[pick[0]][pick[1]];
            board[pick[0]][pick[1]] = EMPTY;
            emptyRow = pick[0];
            emptyCol = pick[1];
        }
    }

    private boolean isWin() {
        if (board[rows - 1][cols - 1] != EMPTY) {
            return false;
        }

        int expected = 1;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (i == rows - 1 && j == cols - 1) {
                    continue;
                }
                if (board[i][j] != expected) {
                    return false;
                }
                expected++;
            }
        }
        return true;
    }
}
