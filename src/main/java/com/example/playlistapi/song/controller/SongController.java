package com.example.playlistapi.song.controller;

import java.util.List;

import com.example.playlistapi.song.dto.SongResponse;
import com.example.playlistapi.song.service.SongService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SongController {

    private final SongService songservice;

    public SongController(SongService songservice) {
        this.songservice = songservice;
    }


    @GetMapping("/songs")
    public List<SongResponse> getSongs() {
        return songservice.getAll();
    }
}