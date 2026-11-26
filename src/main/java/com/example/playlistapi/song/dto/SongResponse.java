package com.example.playlistapi.song.dto;

import java.util.List;

public record SongResponse(
        Long id,
        String title,
        String artist,
        String genre,
        String audioUrl
) {
}
