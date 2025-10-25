package com.example.player.service;

import com.example.player.dao.PlaylistDao;
import com.example.player.dao.impl.PlaylistDaoImpl;
import com.example.player.model.Playlist;
import com.example.player.model.Song;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Playlist business logic.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class PlaylistService {
    
    private final PlaylistDao playlistDao;
    
    public PlaylistService() {
        this.playlistDao = new PlaylistDaoImpl();
    }
    
    /**
     * Creates a new playlist.
     * 
     * @param name the playlist name
     * @return the created playlist, or null if failed
     */
    public Playlist createPlaylist(String name) {
        Playlist playlist = new Playlist(name);
        return playlistDao.insert(playlist);
    }
    
    /**
     * Updates a playlist.
     * 
     * @param playlist the playlist to update
     * @return true if successful
     */
    public boolean updatePlaylist(Playlist playlist) {
        return playlistDao.update(playlist);
    }
    
    /**
     * Deletes a playlist.
     * 
     * @param id the playlist ID
     * @return true if successful
     */
    public boolean deletePlaylist(int id) {
        // Don't allow deleting Favorites playlist
        if (id == 1) {
            return false;
        }
        return playlistDao.delete(id);
    }
    
    /**
     * Gets a playlist by ID.
     * 
     * @param id the playlist ID
     * @return the playlist, or empty if not found
     */
    public Optional<Playlist> getPlaylistById(int id) {
        return playlistDao.findById(id);
    }
    
    /**
     * Gets all playlists.
     * 
     * @return list of all playlists
     */
    public List<Playlist> getAllPlaylists() {
        return playlistDao.findAll();
    }
    
    /**
     * Adds a song to a playlist.
     * 
     * @param playlistId the playlist ID
     * @param song the song to add
     * @return true if successful
     */
    public boolean addSongToPlaylist(int playlistId, Song song) {
        List<Song> songs = playlistDao.getSongs(playlistId);
        int position = songs.size();
        return playlistDao.addSong(playlistId, song.getId(), position);
    }
    
    /**
     * Removes a song from a playlist.
     * 
     * @param playlistId the playlist ID
     * @param songId the song ID
     * @return true if successful
     */
    public boolean removeSongFromPlaylist(int playlistId, int songId) {
        return playlistDao.removeSong(playlistId, songId);
    }
    
    /**
     * Gets songs in a playlist.
     * 
     * @param playlistId the playlist ID
     * @return list of songs
     */
    public List<Song> getPlaylistSongs(int playlistId) {
        return playlistDao.getSongs(playlistId);
    }
    
    /**
     * Reorders a song in a playlist.
     * 
     * @param playlistId the playlist ID
     * @param songId the song ID
     * @param newPosition the new position
     * @return true if successful
     */
    public boolean reorderSong(int playlistId, int songId, int newPosition) {
        return playlistDao.reorderSong(playlistId, songId, newPosition);
    }
    
    /**
     * Gets the Favorites playlist.
     * 
     * @return the Favorites playlist
     */
    public Optional<Playlist> getFavoritesPlaylist() {
        return playlistDao.findById(1);
    }
}

