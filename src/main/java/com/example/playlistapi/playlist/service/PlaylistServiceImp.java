package com.example.playlistapi.playlist.service;

import java.util.ArrayList;
import java.util.List;

import com.example.playlistapi.playlist.persistence.entity.Playlist;
import com.example.playlistapi.playlist.persistence.repo.PlaylistRepository;
import com.example.playlistapi.playlist.dto.CreatePlaylistRequest;
import com.example.playlistapi.playlist.dto.PlaylistResponse;
import com.example.playlistapi.playlist.dto.UpdatePlaylistRequest;
import com.example.playlistapi.song.persistence.entity.Song;
import com.example.playlistapi.song.persistence.repo.SongRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.playlistapi.playlist.dto.MoveSongRequest;
import com.example.playlistapi.playlist.shuffle.ShuffleStrategy;


@Service
public class PlaylistServiceImp implements PlaylistService{

    private final PlaylistRepository playlistRepository;
    private final SongRepository songRepository;
    private final List<ShuffleStrategy> shuffleStrategies ;

    public PlaylistServiceImp(PlaylistRepository playlistRepository,
                              SongRepository songRepository,
                              List<ShuffleStrategy> shuffleStrategies) {
        this.playlistRepository = playlistRepository;
        this.songRepository = songRepository;
        this.shuffleStrategies = shuffleStrategies;
    }

    @Transactional
    public PlaylistResponse create(CreatePlaylistRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Le nom de la playlist est obligatoire");
        }

        List<Long> songIds = request.songIds() == null ? List.of() : request.songIds();
        List<Song> songs = new ArrayList<>();

        for (Long songId : songIds) {
            if (songId == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Un identifiant de morceau est manquant");
            }

            Song song = songRepository.findById(songId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Morceau inconnu : " + songId));

            songs.add(song);
        }

        Playlist playlist = playlistRepository.save(
                new Playlist(request.name().strip(), request.description(), songs));

        return new PlaylistResponse(
                playlist.getId(),
                playlist.getName(),
                playlist.getDescription(),
                songs.stream().map(Song::getId).toList());
    }

    @Transactional(readOnly = true)
    public List<PlaylistResponse> getAll() {
        return playlistRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PlaylistResponse getById(Long id) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Playlist introuvable"));

        return toResponse(playlist);
    }

    private PlaylistResponse toResponse(Playlist playlist) {
        return new PlaylistResponse(
                playlist.getId(),
                playlist.getName(),
                playlist.getDescription(),
                playlist.getSongs().stream().map(Song::getId).toList());
    }

    @Transactional
    public PlaylistResponse update(Long id, UpdatePlaylistRequest request) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Playlist introuvable"));

        if (request.name() != null) {
            if (request.name().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Le nom de la playlist est obligatoire");
            }
            playlist.rename(request.name().strip());
        }

        if (request.description() != null) {
            playlist.changeDescription(request.description());
        }

        return toResponse(playlist);
    }

    @Transactional
    public void delete(Long id) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Playlist introuvable"));

        playlistRepository.delete(playlist);
    }
    @Transactional
    public PlaylistResponse addSong(Long playlistId, Long songId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Playlist introuvable"));

        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Morceau introuvable"));

        playlist.addSong(song);
        return toResponse(playlist);
    }

    @Transactional
    public PlaylistResponse removeSong(Long playlistId, int position) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Playlist introuvable"));

        if (position < 0 || position >= playlist.getSongs().size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Position de morceau invalide");
        }

        playlist.removeSong(position);
        return toResponse(playlist);
    }

    @Transactional
    public PlaylistResponse moveSong(Long playlistId, MoveSongRequest request) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Playlist introuvable"));

        Integer from = request.fromPosition();
        Integer to = request.toPosition();
        int size = playlist.getSongs().size();

        if (from == null || to == null || from < 0 || from >= size || to < 0 || to >= size) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Les deux positions doivent être valides");
        }

        playlist.moveSong(from, to);
        return toResponse(playlist);
    }
    @Override
    @Transactional
    public PlaylistResponse shuffle(Long playlistId, String strategyName) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Playlist introuvable"));

        ShuffleStrategy strategy = shuffleStrategies.stream()
                .filter(candidate -> candidate.name().equals(strategyName))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Stratégie inconnue : " + strategyName));

        List<Song> shuffledSongs = strategy.shuffle(playlist.getSongs());
        playlist.replaceSongOrder(shuffledSongs);

        return toResponse(playlist);
    }
}