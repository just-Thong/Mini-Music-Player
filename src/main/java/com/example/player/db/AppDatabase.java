package com.example.player.db;

import com.example.player.config.AppConfig;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton database manager for SQLite.
 * Handles connection lifecycle and schema initialization.
 * 
 * <p><b>Design Pattern:</b> Singleton - ensures only one database instance exists.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public final class AppDatabase {
    
    private static final Logger LOGGER = Logger.getLogger(AppDatabase.class.getName());
    
    /** Singleton instance */
    private static volatile AppDatabase instance;
    
    /** Database connection */
    private Connection connection;
    
    /** Database file */
    private final File dbFile;
    
    /**
     * Private constructor for Singleton pattern.
     */
    private AppDatabase() {
        this.dbFile = AppConfig.getDatabaseFile();
        initializeDatabase();
    }
    
    /**
     * Gets the singleton instance of AppDatabase.
     * Thread-safe double-checked locking implementation.
     * 
     * @return the singleton instance
     */
    public static AppDatabase getInstance() {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = new AppDatabase();
                }
            }
        }
        return instance;
    }
    
    /**
     * Initializes the database: creates file, tables, and seed data.
     */
    private void initializeDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            
            String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();
            connection = DriverManager.getConnection(url);
            
            LOGGER.info("Database connected: " + dbFile.getAbsolutePath());
            
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
            
            createTables();
            
            seedData();
            
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "SQLite JDBC driver not found", e);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize database", e);
        }
    }
    
    /**
     * Creates database tables if they don't exist.
     */
    private void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS song (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    path TEXT UNIQUE NOT NULL,
                    title TEXT,
                    artist TEXT,
                    album TEXT,
                    duration_sec INTEGER,
                    liked INTEGER DEFAULT 0,
                    play_count INTEGER DEFAULT 0,
                    artwork BLOB
                )
            """);
            
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS playlist (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT UNIQUE NOT NULL
                )
            """);
            
            // Playlist-Song junction table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS playlist_song (
                    playlist_id INTEGER NOT NULL,
                    song_id INTEGER NOT NULL,
                    position INTEGER NOT NULL,
                    PRIMARY KEY (playlist_id, song_id),
                    FOREIGN KEY (playlist_id) REFERENCES playlist(id) ON DELETE CASCADE,
                    FOREIGN KEY (song_id) REFERENCES song(id) ON DELETE CASCADE
                )
            """);
            
            // App settings table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS app_settings (
                    key TEXT PRIMARY KEY,
                    value TEXT
                )
            """);
            
            LOGGER.info("Database tables created successfully");
        }
    }
    
    /**
     * Seeds initial data (Favorites playlist, default settings).
     */
    private void seedData() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            
            // Create Favorites playlist if not exists
            stmt.execute("""
                INSERT OR IGNORE INTO playlist (id, name) VALUES (1, 'Favorites')
            """);
            
            // Insert default settings
            stmt.execute("""
                INSERT OR IGNORE INTO app_settings (key, value) VALUES ('theme', 'dark')
            """);
            stmt.execute("""
                INSERT OR IGNORE INTO app_settings (key, value) VALUES ('volume', '0.8')
            """);
            stmt.execute("""
                INSERT OR IGNORE INTO app_settings (key, value) VALUES ('play_mode', 'sequential')
            """);
            
            LOGGER.info("Database seeded with initial data");
        }
    }
    
    /**
     * Gets the database connection.
     * 
     * @return the active database connection
     * @throws SQLException if connection is closed or invalid
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();
            connection = DriverManager.getConnection(url);
            LOGGER.info("Database connection re-established");
        }
        return connection;
    }
    
    /**
     * Closes the database connection.
     * Should be called on application shutdown.
     */
    public void close() {
        if (connection != null) {
            try {
                connection.close();
                LOGGER.info("Database connection closed");
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Failed to close database connection", e);
            }
        }
    }
    
    /**
     * Gets the database file path.
     * 
     * @return the database file
     */
    public File getDatabaseFile() {
        return dbFile;
    }
}

