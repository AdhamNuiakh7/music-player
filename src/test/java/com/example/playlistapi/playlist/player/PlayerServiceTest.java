package com.example.playlistapi.playlist.player;

import com.example.playlistapi.playlist.persistence.entity.Playlist;
import com.example.playlistapi.playlist.persistence.repo.PlaylistRepository;
import com.example.playlistapi.song.persistence.entity.Song;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.example.playlistapi.playlist.player.PlayerService.Status.PAUSED;
import static com.example.playlistapi.playlist.player.PlayerService.Status.PLAYING;
import static com.example.playlistapi.playlist.player.PlayerService.Status.STOPPED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlayerServiceTest {

    private static final Long PLAYLIST_ID = 10L;

    private final PlaylistRepository playlistRepository = mock(PlaylistRepository.class);
    private final PlayerService player = new PlayerService(playlistRepository);

    @Test
    void playStartsWithTheFirstSong() {
        givenPlaylistWithTwoSongs();

        var state = player.play(PLAYLIST_ID);

        assertEquals(PLAYING, state.status());
        assertEquals(PLAYLIST_ID, state.playlistId());
        assertEquals(0, state.currentIndex());
        assertEquals(2, state.queueSize());
        assertEquals(Long.valueOf(3L), state.currentSong().id());
    }

    @Test
    void pauseKeepsTheCurrentSong() {
        givenPlaylistWithTwoSongs();
        var playing = player.play(PLAYLIST_ID);

        var paused = player.pause();

        assertEquals(PAUSED, paused.status());
        assertEquals(playing.currentSong(), paused.currentSong());
        assertEquals(playing.currentIndex(), paused.currentIndex());
    }

    @Test
    void resumeContinuesFromTheSameSong() {
        givenPlaylistWithTwoSongs();
        player.play(PLAYLIST_ID);
        player.next();
        var paused = player.pause();

        var resumed = player.resume();

        assertEquals(PLAYING, resumed.status());
        assertEquals(paused.currentSong(), resumed.currentSong());
        assertEquals(1, resumed.currentIndex());
    }

    @Test
    void nextAdvancesAndStopsAtTheEndOfTheQueue() {
        givenPlaylistWithTwoSongs();
        player.play(PLAYLIST_ID);

        var next = player.next();

        assertEquals(PLAYING, next.status());
        assertEquals(1, next.currentIndex());
        assertEquals(Long.valueOf(1L), next.currentSong().id());

        var finished = player.next();

        assertEquals(STOPPED, finished.status());
        assertNull(finished.currentSong());
    }

    @Test
    void stopClearsThePlaybackQueue() {
        givenPlaylistWithTwoSongs();
        player.play(PLAYLIST_ID);

        var state = player.stop();

        assertEquals(STOPPED, state.status());
        assertEquals(-1, state.currentIndex());
        assertEquals(0, state.queueSize());
        assertNull(state.playlistId());
        assertNull(state.currentSong());
    }

    @Test
    void getStateReturnsTheLatestPlaybackState() {
        assertEquals(STOPPED, player.getState().status());

        givenPlaylistWithTwoSongs();
        var playing = player.play(PLAYLIST_ID);
        assertEquals(playing, player.getState());

        var paused = player.pause();
        assertEquals(paused, player.getState());
    }

    private void givenPlaylistWithTwoSongs() {
        Song first = mock(Song.class);
        when(first.getId()).thenReturn(3L);

        Song second = mock(Song.class);
        when(second.getId()).thenReturn(1L);

        Playlist playlist = mock(Playlist.class);
        when(playlist.getSongs()).thenReturn(List.of(first, second));
        when(playlistRepository.findById(PLAYLIST_ID))
                .thenReturn(Optional.of(playlist));
    }
}