package com.example.player.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a playlist entity.
 * Maps to the 'playlist' table in the database.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class Playlist {
    
    private int id;
    private String name;
    private List<Song> songs;
    
    /**
     * Default constructor.
     */
    public Playlist() {
        this.songs = new ArrayList<>();
    }
    
    /**
     * Constructor with name.
     * 
     * @param name the playlist name
     */
    public Playlist(String name) {
        this.name = name;
        this.songs = new ArrayList<>();
    }
    
    /**
     * Constructor with all fields.
     * 
     * @param id the playlist ID
     * @param name the playlist name
     */
    public Playlist(int id, String name) {
        this.id = id;
        this.name = name;
        this.songs = new ArrayList<>();
    }
    
    // Getters and Setters
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public List<Song> getSongs() {
        return songs;
    }
    
    public void setSongs(List<Song> songs) {
        this.songs = songs;
    }
    
    /**
     * Gets the number of songs in this playlist.
     * 
     * @return the song count
     */
    public int getSongCount() {
        return songs.size();
    }
    
    /**
     * Adds a song to this playlist.
     * 
     * @param song the song to add
     */
    public void addSong(Song song) {
        if (!songs.contains(song)) {
            songs.add(song);
        }
    }
    
    /**
     * Removes a song from this playlist.
     * 
     * @param song the song to remove
     */
    public void removeSong(Song song) {
        songs.remove(song);
    }
    
    @Override
    public String toString() {
        return name + " (" + getSongCount() + " songs)";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Playlist other)) return false;
        return id == other.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}

