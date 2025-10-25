package com.example.player.dao.impl;

import com.example.player.dao.PlaylistDao;
import com.example.player.db.AppDatabase;
import com.example.player.model.Playlist;
import com.example.player.model.Song;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of PlaylistDao.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class PlaylistDaoImpl implements PlaylistDao {
    
    private static final Logger LOGGER = Logger.getLogger(PlaylistDaoImpl.class.getName());
    
    private final AppDatabase database;
    
    public PlaylistDaoImpl() {
        this.database = AppDatabase.getInstance();
    }
    
    @Override
    public Playlist insert(Playlist playlist) {
        String sql = "INSERT INTO playlist (name) VALUES (?)";
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, playlist.getName());
            stmt.executeUpdate();
            
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    playlist.setId(keys.getInt(1));
                }
            }
            
            LOGGER.info("Inserted playlist: " + playlist.getName());
            return playlist;
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to insert playlist: " + playlist.getName(), e);
            return null;
        }
    }
    
    @Override
    public boolean update(Playlist playlist) {
        String sql = "UPDATE playlist SET name = ? WHERE id = ?";
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, playlist.getName());
            stmt.setInt(2, playlist.getId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to update playlist: " + playlist.getId(), e);
            return false;
        }
    }
    
    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM playlist WHERE id = ?";
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to delete playlist: " + id, e);
            return false;
        }
    }
    
    @Override
    public Optional<Playlist> findById(int id) {
        String sql = "SELECT * FROM playlist WHERE id = ?";
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Playlist playlist = new Playlist(rs.getInt("id"), rs.getString("name"));
                    playlist.setSongs(getSongs(id));
                    return Optional.of(playlist);
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to find playlist by ID: " + id, e);
        }
        
        return Optional.empty();
    }
    
    @Override
    public List<Playlist> findAll() {
        String sql = "SELECT * FROM playlist ORDER BY name";
        List<Playlist> playlists = new ArrayList<>();
        
        try (Connection conn = database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Playlist playlist = new Playlist(rs.getInt("id"), rs.getString("name"));
                playlist.setSongs(getSongs(playlist.getId()));
                playlists.add(playlist);
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to find all playlists", e);
        }
        
        return playlists;
    }
    
    @Override
    public boolean addSong(int playlistId, int songId, int position) {
        String sql = "INSERT INTO playlist_song (playlist_id, song_id, position) VALUES (?, ?, ?)";
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, playlistId);
            stmt.setInt(2, songId);
            stmt.setInt(3, position);
            
            stmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to add song to playlist", e);
            return false;
        }
    }
    
    @Override
    public boolean removeSong(int playlistId, int songId) {
        String sql = "DELETE FROM playlist_song WHERE playlist_id = ? AND song_id = ?";
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, playlistId);
            stmt.setInt(2, songId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to remove song from playlist", e);
            return false;
        }
    }
    
    @Override
    public List<Song> getSongs(int playlistId) {
        String sql = """
            SELECT s.* FROM song s
            INNER JOIN playlist_song ps ON s.id = ps.song_id
            WHERE ps.playlist_id = ?
            ORDER BY ps.position
        """;
        
        List<Song> songs = new ArrayList<>();
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, playlistId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    songs.add(mapResultSetToSong(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to get songs for playlist: " + playlistId, e);
        }
        
        return songs;
    }
    
    @Override
    public boolean reorderSong(int playlistId, int songId, int newPosition) {
        String sql = "UPDATE playlist_song SET position = ? WHERE playlist_id = ? AND song_id = ?";
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, newPosition);
            stmt.setInt(2, playlistId);
            stmt.setInt(3, songId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to reorder song in playlist", e);
            return false;
        }
    }
    
    /**
     * Maps a ResultSet row to a Song object.
     */
    private Song mapResultSetToSong(ResultSet rs) throws SQLException {
        Song song = new Song();
        song.setId(rs.getInt("id"));
        song.setPath(rs.getString("path"));
        song.setTitle(rs.getString("title"));
        song.setArtist(rs.getString("artist"));
        song.setAlbum(rs.getString("album"));
        song.setDurationSec(rs.getInt("duration_sec"));
        song.setLiked(rs.getInt("liked") == 1);
        song.setPlayCount(rs.getInt("play_count"));
        song.setArtwork(rs.getBytes("artwork"));
        return song;
    }
}

