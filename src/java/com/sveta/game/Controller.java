package com.sveta.game;

import com.sveta.game.Utils.TextUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.*;

public class Controller {
    @FXML
    private GridPane matrix;

    private Button[][] cells;

    private int emptyRow;
    private int emptyCol;
    private long startNanos;

    final int MOVE_NUMBER = 3;
    final int MIN_ROWS_NUMBER = 2;
    final int MIN_COLS_NUMBER = 2;

    private final TextUtils textUtils = new TextUtils();

    private int rows = 4;
    private int cols = 4;
    private String playerName = textUtils.DEFAULT_PLAYER;

    private static final int MAX_RESULTS = 10;

    private record Result(String name, long seconds, int rows, int cols) {
    }

    private final List<Result> results = new ArrayList<>();

    private boolean isWin() {
        if (!cells[rows - 1][cols - 1].getText().equals(textUtils.EMPTY_BUTTON_TEXT)) {
            return false;
        }
        for (int i = 0, expectedButtonText = 1; i < rows; i++) {
            for (int j = 0; j < cols; j++, expectedButtonText++) {
                if (i == rows - 1 && j == cols - 1) {
                    continue;
                }

                if (!cells[i][j].getText().equals(String.valueOf(expectedButtonText))) {
                    return false;
                }
            }
        }
        return true;
    }

    @FXML
    void clickStartButton() {
        if (!askNumberOfField()) return;

        buildGameBoard();
        mixField();
        startNanos = System.nanoTime();
    }

    private void buildGameBoard() {
        clearField();
        cells = new Button[rows][cols];
        for (int i = 0, fieldTextHolderNumber = 1; i < rows; i++) {
            for (int j = 0; j < cols; j++, fieldTextHolderNumber++) {
                Button b = new Button();

                b.setPrefSize(60, 60);
                b.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                b.setOnAction(this::handleCellClick);

                cells[i][j] = b;
                matrix.add(b, j, i);

                if (i == rows - 1 && j == cols - 1) {
                    cells[i][j].setText(textUtils.EMPTY_BUTTON_TEXT);
                } else {
                    cells[i][j].setText(String.valueOf(fieldTextHolderNumber));
                }
            }
        }

        emptyRow = rows - 1;
        emptyCol = cols - 1;
    }

    private void clearField() {
        matrix.getChildren().clear();
    }

    private boolean askNumberOfField() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(textUtils.NEW_GAME);
        dialog.setHeaderText(textUtils.ENTER_DATA);

        ButtonType okType = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okType, ButtonType.CANCEL);

        TextField rowsField = new TextField(String.valueOf(rows));
        rowsField.setPromptText(textUtils.ENTER_ROWS);

        TextField colsField = new TextField(String.valueOf(cols));
        colsField.setPromptText(textUtils.ENTER_COLS);

        TextField nameField = new TextField(playerName);
        nameField.setPromptText(textUtils.ENTER_NAME);

        GridPane grid = createGrid(rowsField, colsField, nameField);
        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isEmpty() || result.get() != okType) return false;

        return addRowsAndCols(rowsField, colsField, nameField);
    }

    private boolean addRowsAndCols(TextField rowsField, TextField colsField, TextField nameField) {
        try {
            int r = Integer.parseInt(rowsField.getText().trim());
            int c = Integer.parseInt(colsField.getText().trim());
            String name = nameField.getText().trim();

            if (r < MIN_ROWS_NUMBER || c < MIN_COLS_NUMBER) return false;

            rows = r;
            cols = c;
            playerName = name;
            return true;
        } catch (NumberFormatException _) {
            return false;
        }
    }

    private static GridPane createGrid(TextField rowsField, TextField colsField, TextField nameField) {
        GridPane grid = new GridPane();

        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Rows:"), 0, 0);
        grid.add(rowsField, 1, 0);
        grid.add(new Label("Cols:"), 0, 1);
        grid.add(colsField, 1, 1);
        grid.add(new Label("Name:"), 0, 2);
        grid.add(nameField, 1, 2);
        return grid;
    }

    private void mixField() {
        final Random random = new Random();
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        int prevRow = -1, prevCol = -1;

        for (int k = 0; k < MOVE_NUMBER; k++) {
            List<int[]> neighbors = new ArrayList<>();

            searchForNeighbors(dirs, prevRow, prevCol, neighbors);

            int[] pick = neighbors.get(random.nextInt(neighbors.size()));

            prevRow = emptyRow;
            prevCol = emptyCol;

            cells[emptyRow][emptyCol].setText(cells[pick[0]][pick[1]].getText());
            cells[pick[0]][pick[1]].setText(textUtils.EMPTY_BUTTON_TEXT);
            emptyRow = pick[0];
            emptyCol = pick[1];
        }
    }

    private void searchForNeighbors(int[][] dirs, int prevRow, int prevCol, List<int[]> neighbors) {
        for (int[] d : dirs) {
            int nr = emptyRow + d[0];
            int nc = emptyCol + d[1];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols
                    && !(nr == prevRow && nc == prevCol)) {
                neighbors.add(new int[]{nr, nc});
            }
        }
    }

    @FXML
    void handleCellClick(ActionEvent event) {
        Button clicked = (Button) event.getSource();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (cells[i][j] == clicked) {
                    tryMove(i, j);
                    return;
                }
            }
        }
    }

    private void tryMove(int rowIndex, int colIndex) {
        int distance = Math.abs(rowIndex - emptyRow) + Math.abs(colIndex - emptyCol);

        int ALLOWED_MOVED_DISTANCE = 1;
        if (distance != ALLOWED_MOVED_DISTANCE) {
            return;
        }

        cells[emptyRow][emptyCol].setText(cells[rowIndex][colIndex].getText());
        cells[rowIndex][colIndex].setText(textUtils.EMPTY_BUTTON_TEXT);

        emptyRow = rowIndex;
        emptyCol = colIndex;

        boolean win = isWin();
        if (win) {
            showWinAlert();
        }
    }

    private void showWinAlert() {
        long totalSeconds = (System.nanoTime() - startNanos) / 1_000_000_000L;

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(textUtils.WIN_TEXT);
        alert.setHeaderText(textUtils.TIME_TEXT + " " + formatTime(totalSeconds));
        alert.setContentText(textUtils.GREAT_JOB_TEXT);
        alert.showAndWait();

        Result current = new Result(playerName, totalSeconds, rows, cols);
        results.add(current);
        results.sort(Comparator.comparingLong(Result::seconds));
        while (results.size() > MAX_RESULTS) {
            results.removeLast();
        }
        showLeaderboard();
    }

    private void showLeaderboard() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < results.size(); i++) {
            Result r = results.get(i);
            text.append(String.format("%2d. %-12s %-5s  %d×%d",
                    i + 1, r.name(), formatTime(r.seconds()), r.rows(), r.cols()));
            text.append('\n');
        }

        Alert leaderboard = new Alert(Alert.AlertType.INFORMATION);
        leaderboard.setTitle(textUtils.LEADERBOARD_TEXT);
        leaderboard.setHeaderText(textUtils.BEST_TIMES_TEXT);
        leaderboard.setContentText(text.toString());
        leaderboard.showAndWait();
    }

    private String formatTime(long totalSeconds) {
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }
}