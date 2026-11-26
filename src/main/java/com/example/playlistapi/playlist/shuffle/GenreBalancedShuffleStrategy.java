package com.example.playlistapi.playlist.shuffle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.playlistapi.song.persistence.entity.Song;
import com.example.playlistapi.song.persistence.entity.Genre;
import org.springframework.stereotype.Component;

@Component
public class GenreBalancedShuffleStrategy implements ShuffleStrategy {

    @Override
    public String name() {
        return "genre-balanced";
    }

    @Override
    public List<Song> shuffle(List<Song> songs) {
        Map<Genre, Deque<Song>> songsByGenre = new LinkedHashMap<>();

        for (Song song : songs) {
            songsByGenre
                    .computeIfAbsent(song.getGenre(), genre -> new ArrayDeque<>())
                    .addLast(song);
        }

        Deque<Deque<Song>> remainingGenres = new ArrayDeque<>(songsByGenre.values());
        List<Song> shuffledSongs = new ArrayList<>(songs.size());

        while (!remainingGenres.isEmpty()) {
            Deque<Song> genreSongs = remainingGenres.removeFirst();
            shuffledSongs.add(genreSongs.removeFirst());

            if (!genreSongs.isEmpty()) {
                remainingGenres.addLast(genreSongs);
            }
        }

        return shuffledSongs;
    }
}