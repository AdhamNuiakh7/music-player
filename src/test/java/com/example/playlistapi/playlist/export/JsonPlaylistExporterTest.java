package com.example.playlistapi.playlist.export;

import com.example.playlistapi.playlist.persistence.entity.Playlist;
import com.example.playlistapi.song.persistence.entity.Song;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JsonPlaylistExporterTest {

    private final JsonPlaylistExporter exporter = new JsonPlaylistExporter();

    @Test
    void exportsPlaylistMetadataAndSongsInPlaylistOrder() {
        Song ocean = mockSong(3L, "Océan", "https://example.com/ocean.mp3");
        Song night = mockSong(1L, "Nuit", "https://example.com/nuit.mp3");

        Playlist playlist = mock(Playlist.class);
        when(playlist.getId()).thenReturn(7L);
        when(playlist.getName()).thenReturn("Ma playlist");
        when(playlist.getDescription()).thenReturn("Mes favoris");
        when(playlist.getSongs()).thenReturn(List.of(ocean, night));

        JsonPlaylistExporter.JsonPlaylist result = exporter.export(playlist);

        assertEquals(7L, result.id());
        assertEquals("Ma playlist", result.name());
        assertEquals("Mes favoris", result.description());
        assertEquals(2, result.songs().size());

        assertEquals(3L, result.songs().get(0).id());
        assertEquals("Océan", result.songs().get(0).title());
        assertEquals("https://example.com/ocean.mp3",
                result.songs().get(0).audioUrl());

        assertEquals(1L, result.songs().get(1).id());
        assertEquals("Nuit", result.songs().get(1).title());
        assertEquals("https://example.com/nuit.mp3",
                result.songs().get(1).audioUrl());
    }

    @Test
    void exportsEmptyPlaylistWithNoSongs() {
        Playlist playlist = mock(Playlist.class);
        when(playlist.getSongs()).thenReturn(List.of());

        JsonPlaylistExporter.JsonPlaylist result = exporter.export(playlist);

        assertTrue(result.songs().isEmpty());
    }

    private Song mockSong(long id, String title, String audioUrl) {
        Song song = mock(Song.class);
        when(song.getId()).thenReturn(id);
        when(song.getTitle()).thenReturn(title);
        when(song.getAudioUrl()).thenReturn(audioUrl);
        return song;
    }
}