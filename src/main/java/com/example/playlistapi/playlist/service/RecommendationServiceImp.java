package com.example.playlistapi.playlist.service;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.example.playlistapi.playlist.persistence.entity.Playlist;
import com.example.playlistapi.playlist.persistence.repo.PlaylistRepository;
import com.example.playlistapi.song.dto.SongResponse;
import com.example.playlistapi.song.persistence.entity.Genre;
import com.example.playlistapi.song.persistence.entity.Song;
import com.example.playlistapi.song.persistence.repo.SongRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RecommendationServiceImp implements RecommendationService {
    private final PlaylistRepository playlistRepository;
    private final SongRepository songRepository;
    private final GenreSimilarityService genreSimilarityService;

    public RecommendationServiceImp(PlaylistRepository playlistRepository,
                                    SongRepository songRepository,
                                    GenreSimilarityService genreSimilarityService) {
        this.playlistRepository = playlistRepository;
        this.songRepository = songRepository;
        this.genreSimilarityService = genreSimilarityService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SongResponse> recommend(Long playlistId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Playlist introuvable"));

        Set<Long> existingSongIds = new HashSet<>();
        Map<Genre, Long> counts = new EnumMap<>(Genre.class);
        for (Song song : playlist.getSongs()) {
            existingSongIds.add(song.getId());
            if (song.getGenre() != null) {
                counts.merge(song.getGenre(), 1L, Long::sum);
            }
        }
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        if (total == 0) return List.of();

        Map<Genre, Double> scores = new EnumMap<>(Genre.class);
        for (Genre candidate : Genre.values()) {
            double score = counts.entrySet().stream()
                    .mapToDouble(entry -> ((double) entry.getValue() / total)
                            * genreSimilarityService.similarity(entry.getKey(), candidate))
                    .sum();
            scores.put(candidate, score);
        }

        return songRepository.findAll().stream()
                .filter(song -> !existingSongIds.contains(song.getId()))
                .filter(song -> song.getGenre() != null)
                .filter(song -> scores.get(song.getGenre()) > 0.0)
                .sorted(Comparator.<Song>comparingDouble(
                                song -> scores.get(song.getGenre())).reversed()
                        .thenComparing(Song::getId))
                .map(this::toResponse)
                .toList();
    }

    private SongResponse toResponse(Song song) {
        return new SongResponse(song.getId(), song.getTitle(), song.getArtist(),
                song.getGenre(), song.getAudioUrl());
    }
}
