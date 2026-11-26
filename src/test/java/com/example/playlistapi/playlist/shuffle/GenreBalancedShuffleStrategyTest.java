package com.example.playlistapi.playlist.shuffle;

import java.util.List;

import com.example.playlistapi.song.persistence.entity.Song;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GenreBalancedShuffleStrategyTest {

    @Test
    void shuffle_shouldTakeOneSongPerGenreInTurn() {
        Song ocean = songByGenre("POP");
        Song sunrise = songByGenre("ROCK");
        Song nightDrive = songByGenre("ROCK");
        Song blueSky = songByGenre("INDIE");

        List<Song> shuffled = new GenreBalancedShuffleStrategy()
                .shuffle(List.of(ocean, sunrise, nightDrive, blueSky));

        assertThat(shuffled).containsExactly(ocean, sunrise, blueSky, nightDrive);
    }

    private Song songByGenre(String genre) {
        Song song = mock(Song.class);
        when(song.getGenre()).thenReturn(genre);
        return song;
    }
}