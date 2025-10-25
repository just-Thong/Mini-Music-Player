package com.example.player.audio;

import com.example.player.model.Song;
import java.util.List;

/**
 * Strategy interface for play order modes.
 * 
 * <p><b>Design Pattern:</b> Strategy - defines the contract for different playback strategies.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public interface PlayOrderStrategy {
    
    /**
     * Gets the name of this strategy.
     * 
     * @return the strategy name
     */
    String getName();
    
    /**
     * Determines the next song to play from a playlist.
     * 
     * @param playlist the current playlist
     * @param currentSong the current song (may be null)
     * @param currentIndex the current index (-1 if no current song)
     * @return the next song, or null if end of playlist
     */
    Song getNextSong(List<Song> playlist, Song currentSong, int currentIndex);
    
    /**
     * Determines the previous song to play from a playlist.
     * 
     * @param playlist the current playlist
     * @param currentSong the current song (may be null)
     * @param currentIndex the current index (-1 if no current song)
     * @return the previous song, or null if at start of playlist
     */
    Song getPreviousSong(List<Song> playlist, Song currentSong, int currentIndex);
    
    /**
     * Resets any internal state (e.g., shuffle order).
     */
    default void reset() {
        // Default: no state to reset
    }
}

