package com.example.playlistapi.playlist.service;

import java.util.EnumMap;
import java.util.Map;
import com.example.playlistapi.song.persistence.entity.Genre;
import org.springframework.stereotype.Service;

@Service
public class GenreSimilarityService {
    private final Map<Genre, Map<Genre, Double>> similarities =
            new EnumMap<>(Genre.class);

    public GenreSimilarityService() {
        register(Genre.ROCK, Genre.INDIE, 0.8);
        register(Genre.ROCK, Genre.POP, 0.5);
        register(Genre.INDIE, Genre.POP, 0.6);
    }

    private void register(Genre a, Genre b, double coefficient) {
        similarities.computeIfAbsent(a, key -> new EnumMap<>(Genre.class))
                .put(b, coefficient);
        similarities.computeIfAbsent(b, key -> new EnumMap<>(Genre.class))
                .put(a, coefficient);
    }

    public double similarity(Genre a, Genre b) {
        if (a == null || b == null) return 0.0;
        if (a == b) return 1.0;
        return similarities.getOrDefault(a, Map.of()).getOrDefault(b, 0.0);
    }
}
