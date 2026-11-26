package com.example.playlistapi.playlist.export;

import com.example.playlistapi.playlist.persistence.entity.Playlist;
import com.example.playlistapi.song.persistence.entity.Song;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class M3uPlaylistExporterTest {

    private final M3uPlaylistExporter exporter = new M3uPlaylistExporter();

    @Test
    void exportsHeaderAndUrlsInPlaylistOrder() {
        Song first = mock(Song.class);
        when(first.getAudioUrl()).thenReturn("https://example.com/ocean.mp3");

        Song second = mock(Song.class);
        when(second.getAudioUrl()).thenReturn("https://example.com/nuit.mp3");

        Playlist playlist = mock(Playlist.class);
        when(playlist.getSongs()).thenReturn(List.of(first, second));

        assertEquals(List.of(
                "#EXTM3U",
                "https://example.com/ocean.mp3",
                "https://example.com/nuit.mp3"
        ), exporter.export(playlist).lines().toList());
    }

    @Test
    void exportsOnlyHeaderForEmptyPlaylist() {
        Playlist playlist = mock(Playlist.class);
        when(playlist.getSongs()).thenReturn(List.of());

        assertEquals(List.of("#EXTM3U"),
                exporter.export(playlist).lines().toList());
    }
}