package com.example.playlistapi.playlist.shuffle;

import java.util.List;

import com.example.playlistapi.song.persistence.entity.Song;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SmartShuffleStrategyTest {

    @Test
    void shuffle_shouldSeparateSongsByTheSameArtist() {
        Song ocean = songByArtist("Artist B");
        Song sunrise = songByArtist("Artist A");
        Song nightDrive = songByArtist("Artist A");
        Song blueSky = songByArtist("Artist C");

        List<Song> shuffled = new SmartShuffleStrategy()
                .shuffle(List.of(ocean, sunrise, nightDrive, blueSky));

        assertThat(shuffled)
                .containsExactlyInAnyOrder(ocean, sunrise, nightDrive, blueSky);

        int distance = Math.abs(shuffled.indexOf(sunrise) - shuffled.indexOf(nightDrive));
        assertThat(distance).isGreaterThan(1);
    }

    private Song songByArtist(String artist) {
        Song song = mock(Song.class);
        when(song.getArtist()).thenReturn(artist);
        return song;
    }
}