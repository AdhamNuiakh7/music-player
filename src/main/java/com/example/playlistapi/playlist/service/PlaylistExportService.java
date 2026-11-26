package com.example.playlistapi.playlist.service;

import com.example.playlistapi.playlist.dto.ExportResult;

public interface PlaylistExportService {

    ExportResult export(Long playlistId, String format);
}