package com.example.playlistapi.song.service;

import com.example.playlistapi.playlist.dto.PlaylistResponse;
import com.example.playlistapi.song.dto.SongResponse;

import java.util.List;

public interface SongService {

    List<SongResponse> getAll();

}
