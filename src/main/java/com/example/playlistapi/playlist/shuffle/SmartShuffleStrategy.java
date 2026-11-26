package com.example.playlistapi.playlist.shuffle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import com.example.playlistapi.song.persistence.entity.Song;
import org.springframework.stereotype.Component;

@Component
public class SmartShuffleStrategy implements ShuffleStrategy {

    @Override
    public String name() {
        return "smart";
    }

    @Override
    public List<Song> shuffle(List<Song> songs) {
        Map<String, Deque<Song>> songsByArtist = new LinkedHashMap<>();

        for (Song song : songs) {
            songsByArtist
                    .computeIfAbsent(song.getArtist(), artist -> new ArrayDeque<>())
                    .addLast(song);
        }

        PriorityQueue<Deque<Song>> availableArtists = new PriorityQueue<>(
                Comparator.<Deque<Song>>comparingInt(Deque::size).reversed());
        availableArtists.addAll(songsByArtist.values());

        List<Song> shuffledSongs = new ArrayList<>(songs.size());
        Deque<Song> previousArtistSongs = new ArrayDeque<>();

        while (!availableArtists.isEmpty()) {
            Deque<Song> currentArtistSongs = availableArtists.remove();
            shuffledSongs.add(currentArtistSongs.removeFirst());

            if (!previousArtistSongs.isEmpty()) {
                availableArtists.add(previousArtistSongs);
            }

            previousArtistSongs = currentArtistSongs;
        }

        shuffledSongs.addAll(previousArtistSongs);
        return shuffledSongs;
    }
}