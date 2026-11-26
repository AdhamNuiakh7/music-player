package com.example.playlistapi.playlist.persistence.entity;

import java.util.ArrayList;
import java.util.List;

import com.example.playlistapi.song.persistence.entity.Song;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderColumn;

@Entity
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    @ManyToMany
    @OrderColumn(name = "song_position")
    private List<Song> songs = new ArrayList<>();

    protected Playlist() {

    }

    public Playlist(String name, String description, List<Song> songs) {
        this.name = name;
        this.description = description;
        this.songs.addAll(songs);
    }
    public List<Song> getSongs() {
        return songs;
    }
    public void rename(String name) {
        this.name = name;
    }

    public void changeDescription(String description) {
        this.description = description;
    }

    public void addSong(Song song) {
        songs.add(song);
    }

    public void removeSong(int position) {
        songs.remove(position);
    }

    public void moveSong(int fromPosition, int toPosition) {
        Song song = songs.remove(fromPosition);
        songs.add(toPosition, song);
    }

    public void replaceSongOrder(List<Song> orderedSongs) {
        songs.clear();
        songs.addAll(orderedSongs);
    }



    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}