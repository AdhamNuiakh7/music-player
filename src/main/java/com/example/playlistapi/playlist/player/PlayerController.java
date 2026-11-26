package com.example.playlistapi.playlist.player;

import com.example.playlistapi.playlist.player.PlayerService.PlayerState;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/player")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    public PlayerState getState() {
        return playerService.getState();
    }

    @PostMapping("/play/{playlistId}")
    public PlayerState play(@PathVariable Long playlistId) {
        return playerService.play(playlistId);
    }

    @PostMapping("/pause")
    public PlayerState pause() {
        return playerService.pause();
    }

    @PostMapping("/resume")
    public PlayerState resume() {
        return playerService.resume();
    }

    @PostMapping("/next")
    public PlayerState next() {
        return playerService.next();
    }

    @PostMapping("/stop")
    public PlayerState stop() {
        return playerService.stop();
    }
}