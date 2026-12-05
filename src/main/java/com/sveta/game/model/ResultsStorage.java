package com.sveta.game.model;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sveta.game.model.record.GameResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ResultsStorage {
    private static final Path RESULTS_FILE =
            Path.of(System.getProperty("user.home"), ".fifteen-puzzle", "results.json");

    private static final TypeReference<List<GameResult>> RESULTS_TYPE = new TypeReference<>() {};

    private final ObjectMapper mapper = new ObjectMapper();

    public List<GameResult> load() {
        if (!Files.exists(RESULTS_FILE)) {
            return List.of();
        }
        try {
            List<GameResult> loaded = mapper.readValue(RESULTS_FILE.toFile(), RESULTS_TYPE);
            return loaded == null ? List.of() : loaded;
        } catch (IOException e) {
            System.err.println("Can't read file " + RESULTS_FILE + ": " + e.getMessage());
            return List.of();
        }
    }

    public void save(List<GameResult> results) throws IOException {
        Files.createDirectories(RESULTS_FILE.getParent());
        mapper.writerWithDefaultPrettyPrinter().writeValue(RESULTS_FILE.toFile(), results);
    }
}
