package com.sveta.game.view;

import com.sveta.game.Utils.TextUtils;
import com.sveta.game.model.Game;
import com.sveta.game.model.record.GameResult;
import com.sveta.game.model.record.GameSettings;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.util.List;
import java.util.Optional;

public final class GameDialogs {
    private GameDialogs() {
    }

    public static Optional<GameSettings> askNewGame(GameSettings current) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(TextUtils.NEW_GAME);
        dialog.setHeaderText(TextUtils.ENTER_DATA);

        ButtonType okType = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okType, ButtonType.CANCEL);

        TextField rowsField = new TextField(String.valueOf(current.rows()));
        rowsField.setPromptText(TextUtils.ENTER_ROWS);

        TextField colsField = new TextField(String.valueOf(current.cols()));
        colsField.setPromptText(TextUtils.ENTER_COLS);

        String defaultName = current.playerName().isBlank()
                ? TextUtils.DEFAULT_PLAYER
                : current.playerName();
        TextField nameField = new TextField(defaultName);
        nameField.setPromptText(TextUtils.ENTER_NAME);

        dialog.getDialogPane().setContent(createGrid(rowsField, colsField, nameField));

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != okType) {
            return Optional.empty();
        }

        return readSettings(rowsField, colsField, nameField);
    }

    public static void showWin(long seconds) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(TextUtils.WIN_TEXT);
        alert.setHeaderText(TextUtils.TIME_TEXT + " " + formatTime(seconds));
        alert.setContentText(TextUtils.GREAT_JOB_TEXT);
        alert.showAndWait();
    }

    public static void showLeaderboard(List<GameResult> results) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < results.size(); i++) {
            GameResult result = results.get(i);
            text.append(String.format("%2d. %-12s %-5s  %d×%d",
                    i + 1, result.name(), formatTime(result.seconds()),
                    result.rows(), result.cols()));
            text.append('\n');
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(TextUtils.LEADERBOARD_TEXT);
        alert.setHeaderText(TextUtils.BEST_TIMES_TEXT);
        alert.setContentText(text.toString());
        alert.showAndWait();
    }

    public static void showError(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(TextUtils.LEADERBOARD_TEXT);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static Optional<GameSettings> readSettings(
            TextField rowsField,
            TextField colsField,
            TextField nameField
    ) {
        try {
            int rows = Integer.parseInt(rowsField.getText().trim());
            int cols = Integer.parseInt(colsField.getText().trim());

            if (rows < Game.MIN_ROWS_NUMBER || cols < Game.MIN_COLS_NUMBER) {
                return Optional.empty();
            }

            String name = nameField.getText().trim();
            if (name.isBlank()) {
                name = TextUtils.DEFAULT_PLAYER;
            }
            return Optional.of(new GameSettings(rows, cols, name));
        } catch (NumberFormatException e) {
            return Optional.empty();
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

    private static String formatTime(long totalSeconds) {
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }
}
