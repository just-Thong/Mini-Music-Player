package com.example.player.audio.impl;

import com.example.player.audio.PlayOrderStrategy;
import com.example.player.model.Song;
import java.util.List;

/**
 * Repeat all strategy.
 * Plays songs sequentially and loops back to the start.
 * 
 * <p><b>Design Pattern:</b> Strategy implementation.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class RepeatAllStrategy implements PlayOrderStrategy {
    
    @Override
    public String getName() {
        return "Repeat All";
    }
    
    @Override
    public Song getNextSong(List<Song> playlist, Song currentSong, int currentIndex) {
        if (playlist == null || playlist.isEmpty()) {
            return null;
        }
        
        int nextIndex = currentIndex + 1;
        if (nextIndex >= playlist.size()) {
            nextIndex = 0; // Loop back to start
        }
        
        return playlist.get(nextIndex);
    }
    
    @Override
    public Song getPreviousSong(List<Song> playlist, Song currentSong, int currentIndex) {
        if (playlist == null || playlist.isEmpty()) {
            return null;
        }
        
        int prevIndex = currentIndex - 1;
        if (prevIndex < 0) {
            prevIndex = playlist.size() - 1; // Loop to end
        }
        
        return playlist.get(prevIndex);
    }
}

