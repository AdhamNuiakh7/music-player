package com.example.playlistapi.playlist.export;

import com.example.playlistapi.playlist.persistence.entity.Playlist;
import org.springframework.http.MediaType;

public interface PlaylistExporter {

    String format();

    MediaType contentType();

    Object export(Playlist playlist);
}