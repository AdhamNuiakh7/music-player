package com.example.playlistapi.playlist.service;

import java.util.List;

import com.example.playlistapi.playlist.dto.CreatePlaylistRequest;
import com.example.playlistapi.playlist.dto.MoveSongRequest;
import com.example.playlistapi.playlist.dto.PlaylistResponse;
import com.example.playlistapi.playlist.dto.UpdatePlaylistRequest;

public interface PlaylistService {

    PlaylistResponse create(CreatePlaylistRequest request);

    List<PlaylistResponse> getAll();

    PlaylistResponse getById(Long id);

    PlaylistResponse update(Long id, UpdatePlaylistRequest request);

    void delete(Long id);

    PlaylistResponse addSong(Long playlistId, Long songId);

    PlaylistResponse removeSong(Long playlistId, int position);

    PlaylistResponse moveSong(Long playlistId, MoveSongRequest request);

    PlaylistResponse shuffle(Long playlistId, String strategyName);




}
