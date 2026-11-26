package com.example.playlistapi.playlist.shuffle;

import java.util.ArrayList;
import java.util.List;

import com.example.playlistapi.song.persistence.entity.Song;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class RandomShuffleStrategyTest {

    @Test
    void shuffle_shouldKeepAllOccurrencesAndLeaveOriginalOrderUnchanged() {
        Song first = mock(Song.class);
        Song second = mock(Song.class);
        Song third = mock(Song.class);

        List<Song> original = new ArrayList<>(List.of(first, second, first, third));

        List<Song> shuffled = new RandomShuffleStrategy().shuffle(original);

        assertThat(shuffled)
                .isNotSameAs(original)
                .containsExactlyInAnyOrder(first, second, first, third);
        assertThat(original).containsExactly(first, second, first, third);
    }
}