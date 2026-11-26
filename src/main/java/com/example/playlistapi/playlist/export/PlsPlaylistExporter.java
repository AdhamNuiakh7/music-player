package com.example.playlistapi.playlist.export;

import com.example.playlistapi.playlist.persistence.entity.Playlist;
import com.example.playlistapi.song.persistence.entity.Song;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
public class PlsPlaylistExporter implements PlaylistExporter {

    @Override
    public String format() {
        return "pls";
    }

    @Override
    public MediaType contentType() {
        return MediaType.parseMediaType("audio/x-scpls;charset=UTF-8");
    }

    @Override
    public String export(Playlist playlist) {
        StringBuilder content = new StringBuilder("[playlist]\n");
        int number = 1;

        for (Song song : playlist.getSongs()) {
            content.append("File").append(number).append('=')
                    .append(song.getAudioUrl()).append('\n');
            number++;
        }

        return content.append("NumberOfEntries=").append(number - 1).append('\n')
                .append("Version=2\n")
                .toString();
    }
}