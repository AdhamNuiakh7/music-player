package com.example.playlistapi.playlist.export;

import java.util.List;

import com.example.playlistapi.playlist.persistence.entity.Playlist;
import com.example.playlistapi.song.dto.SongResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
public class JsonPlaylistExporter implements PlaylistExporter {

    @Override
    public String format() {
        return "json";
    }

    @Override
    public MediaType contentType() {
        return MediaType.APPLICATION_JSON;
    }

    @Override
    public JsonPlaylist export(Playlist playlist) {
        List<SongResponse> songs = playlist.getSongs().stream()
                .map(song -> new SongResponse(
                        song.getId(),
                        song.getTitle(),
                        song.getArtist(),
                        song.getGenre(),
                        song.getAudioUrl()))
                .toList();

        return new JsonPlaylist(
                playlist.getId(), playlist.getName(), playlist.getDescription(), songs);
    }

    public record JsonPlaylist(
            Long id, String name, String description, List<SongResponse> songs
    ) {
    }
}