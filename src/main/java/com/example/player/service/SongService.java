package com.example.player.service;

import com.example.player.dao.SongDao;
import com.example.player.dao.impl.SongDaoImpl;
import com.example.player.model.Song;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Song business logic.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class SongService {
    
    private final SongDao songDao;
    
    public SongService() {
        this.songDao = new SongDaoImpl();
    }
    
    /**
     * Adds a new song to the library.
     * 
     * @param song the song to add
     * @return the added song with ID, or null if failed
     */
    public Song addSong(Song song) {
        // Check if song already exists by path
        Optional<Song> existing = songDao.findByPath(song.getPath());
        if (existing.isPresent()) {
            return existing.get();
        }
        return songDao.insert(song);
    }
    
    /**
     * Updates a song.
     * 
     * @param song the song to update
     * @return true if successful
     */
    public boolean updateSong(Song song) {
        return songDao.update(song);
    }
    
    /**
     * Deletes a song.
     * 
     * @param id the song ID
     * @return true if successful
     */
    public boolean deleteSong(int id) {
        return songDao.delete(id);
    }
    
    /**
     * Gets a song by ID.
     * 
     * @param id the song ID
     * @return the song, or empty if not found
     */
    public Optional<Song> getSongById(int id) {
        return songDao.findById(id);
    }
    
    /**
     * Gets all songs.
     * 
     * @return list of all songs
     */
    public List<Song> getAllSongs() {
        return songDao.findAll();
    }
    
    /**
     * Searches songs by query.
     * 
     * @param query the search query
     * @return list of matching songs
     */
    public List<Song> searchSongs(String query) {
        if (query == null || query.isBlank()) {
            return getAllSongs();
        }
        return songDao.search(query);
    }
    
    /**
     * Gets all liked songs.
     * 
     * @return list of liked songs
     */
    public List<Song> getLikedSongs() {
        return songDao.findLiked();
    }
    
    /**
     * Gets recently added songs.
     * 
     * @param limit the maximum number of songs
     * @return list of recently added songs
     */
    public List<Song> getRecentlyAdded(int limit) {
        return songDao.findRecentlyAdded(limit);
    }
    
    /**
     * Gets most played songs.
     * 
     * @param limit the maximum number of songs
     * @return list of most played songs
     */
    public List<Song> getMostPlayed(int limit) {
        return songDao.findMostPlayed(limit);
    }
    
    /**
     * Increments the play count for a song.
     * 
     * @param songId the song ID
     */
    public void incrementPlayCount(int songId) {
        songDao.incrementPlayCount(songId);
    }
    
    /**
     * Toggles the liked status of a song.
     * 
     * @param songId the song ID
     * @param liked the new liked status
     */
    public void setLiked(int songId, boolean liked) {
        songDao.setLiked(songId, liked);
    }
    
    /**
     * Toggles the liked status of a song.
     * 
     * @param song the song
     */
    public void toggleLike(Song song) {
        boolean newLiked = !song.isLiked();
        songDao.setLiked(song.getId(), newLiked);
        song.setLiked(newLiked);
    }
}

