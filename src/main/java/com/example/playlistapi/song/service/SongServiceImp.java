package com.example.playlistapi.song.service;

import com.example.playlistapi.song.dto.SongResponse;
import com.example.playlistapi.song.persistence.entity.Song;
import com.example.playlistapi.song.persistence.repo.SongRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SongServiceImp implements SongService {
    private final SongRepository songRepository;


    public SongServiceImp(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    private SongResponse toResponse(Song song) {
        return new SongResponse(
                song.getId(),
                song.getTitle(),
                song.getArtist(),
                song.getGenre(),
                song.getAudioUrl()

        );
    }
    @Override
    public List<SongResponse> getAll() {
        return songRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }


}
