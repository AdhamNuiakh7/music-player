package com.example.playlistapi.playlist.service;

import java.util.List;
import java.util.Optional;
import com.example.playlistapi.playlist.persistence.entity.Playlist;
import com.example.playlistapi.playlist.persistence.repo.PlaylistRepository;
import com.example.playlistapi.song.persistence.entity.Genre;
import com.example.playlistapi.song.persistence.entity.Song;
import com.example.playlistapi.song.persistence.repo.SongRepository;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class RecommendationServiceImpTest {
    @Test
    void ranksByWeightedGenreAndExcludesExistingSongs() {
        PlaylistRepository playlists = mock(PlaylistRepository.class);
        SongRepository songs = mock(SongRepository.class);
        Song rock = song(1L, Genre.ROCK);
        Song pop = song(2L, Genre.POP);
        Song candidateRock = song(3L, Genre.ROCK);
        Song candidateIndie = song(4L, Genre.INDIE);
        Song candidatePop = song(5L, Genre.POP);
        when(playlists.findById(1L)).thenReturn(Optional.of(
                new Playlist("Test", "", List.of(rock, rock, rock, rock, pop))));
        when(songs.findAll()).thenReturn(
                List.of(candidatePop, candidateIndie, rock, pop, candidateRock));
        var service = new RecommendationServiceImp(playlists, songs,
                new GenreSimilarityService());
        assertThat(service.recommend(1L)).extracting(response -> response.id())
                .containsExactly(3L, 4L, 5L);
    }

    @Test
    void emptyPlaylistHasNoRecommendations() {
        PlaylistRepository playlists = mock(PlaylistRepository.class);
        SongRepository songs = mock(SongRepository.class);
        when(playlists.findById(1L)).thenReturn(Optional.of(
                new Playlist("Empty", "", List.of())));
        var service = new RecommendationServiceImp(playlists, songs,
                new GenreSimilarityService());
        assertThat(service.recommend(1L)).isEmpty();
        verifyNoInteractions(songs);
    }

    @Test
    void coefficientsAreSymmetricAndHandleMissingGenres() {
        var service = new GenreSimilarityService();
        for (Genre a : Genre.values()) {
            assertThat(service.similarity(a, a)).isEqualTo(1.0);
            for (Genre b : Genre.values()) {
                assertThat(service.similarity(a, b)).isEqualTo(service.similarity(b, a));
            }
        }
        assertThat(service.similarity(Genre.ROCK, Genre.INDIE)).isEqualTo(0.8);
        assertThat(service.similarity(null, Genre.ROCK)).isZero();
    }

    private Song song(Long id, Genre genre) {
        Song song = mock(Song.class);
        when(song.getId()).thenReturn(id);
        when(song.getGenre()).thenReturn(genre);
        return song;
    }
}
