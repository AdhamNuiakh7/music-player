package com.example.playlistapi.playlist.controller;

import com.example.playlistapi.playlist.service.PlaylistServiceImp;
import com.example.playlistapi.playlist.dto.CreatePlaylistRequest;
import com.example.playlistapi.playlist.dto.MoveSongRequest;
import com.example.playlistapi.playlist.dto.PlaylistResponse;
import com.example.playlistapi.playlist.dto.UpdatePlaylistRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class PlaylistController {

    private final PlaylistServiceImp playlistService;

    public PlaylistController(PlaylistServiceImp playlistService) {
        this.playlistService = playlistService;
    }

    @GetMapping("/playlists/{id}")
    public PlaylistResponse getById(@PathVariable("id") Long id) {
        return playlistService.getById(id);
    }

    @GetMapping("/playlists")
    public List<PlaylistResponse> getAll() {
        return playlistService.getAll();
    }

    @PostMapping("/playlists")
    @ResponseStatus(HttpStatus.CREATED)
    public PlaylistResponse create(@RequestBody CreatePlaylistRequest request) {
        return playlistService.create(request);
    }

    @PatchMapping("/playlists/{id}")
    public PlaylistResponse update(@PathVariable("id") Long id,
                                   @RequestBody UpdatePlaylistRequest request) {
        return playlistService.update(id, request);
    }

    @DeleteMapping("/playlists/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        playlistService.delete(id);
    }

    @PostMapping("/playlists/{id}/songs/{songId}")
    public PlaylistResponse addSong(@PathVariable("id") Long id,
                                    @PathVariable("songId") Long songId) {
        return playlistService.addSong(id, songId);
    }

    @DeleteMapping("/playlists/{id}/songs/positions/{position}")
    public PlaylistResponse removeSongAt(@PathVariable("id") Long id,
                                         @PathVariable("position") int position) {
        return playlistService.removeSong(id, position);
    }

    @PatchMapping("/playlists/{id}/songs/order")
    public PlaylistResponse moveSong(@PathVariable("id") Long id,
                                     @RequestBody MoveSongRequest request) {
        return playlistService.moveSong(id, request);
    }

    @PostMapping("/playlists/{id}/shuffle")
    public PlaylistResponse shuffle(@PathVariable("id") Long id,
                                    @RequestParam("strategy") String strategy) {
        return playlistService.shuffle(id, strategy);
    }

}