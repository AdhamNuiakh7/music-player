package com.example.playlistapi.playlist.service;

import java.util.List;
import java.util.Optional;

import com.example.playlistapi.playlist.dto.CreatePlaylistRequest;
import com.example.playlistapi.playlist.dto.MoveSongRequest;
import com.example.playlistapi.playlist.dto.PlaylistResponse;
import com.example.playlistapi.playlist.persistence.entity.Playlist;
import com.example.playlistapi.playlist.persistence.repo.PlaylistRepository;
import com.example.playlistapi.song.persistence.entity.Song;
import com.example.playlistapi.song.persistence.repo.SongRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlaylistServiceImpTest {

    @Mock
    private PlaylistRepository playlistRepository;

    @Mock
    private SongRepository songRepository;

    @InjectMocks
    private PlaylistServiceImp playlistService;

    @Test
    void create_shouldKeepRequestedSongOrder() {
        Song thirdSong = songWithId(3L);
        Song firstSong = songWithId(1L);
        when(songRepository.findById(3L)).thenReturn(Optional.of(thirdSong));
        when(songRepository.findById(1L)).thenReturn(Optional.of(firstSong));
        when(playlistRepository.save(any(Playlist.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PlaylistResponse result = playlistService.create(
                new CreatePlaylistRequest("  Sport  ", "Pour courir", List.of(3L, 1L)));

        assertThat(result.name()).isEqualTo("Sport");
        assertThat(result.songIds()).containsExactly(3L, 1L);
    }

    @Test
    void create_shouldRejectUnknownSongBeforeSaving() {
        when(songRepository.findById(99L)).thenReturn(Optional.empty());

        assertStatus(HttpStatus.BAD_REQUEST, () -> playlistService.create(
                new CreatePlaylistRequest("Sport", null, List.of(99L))));

        verifyNoInteractions(playlistRepository);
    }

    @Test
    void getById_shouldReturnNotFoundForUnknownPlaylist() {
        when(playlistRepository.findById(99L)).thenReturn(Optional.empty());

        assertStatus(HttpStatus.NOT_FOUND, () -> playlistService.getById(99L));
    }

    @Test
    void addSong_shouldAppendSong() {
        givenPlaylistWith(songWithId(3L));
        Song songToAdd = songWithId(1L);
        when(songRepository.findById(1L)).thenReturn(Optional.of(songToAdd));

        PlaylistResponse result = playlistService.addSong(1L, 1L);

        assertThat(result.songIds()).containsExactly(3L, 1L);
    }

    @Test
    void removeSong_shouldRemoveOnlyTheRequestedOccurrence() {
        Song repeatedSong = songWithId(3L);
        givenPlaylistWith(repeatedSong, songWithId(1L), repeatedSong);

        PlaylistResponse result = playlistService.removeSong(1L, 2);

        assertThat(result.songIds()).containsExactly(3L, 1L);
    }

    @Test
    void moveSong_shouldPutSongAtItsFinalPosition() {
        givenPlaylistWith(songWithId(3L), songWithId(1L), songWithId(2L));

        PlaylistResponse result = playlistService.moveSong(
                1L, new MoveSongRequest(2, 0));

        assertThat(result.songIds()).containsExactly(2L, 3L, 1L);
    }

    @Test
    void moveSong_shouldRejectPositionOutsidePlaylist() {
        givenPlaylistWith(mock(Song.class));

        assertStatus(HttpStatus.BAD_REQUEST, () -> playlistService.moveSong(
                1L, new MoveSongRequest(0, 1)));
    }

    private void givenPlaylistWith(Song... songs) {
        Playlist playlist = new Playlist("Sport", null, List.of(songs));
        when(playlistRepository.findById(1L)).thenReturn(Optional.of(playlist));
    }

    private Song songWithId(long id) {
        Song song = mock(Song.class);
        when(song.getId()).thenReturn(id);
        return song;
    }

    private void assertStatus(HttpStatus expected, Runnable action) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode())
                                .isEqualTo(expected));
    }
}