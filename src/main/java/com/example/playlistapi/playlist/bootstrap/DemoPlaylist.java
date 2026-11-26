package com.example.playlistapi.playlist.bootstrap;

import java.util.List;

import com.example.playlistapi.playlist.dto.CreatePlaylistRequest;
import com.example.playlistapi.playlist.service.PlaylistServiceImp;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoPlaylist implements CommandLineRunner {

    private final PlaylistServiceImp playlistService;

    public DemoPlaylist(PlaylistServiceImp playlistService) {
        this.playlistService = playlistService;
    }

    @Override
    public void run(String... args) {
        playlistService.create(new CreatePlaylistRequest(
                "Sport",
                "Playlist de démonstration",
                List.of(3L, 1L, 2L, 4L)
        ));
    }
}