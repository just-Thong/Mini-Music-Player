package com.example.player.audio.impl;

import com.example.player.audio.PlayOrderStrategy;
import com.example.player.model.Song;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Shuffle play order strategy.
 * Randomizes the play order.
 * 
 * <p><b>Design Pattern:</b> Strategy implementation.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class ShuffleStrategy implements PlayOrderStrategy {
    
    private List<Song> shuffledPlaylist;
    private int currentShuffledIndex;
    
    public ShuffleStrategy() {
        this.shuffledPlaylist = new ArrayList<>();
        this.currentShuffledIndex = -1;
    }
    
    @Override
    public String getName() {
        return "Shuffle";
    }
    
    @Override
    public Song getNextSong(List<Song> playlist, Song currentSong, int currentIndex) {
        if (playlist == null || playlist.isEmpty()) {
            return null;
        }
        
        // Initialize shuffled playlist if needed
        if (shuffledPlaylist.isEmpty() || !playlistsMatch(playlist, shuffledPlaylist)) {
            initializeShuffledPlaylist(playlist);
        }
        
        currentShuffledIndex++;
        if (currentShuffledIndex < shuffledPlaylist.size()) {
            return shuffledPlaylist.get(currentShuffledIndex);
        }
        
        // End of shuffled playlist
        return null;
    }
    
    @Override
    public Song getPreviousSong(List<Song> playlist, Song currentSong, int currentIndex) {
        if (playlist == null || playlist.isEmpty()) {
            return null;
        }
        
        if (shuffledPlaylist.isEmpty()) {
            return null;
        }
        
        currentShuffledIndex--;
        if (currentShuffledIndex >= 0) {
            return shuffledPlaylist.get(currentShuffledIndex);
        }
        
        currentShuffledIndex = 0;
        return null;
    }
    
    @Override
    public void reset() {
        shuffledPlaylist.clear();
        currentShuffledIndex = -1;
    }
    
    /**
     * Initializes the shuffled playlist.
     */
    private void initializeShuffledPlaylist(List<Song> playlist) {
        shuffledPlaylist = new ArrayList<>(playlist);
        Collections.shuffle(shuffledPlaylist);
        currentShuffledIndex = -1;
    }
    
    /**
     * Checks if two playlists match (same songs).
     */
    private boolean playlistsMatch(List<Song> p1, List<Song> p2) {
        if (p1.size() != p2.size()) {
            return false;
        }
        // Simple check: just compare size and presence of first song
        return p1.isEmpty() || p2.contains(p1.get(0));
    }
}

