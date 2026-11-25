package com.example.playlistapi.playlist.dto;
import java.util.List;

public record PlaylistResponse(
        Long id,
        String name,
        String description,
        List<Long> songIds
) {
}
