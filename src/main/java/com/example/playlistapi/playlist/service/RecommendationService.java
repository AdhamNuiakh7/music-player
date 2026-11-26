package com.example.playlistapi.playlist.service;

import java.util.List;

import com.example.playlistapi.song.dto.SongResponse;

public interface RecommendationService {

    List<SongResponse> recommend(Long playlistId);
}