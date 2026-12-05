package com.sveta.game.view;

import com.sveta.game.Utils.TextUtils;
import com.sveta.game.model.Game;
import javafx.scene.control.Button;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;

import java.util.function.BiConsumer;

public class BoardView {
    private final GridPane matrix;
    private Button[][] cells;
    private BiConsumer<Integer, Integer> onCellClick = (row, col) -> {
    };

    public BoardView(GridPane matrix) {
        this.matrix = matrix;
    }

    public void setOnCellClick(BiConsumer<Integer, Integer> handler) {
        this.onCellClick = handler;
    }

    public void build(Game game) {
        matrix.getChildren().clear();
        configureGrid(game);

        cells = new Button[game.getRows()][game.getCols()];
        for (int i = 0; i < game.getRows(); i++) {
            for (int j = 0; j < game.getCols(); j++) {
                Button button = new Button();
                button.setPrefSize(60, 60);
                button.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

                int row = i;
                int col = j;
                button.setOnAction(event -> onCellClick.accept(row, col));

                cells[i][j] = button;
                matrix.add(button, j, i);
            }
        }

        update(game);
    }

    public void update(Game game) {
        for (int i = 0; i < game.getRows(); i++) {
            for (int j = 0; j < game.getCols(); j++) {
                int value = game.getCell(i, j);
                cells[i][j].setText(value == Game.EMPTY
                        ? TextUtils.EMPTY_BUTTON_TEXT
                        : String.valueOf(value));
            }
        }
    }

    private void configureGrid(Game game) {
        matrix.getColumnConstraints().clear();
        matrix.getRowConstraints().clear();

        for (int j = 0; j < game.getCols(); j++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setHgrow(Priority.SOMETIMES);
            column.setMinWidth(10);
            column.setPrefWidth(100);
            matrix.getColumnConstraints().add(column);
        }

        for (int i = 0; i < game.getRows(); i++) {
            RowConstraints row = new RowConstraints();
            row.setVgrow(Priority.SOMETIMES);
            row.setMinHeight(10);
            row.setPrefHeight(30);
            matrix.getRowConstraints().add(row);
        }
    }
}
