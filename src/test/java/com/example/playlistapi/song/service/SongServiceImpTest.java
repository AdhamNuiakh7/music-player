package com.example.playlistapi.song.service;

import java.util.List;

import com.example.playlistapi.song.dto.SongResponse;
import com.example.playlistapi.song.persistence.entity.Song;
import com.example.playlistapi.song.persistence.entity.Genre;
import com.example.playlistapi.song.persistence.repo.SongRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SongServiceImpTest {

    @Mock
    private SongRepository songRepository;

    @InjectMocks
    private SongServiceImp songService;

    @Test
    void getAll_shouldReturnSongsWithTheirIds() {
        Song ocean = mockSong(
                3L, "Ocean", "Artist B", Genre.POP,
                "https://example.com/ocean.mp3");
        Song sunrise = mockSong(
                1L, "Sunrise", "Artist A", Genre.ROCK,
                "https://example.com/sunrise.mp3");

        when(songRepository.findAll()).thenReturn(List.of(ocean, sunrise));

        List<SongResponse> result = songService.getAll();

        assertThat(result).containsExactly(
                new SongResponse(
                        3L, "Ocean", "Artist B", Genre.POP,
                        "https://example.com/ocean.mp3"),
                new SongResponse(
                        1L, "Sunrise", "Artist A", Genre.ROCK,
                        "https://example.com/sunrise.mp3")
        );
    }

    @Test
    void getAll_shouldReturnEmptyList_whenNoSongs() {
        when(songRepository.findAll()).thenReturn(List.of());

        List<SongResponse> result = songService.getAll();

        assertThat(result).isEmpty();
    }

    private Song mockSong(Long id, String title, String artist,
                          Genre genre, String audioUrl) {
        Song song = mock(Song.class);
        when(song.getId()).thenReturn(id);
        when(song.getTitle()).thenReturn(title);
        when(song.getArtist()).thenReturn(artist);
        when(song.getGenre()).thenReturn(genre);
        when(song.getAudioUrl()).thenReturn(audioUrl);
        return song;
    }
}