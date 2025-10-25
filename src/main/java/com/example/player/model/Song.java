package com.example.player.model;

/**
 * Represents a song entity.
 * Maps to the 'song' table in the database.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class Song {
    
    private int id;
    private String path;
    private String title;
    private String artist;
    private String album;
    private int durationSec;
    private boolean liked;
    private int playCount;
    private byte[] artwork;
    
    /**
     * Default constructor.
     */
    public Song() {
    }
    
    /**
     * Constructor with essential fields.
     * 
     * @param path the file path
     * @param title the song title
     * @param artist the artist name
     * @param album the album name
     * @param durationSec the duration in seconds
     */
    public Song(String path, String title, String artist, String album, int durationSec) {
        this.path = path;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.durationSec = durationSec;
    }
    
    // Getters and Setters
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getPath() {
        return path;
    }
    
    public void setPath(String path) {
        this.path = path;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getArtist() {
        return artist;
    }
    
    public void setArtist(String artist) {
        this.artist = artist;
    }
    
    public String getAlbum() {
        return album;
    }
    
    public void setAlbum(String album) {
        this.album = album;
    }
    
    public int getDurationSec() {
        return durationSec;
    }
    
    public void setDurationSec(int durationSec) {
        this.durationSec = durationSec;
    }
    
    public boolean isLiked() {
        return liked;
    }
    
    public void setLiked(boolean liked) {
        this.liked = liked;
    }
    
    public int getPlayCount() {
        return playCount;
    }
    
    public void setPlayCount(int playCount) {
        this.playCount = playCount;
    }
    
    public byte[] getArtwork() {
        return artwork;
    }
    
    public void setArtwork(byte[] artwork) {
        this.artwork = artwork;
    }
    
    /**
     * Gets a display name for this song (title or filename).
     * 
     * @return the display name
     */
    public String getDisplayName() {
        if (title != null && !title.isBlank()) {
            return title;
        }
        if (path != null) {
            int lastSlash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
            if (lastSlash >= 0) {
                return path.substring(lastSlash + 1);
            }
            return path;
        }
        return "Unknown";
    }
    
    /**
     * Gets a display artist (or "Unknown Artist").
     * 
     * @return the display artist
     */
    public String getDisplayArtist() {
        return (artist != null && !artist.isBlank()) ? artist : "Unknown Artist";
    }
    
    /**
     * Gets a display album (or "Unknown Album").
     * 
     * @return the display album
     */
    public String getDisplayAlbum() {
        return (album != null && !album.isBlank()) ? album : "Unknown Album";
    }
    
    @Override
    public String toString() {
        return "Song{id=" + id + ", title='" + title + "', artist='" + artist + "'}";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Song other)) return false;
        return id == other.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}

