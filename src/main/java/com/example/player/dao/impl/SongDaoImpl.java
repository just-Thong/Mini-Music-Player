package com.example.player.dao.impl;

import com.example.player.dao.SongDao;
import com.example.player.db.AppDatabase;
import com.example.player.model.Song;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of SongDao.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class SongDaoImpl implements SongDao {
    
    private static final Logger LOGGER = Logger.getLogger(SongDaoImpl.class.getName());
    
    private final AppDatabase database;
    
    public SongDaoImpl() {
        this.database = AppDatabase.getInstance();
    }
    
    @Override
    public Song insert(Song song) {
        String sql = """
            INSERT INTO song (path, title, artist, album, duration_sec, artwork)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, song.getPath());
            stmt.setString(2, song.getTitle());
            stmt.setString(3, song.getArtist());
            stmt.setString(4, song.getAlbum());
            stmt.setInt(5, song.getDurationSec());
            stmt.setBytes(6, song.getArtwork());
            
            stmt.executeUpdate();
            
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    song.setId(keys.getInt(1));
                }
            }
            
            LOGGER.info("Inserted song: " + song.getTitle());
            return song;
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to insert song: " + song.getPath(), e);
            return null;
        }
    }
    
    @Override
    public boolean update(Song song) {
        String sql = """
            UPDATE song 
            SET path = ?, title = ?, artist = ?, album = ?, 
                duration_sec = ?, liked = ?, play_count = ?, artwork = ?
            WHERE id = ?
        """;
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, song.getPath());
            stmt.setString(2, song.getTitle());
            stmt.setString(3, song.getArtist());
            stmt.setString(4, song.getAlbum());
            stmt.setInt(5, song.getDurationSec());
            stmt.setInt(6, song.isLiked() ? 1 : 0);
            stmt.setInt(7, song.getPlayCount());
            stmt.setBytes(8, song.getArtwork());
            stmt.setInt(9, song.getId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to update song: " + song.getId(), e);
            return false;
        }
    }
    
    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM song WHERE id = ?";
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to delete song: " + id, e);
            return false;
        }
    }
    
    @Override
    public Optional<Song> findById(int id) {
        String sql = "SELECT * FROM song WHERE id = ?";
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToSong(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to find song by ID: " + id, e);
        }
        
        return Optional.empty();
    }
    
    @Override
    public Optional<Song> findByPath(String path) {
        String sql = "SELECT * FROM song WHERE path = ?";
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, path);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToSong(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to find song by path: " + path, e);
        }
        
        return Optional.empty();
    }
    
    @Override
    public List<Song> findAll() {
        String sql = "SELECT * FROM song ORDER BY title";
        List<Song> songs = new ArrayList<>();
        
        try (Connection conn = database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                songs.add(mapResultSetToSong(rs));
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to find all songs", e);
        }
        
        return songs;
    }
    
    @Override
    public List<Song> search(String query) {
        String sql = """
            SELECT * FROM song 
            WHERE title LIKE ? OR artist LIKE ? OR album LIKE ?
            ORDER BY title
        """;
        
        List<Song> songs = new ArrayList<>();
        String searchPattern = "%" + query + "%";
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    songs.add(mapResultSetToSong(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to search songs: " + query, e);
        }
        
        return songs;
    }
    
    @Override
    public List<Song> findLiked() {
        String sql = "SELECT * FROM song WHERE liked = 1 ORDER BY title";
        List<Song> songs = new ArrayList<>();
        
        try (Connection conn = database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                songs.add(mapResultSetToSong(rs));
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to find liked songs", e);
        }
        
        return songs;
    }
    
    @Override
    public List<Song> findRecentlyAdded(int limit) {
        String sql = "SELECT * FROM song ORDER BY id DESC LIMIT ?";
        List<Song> songs = new ArrayList<>();
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    songs.add(mapResultSetToSong(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to find recently added songs", e);
        }
        
        return songs;
    }
    
    @Override
    public List<Song> findMostPlayed(int limit) {
        String sql = "SELECT * FROM song WHERE play_count > 0 ORDER BY play_count DESC LIMIT ?";
        List<Song> songs = new ArrayList<>();
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    songs.add(mapResultSetToSong(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to find most played songs", e);
        }
        
        return songs;
    }
    
    @Override
    public void incrementPlayCount(int id) {
        String sql = "UPDATE song SET play_count = play_count + 1 WHERE id = ?";
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to increment play count for song: " + id, e);
        }
    }
    
    @Override
    public void setLiked(int id, boolean liked) {
        String sql = "UPDATE song SET liked = ? WHERE id = ?";
        
        try (Connection conn = database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, liked ? 1 : 0);
            stmt.setInt(2, id);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to set liked for song: " + id, e);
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

