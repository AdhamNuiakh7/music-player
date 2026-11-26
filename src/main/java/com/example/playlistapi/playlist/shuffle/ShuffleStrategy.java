package com.example.playlistapi.playlist.shuffle;

import com.example.playlistapi.song.persistence.entity.Song;

import java.util.List;



public interface ShuffleStrategy {

    String name();

    List<Song> shuffle(List<Song> songs);
}