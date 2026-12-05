package com.sveta.game;

import com.sveta.game.Utils.TextUtils;
import com.sveta.game.model.Game;
import com.sveta.game.model.record.GameResult;
import com.sveta.game.model.record.GameSettings;
import com.sveta.game.model.Leaderboard;
import com.sveta.game.view.BoardView;
import com.sveta.game.view.GameDialogs;
import javafx.fxml.FXML;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.util.Optional;

public class Controller {
    @FXML
    private GridPane matrix;

    private final Game game = new Game();
    private final Leaderboard leaderboard = new Leaderboard();

    private BoardView boardView;

    @FXML
    private void initialize() {
        boardView = new BoardView(matrix);
        boardView.setOnCellClick(this::handleCellClick);
        boardView.build(game);
        leaderboard.load();
    }

    @FXML
    void clickStartButton() {
        Optional<GameSettings> settings = GameDialogs.askNewGame(game.getSettings());
        if (settings.isEmpty()) {
            return;
        }

        game.start(settings.get());
        boardView.build(game);
    }

    private void handleCellClick(int row, int col) {
        if (!game.move(row, col)) {
            return;
        }

        boardView.update(game);
        if (game.isFinished()) {
            handleWin();
        }
    }

    private void handleWin() {
        GameResult result = game.toResult();
        GameDialogs.showWin(result.seconds());

        leaderboard.add(result);
        try {
            leaderboard.save();
        } catch (IOException e) {
            GameDialogs.showError(TextUtils.SAVE_ERROR_TEXT, e.getMessage());
        }

        GameDialogs.showLeaderboard(leaderboard.getResults());
    }

    @FXML
    void clickLeadereBoardButton() {
        GameDialogs.showLeaderboard(leaderboard.getResults());
    }
}