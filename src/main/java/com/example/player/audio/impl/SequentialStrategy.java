package com.example.player.audio.impl;

import com.example.player.audio.PlayOrderStrategy;
import com.example.player.model.Song;
import java.util.List;

/**
 * Sequential play order strategy.
 * Plays songs in order from first to last, then stops.
 * 
 * <p><b>Design Pattern:</b> Strategy implementation.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class SequentialStrategy implements PlayOrderStrategy {
    
    @Override
    public String getName() {
        return "Sequential";
    }
    
    @Override
    public Song getNextSong(List<Song> playlist, Song currentSong, int currentIndex) {
        if (playlist == null || playlist.isEmpty()) {
            return null;
        }
        
        int nextIndex = currentIndex + 1;
        if (nextIndex < playlist.size()) {
            return playlist.get(nextIndex);
        }
        
        // End of playlist
        return null;
    }
    
    @Override
    public Song getPreviousSong(List<Song> playlist, Song currentSong, int currentIndex) {
        if (playlist == null || playlist.isEmpty()) {
            return null;
        }
        
        int prevIndex = currentIndex - 1;
        if (prevIndex >= 0) {
            return playlist.get(prevIndex);
        }
        
        // Start of playlist
        return null;
    }
}

