package com.example.playlistapi.playlist.export;

import com.example.playlistapi.playlist.persistence.entity.Playlist;
import com.example.playlistapi.song.persistence.entity.Song;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlsPlaylistExporterTest {

    private final PlsPlaylistExporter exporter = new PlsPlaylistExporter();

    @Test
    void exportsNumberedUrlsInPlaylistOrder() {
        Song first = mock(Song.class);
        when(first.getAudioUrl()).thenReturn("https://example.com/ocean.mp3");

        Song second = mock(Song.class);
        when(second.getAudioUrl()).thenReturn("https://example.com/nuit.mp3");

        Playlist playlist = mock(Playlist.class);
        when(playlist.getSongs()).thenReturn(List.of(first, second));

        List<String> lines = exporter.export(playlist).lines().toList();

        assertEquals("[playlist]", lines.get(0));
        assertEquals(List.of(
                "File1=https://example.com/ocean.mp3",
                "File2=https://example.com/nuit.mp3"
        ), lines.stream().filter(line -> line.startsWith("File")).toList());
        assertTrue(lines.contains("NumberOfEntries=2"));
        assertTrue(lines.contains("Version=2"));
    }

    @Test
    void exportsZeroEntriesForEmptyPlaylist() {
        Playlist playlist = mock(Playlist.class);
        when(playlist.getSongs()).thenReturn(List.of());

        List<String> lines = exporter.export(playlist).lines().toList();

        assertEquals("[playlist]", lines.get(0));
        assertTrue(lines.contains("NumberOfEntries=0"));
        assertTrue(lines.contains("Version=2"));
        assertTrue(lines.stream().noneMatch(line -> line.startsWith("File")));
    }
}