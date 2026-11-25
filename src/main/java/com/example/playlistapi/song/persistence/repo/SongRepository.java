package com.example.playlistapi.song.persistence.repo;

import com.example.playlistapi.song.persistence.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SongRepository extends JpaRepository<Song,Long>{

}
