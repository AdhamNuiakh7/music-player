package com.example.playlistapi.playlist.service;

import java.util.List;

import com.example.playlistapi.playlist.dto.ExportResult;
import com.example.playlistapi.playlist.export.PlaylistExporter;
import com.example.playlistapi.playlist.persistence.entity.Playlist;
import com.example.playlistapi.playlist.persistence.repo.PlaylistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PlaylistExportServiceImp implements PlaylistExportService {

    private final PlaylistRepository playlistRepository;
    private final List<PlaylistExporter> exporters;

    public PlaylistExportServiceImp(PlaylistRepository playlistRepository,
                                    List<PlaylistExporter> exporters) {
        this.playlistRepository = playlistRepository;
        this.exporters = exporters;
    }

    @Override
    @Transactional(readOnly = true)
    public ExportResult export(Long playlistId, String format) {
        PlaylistExporter exporter = exporters.stream()
                .filter(candidate -> candidate.format().equalsIgnoreCase(format))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Format d'export inconnu : " + format));

        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Playlist introuvable"));

        String filename = "playlist-" + playlistId + "." + exporter.format();
        return new ExportResult(
                filename, exporter.contentType(), exporter.export(playlist));
    }
}