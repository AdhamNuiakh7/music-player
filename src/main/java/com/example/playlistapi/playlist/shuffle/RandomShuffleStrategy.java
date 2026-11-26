package com.example.playlistapi.playlist.shuffle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.example.playlistapi.song.persistence.entity.Song;
import org.springframework.stereotype.Component;

@Component
public class RandomShuffleStrategy implements ShuffleStrategy {

    @Override
    public String name() {
        return "random";
    }

    @Override
    public List<Song> shuffle(List<Song> songs) {
        List<Song> shuffledSongs = new ArrayList<>(songs);
        Collections.shuffle(shuffledSongs);
        return shuffledSongs;
    }
}