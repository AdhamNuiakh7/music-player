package com.example.playlistapi.playlist.controller;

import com.example.playlistapi.playlist.dto.*;
import com.example.playlistapi.playlist.service.PlaylistService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import com.example.playlistapi.playlist.service.RecommendationService;
import com.example.playlistapi.song.dto.SongResponse;

import com.example.playlistapi.playlist.service.PlaylistExportService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/playlists")
public class PlaylistController {

    private final PlaylistService playlistService;

    private final RecommendationService recommendationService;

    private final PlaylistExportService playlistExportService;

    public PlaylistController(PlaylistService playlistService,
                              RecommendationService recommendationService,
                              PlaylistExportService playlistExportService) {
        this.playlistService = playlistService;
        this.recommendationService = recommendationService;
        this.playlistExportService = playlistExportService;
    }
    

    @GetMapping("/{id}")
    public PlaylistResponse getById(@PathVariable("id") Long id) {
        return playlistService.getById(id);
    }

    @GetMapping("")
    public List<PlaylistResponse> getAll() {
        return playlistService.getAll();
    }

    @PostMapping("")
    @ResponseStatus(HttpStatus.CREATED)
    public PlaylistResponse create(@RequestBody CreatePlaylistRequest request) {
        return playlistService.create(request);
    }

    @PatchMapping("/{id}")
    public PlaylistResponse update(@PathVariable("id") Long id,
                                   @RequestBody UpdatePlaylistRequest request) {
        return playlistService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        playlistService.delete(id);
    }

    @PostMapping("/{id}/songs/{songId}")
    public PlaylistResponse addSong(@PathVariable("id") Long id,
                                    @PathVariable("songId") Long songId) {
        return playlistService.addSong(id, songId);
    }

    @DeleteMapping("/{id}/songs/positions/{position}")
    public PlaylistResponse removeSongAt(@PathVariable("id") Long id,
                                         @PathVariable("position") int position) {
        return playlistService.removeSong(id, position);
    }

    @PatchMapping("/{id}/songs/order")
    public PlaylistResponse moveSong(@PathVariable("id") Long id,
                                     @RequestBody MoveSongRequest request) {
        return playlistService.moveSong(id, request);
    }

    @PostMapping("/{id}/shuffle")
    public PlaylistResponse shuffle(@PathVariable("id") Long id,
                                    @RequestParam("strategy") String strategy) {
        return playlistService.shuffle(id, strategy);
    }

    @GetMapping("/{id}/recommendations")
    public List<SongResponse> recommend(@PathVariable("id") Long id) {
        return recommendationService.recommend(id);
    }


    @GetMapping("/{id}/export")
    public ResponseEntity<Object> export(@PathVariable("id") Long id,
                                         @RequestParam("format") String format) {
        ExportResult result = playlistExportService.export(id, format);

        String disposition = ContentDisposition.attachment()
                .filename(result.filename())
                .build()
                .toString();

        return ResponseEntity.ok()
                .contentType(result.contentType())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                .body(result.body());
    }

}