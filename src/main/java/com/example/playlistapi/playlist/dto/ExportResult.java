package com.example.playlistapi.playlist.dto;

import org.springframework.http.MediaType;

public record ExportResult(String filename, MediaType contentType, Object body) {
}