package com.example.playlistapi.playlist.dto;

import java.util.List;

public record CreatePlaylistRequest(
        String name,
        String description,
        List<Long> songIds
) {
}
