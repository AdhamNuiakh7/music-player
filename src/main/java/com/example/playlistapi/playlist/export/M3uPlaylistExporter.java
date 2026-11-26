package com.example.playlistapi.playlist.export;

import com.example.playlistapi.playlist.persistence.entity.Playlist;
import com.example.playlistapi.song.persistence.entity.Song;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
public class M3uPlaylistExporter implements PlaylistExporter {

    @Override
    public String format() {
        return "m3u";
    }

    @Override
    public MediaType contentType() {
        return MediaType.parseMediaType("audio/x-mpegurl;charset=UTF-8");
    }

    @Override
    public String export(Playlist playlist) {
        StringBuilder content = new StringBuilder("#EXTM3U\n");

        for (Song song : playlist.getSongs()) {
            content.append(song.getAudioUrl()).append('\n');
        }

        return content.toString();
    }
}