package com.example.playlistapi.playlist.player;

import com.example.playlistapi.playlist.persistence.repo.PlaylistRepository;
import com.example.playlistapi.song.dto.SongResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PlayerService {

    private final PlaylistRepository playlistRepository;

    private Long playlistId;
    private List<SongResponse> queue = List.of();
    private int currentIndex = -1;
    private Status status = Status.STOPPED;

    public PlayerService(PlaylistRepository playlistRepository) {
        this.playlistRepository = playlistRepository;
    }

    @Transactional(readOnly = true)
    public synchronized PlayerState play(Long playlistId) {
        var playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Playlist introuvable"));

        List<SongResponse> songs = playlist.getSongs().stream()
                .map(song -> new SongResponse(
                        song.getId(),
                        song.getTitle(),
                        song.getArtist(),
                        song.getGenre(),
                        song.getAudioUrl()))
                .toList();

        if (songs.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "La playlist est vide");
        }

        this.playlistId = playlistId;
        this.queue = songs;
        this.currentIndex = 0;
        this.status = Status.PLAYING;

        return snapshot();
    }

    public synchronized PlayerState pause() {
        requireStatus(Status.PLAYING, "Aucune lecture en cours");
        status = Status.PAUSED;
        return snapshot();
    }

    public synchronized PlayerState resume() {
        requireStatus(Status.PAUSED, "La lecture n'est pas en pause");
        status = Status.PLAYING;
        return snapshot();
    }

    public synchronized PlayerState next() {
        if (status == Status.STOPPED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Aucune playlist en cours de lecture");
        }

        if (currentIndex + 1 >= queue.size()) {
            return stop();
        }

        currentIndex++;
        return snapshot();
    }

    public synchronized PlayerState stop() {
        playlistId = null;
        queue = List.of();
        currentIndex = -1;
        status = Status.STOPPED;
        return snapshot();
    }

    public synchronized PlayerState getState() {
        return snapshot();
    }

    private void requireStatus(Status expected, String message) {
        if (status != expected) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, message);
        }
    }

    private PlayerState snapshot() {
        SongResponse currentSong = currentIndex >= 0 ? queue.get(currentIndex) : null;
        return new PlayerState(playlistId, status, currentIndex, queue.size(), currentSong);
    }

    public enum Status {
        PLAYING, PAUSED, STOPPED
    }

    public record PlayerState(
            Long playlistId,
            Status status,
            int currentIndex,
            int queueSize,
            SongResponse currentSong
    ) {}
}