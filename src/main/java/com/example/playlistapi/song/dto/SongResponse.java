package com.example.playlistapi.song.dto;

import com.example.playlistapi.song.persistence.entity.Genre;

public record SongResponse(
        Long id,
        String title,
        String artist,
        Genre genre,
        String audioUrl
) {
}
