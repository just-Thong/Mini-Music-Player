package com.example.player.audio.impl;

import com.example.player.audio.PlayOrderStrategy;
import com.example.player.model.Song;
import java.util.List;

/**
 * Repeat one song strategy.
 * Continuously repeats the current song.
 * 
 * <p><b>Design Pattern:</b> Strategy implementation.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class RepeatOneStrategy implements PlayOrderStrategy {
    
    @Override
    public String getName() {
        return "Repeat One";
    }
    
    @Override
    public Song getNextSong(List<Song> playlist, Song currentSong, int currentIndex) {
        // Always return the current song
        if (currentSong != null) {
            return currentSong;
        }
        
        // If no current song, return first song
        if (playlist != null && !playlist.isEmpty()) {
            return playlist.get(0);
        }
        
        return null;
    }
    
    @Override
    public Song getPreviousSong(List<Song> playlist, Song currentSong, int currentIndex) {
        // Always return the current song
        if (currentSong != null) {
            return currentSong;
        }
        
        // If no current song, return first song
        if (playlist != null && !playlist.isEmpty()) {
            return playlist.get(0);
        }
        
        return null;
    }
}

