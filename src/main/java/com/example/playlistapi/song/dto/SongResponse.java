package com.example.playlistapi.song.dto;

import java.util.List;

public record SongResponse(

        String title,
        String artist,
        String genre,
        String audioUrl
) {
}
