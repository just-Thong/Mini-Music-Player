package com.example.player.dao;

import com.example.player.model.Playlist;
import com.example.player.model.Song;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Playlist entities.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public interface PlaylistDao {
    
    /**
     * Inserts a new playlist.
     * 
     * @param playlist the playlist to insert
     * @return the inserted playlist with generated ID
     */
    Playlist insert(Playlist playlist);
    
    /**
     * Updates an existing playlist.
     * 
     * @param playlist the playlist to update
     * @return true if updated successfully
     */
    boolean update(Playlist playlist);
    
    /**
     * Deletes a playlist by ID.
     * 
     * @param id the playlist ID
     * @return true if deleted successfully
     */
    boolean delete(int id);
    
    /**
     * Finds a playlist by ID.
     * 
     * @param id the playlist ID
     * @return an Optional containing the playlist, or empty if not found
     */
    Optional<Playlist> findById(int id);
    
    /**
     * Retrieves all playlists.
     * 
     * @return list of all playlists
     */
    List<Playlist> findAll();
    
    /**
     * Adds a song to a playlist.
     * 
     * @param playlistId the playlist ID
     * @param songId the song ID
     * @param position the position in the playlist
     * @return true if added successfully
     */
    boolean addSong(int playlistId, int songId, int position);
    
    /**
     * Removes a song from a playlist.
     * 
     * @param playlistId the playlist ID
     * @param songId the song ID
     * @return true if removed successfully
     */
    boolean removeSong(int playlistId, int songId);
    
    /**
     * Retrieves songs in a playlist.
     * 
     * @param playlistId the playlist ID
     * @return list of songs in the playlist
     */
    List<Song> getSongs(int playlistId);
    
    /**
     * Reorders songs in a playlist.
     * 
     * @param playlistId the playlist ID
     * @param songId the song ID
     * @param newPosition the new position
     * @return true if reordered successfully
     */
    boolean reorderSong(int playlistId, int songId, int newPosition);
}

