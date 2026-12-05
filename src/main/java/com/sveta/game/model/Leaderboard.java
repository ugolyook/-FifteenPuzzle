package com.sveta.game.model;

import com.sveta.game.model.record.GameResult;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Leaderboard {
    private static final int MAX_RESULTS = 10;

    private final List<GameResult> results = new ArrayList<>();
    private final ResultsStorage storage = new ResultsStorage();

    public void load() {
        results.clear();
        results.addAll(storage.load());
        sortAndTrim();
    }

    public void add(GameResult result) {
        results.add(result);
        sortAndTrim();
    }

    public void save() throws IOException {
        storage.save(results);
    }

    public List<GameResult> getResults() {
        return Collections.unmodifiableList(results);
    }

    private void sortAndTrim() {
        results.sort(Comparator.comparingLong(GameResult::seconds));
        while (results.size() > MAX_RESULTS) {
            results.removeLast();
        }
    }
}
