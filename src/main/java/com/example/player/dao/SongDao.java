package com.example.player.dao;

import com.example.player.model.Song;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Song entities.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public interface SongDao {
    
    /**
     * Inserts a new song into the database.
     * 
     * @param song the song to insert
     * @return the inserted song with generated ID
     */
    Song insert(Song song);
    
    /**
     * Updates an existing song.
     * 
     * @param song the song to update
     * @return true if updated successfully
     */
    boolean update(Song song);
    
    /**
     * Deletes a song by ID.
     * 
     * @param id the song ID
     * @return true if deleted successfully
     */
    boolean delete(int id);
    
    /**
     * Finds a song by ID.
     * 
     * @param id the song ID
     * @return an Optional containing the song, or empty if not found
     */
    Optional<Song> findById(int id);
    
    /**
     * Finds a song by file path.
     * 
     * @param path the file path
     * @return an Optional containing the song, or empty if not found
     */
    Optional<Song> findByPath(String path);
    
    /**
     * Retrieves all songs.
     * 
     * @return list of all songs
     */
    List<Song> findAll();
    
    /**
     * Searches songs by title, artist, or album.
     * 
     * @param query the search query
     * @return list of matching songs
     */
    List<Song> search(String query);
    
    /**
     * Retrieves all liked songs.
     * 
     * @return list of liked songs
     */
    List<Song> findLiked();
    
    /**
     * Retrieves recently added songs.
     * 
     * @param limit the maximum number of songs to retrieve
     * @return list of recently added songs
     */
    List<Song> findRecentlyAdded(int limit);
    
    /**
     * Retrieves most played songs.
     * 
     * @param limit the maximum number of songs to retrieve
     * @return list of most played songs
     */
    List<Song> findMostPlayed(int limit);
    
    /**
     * Increments the play count for a song.
     * 
     * @param id the song ID
     */
    void incrementPlayCount(int id);
    
    /**
     * Toggles the liked status of a song.
     * 
     * @param id the song ID
     * @param liked the new liked status
     */
    void setLiked(int id, boolean liked);
}

