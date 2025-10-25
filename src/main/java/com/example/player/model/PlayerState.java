package com.example.player.model;

import com.example.player.model.observer.PlayerObserver;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the current state of the music player.
 * Implements the Observer pattern as the Subject.
 * 
 * <p><b>Design Pattern:</b> Observer - notifies registered observers of state changes.</p>
 * 
 * Convention:
 * - Position: stored in milliseconds (positionMs)
 * - Duration: stored in seconds (durationSec) from DB
 * - UI converts as needed using TimeFmt
 * 
 * @author Mini Music Player Team
 * @version 1.1.1
 */
public class PlayerState {
    
    private Song currentSong;
    private boolean isPlaying;
    private int positionMs;        // Position in milliseconds
    private int durationSec;       // Duration in seconds (from DB)
    private float volume;
    
    private final List<PlayerObserver> observers;
    
    /**
     * Constructor.
     */
    public PlayerState() {
        this.observers = new ArrayList<>();
        this.volume = 0.8f;
        this.isPlaying = false;
    }
    
    /**
     * Registers an observer to receive state updates.
     * 
     * @param observer the observer to add
     */
    public void addObserver(PlayerObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }
    
    /**
     * Unregisters an observer.
     * 
     * @param observer the observer to remove
     */
    public void removeObserver(PlayerObserver observer) {
        observers.remove(observer);
    }
    
    /**
     * Notifies all observers of state change.
     */
    private void notifyObservers() {
        for (PlayerObserver observer : observers) {
            observer.onPlayerStateChanged(this);
        }
    }
    
    // Getters and Setters with notification
    
    public Song getCurrentSong() {
        return currentSong;
    }
    
    public void setCurrentSong(Song currentSong) {
        this.currentSong = currentSong;
        this.positionMs = 0;
        this.durationSec = (currentSong != null) ? currentSong.getDurationSec() : 0;
        notifyObservers();
    }
    
    public boolean isPlaying() {
        return isPlaying;
    }
    
    public void setPlaying(boolean playing) {
        this.isPlaying = playing;
        notifyObservers();
    }
    
    /**
     * Gets current position in milliseconds.
     */
    public int getPositionMs() {
        return positionMs;
    }
    
    /**
     * Sets current position in milliseconds.
     */
    public void setCurrentPositionMs(int positionMs) {
        this.positionMs = positionMs;
        notifyObservers();
    }
    
    /**
     * Gets duration in seconds.
     */
    public int getDurationSec() {
        return durationSec;
    }
    
    /**
     * Sets duration in seconds.
     */
    public void setDurationSec(int durationSec) {
        this.durationSec = durationSec;
        notifyObservers();
    }
    
    // Legacy methods for backward compatibility
    @Deprecated
    public int getCurrentPositionSec() {
        return com.example.player.util.TimeFmt.msToSec(positionMs);
    }
    
    @Deprecated
    public void setCurrentPositionSec(int currentPositionSec) {
        this.positionMs = com.example.player.util.TimeFmt.secToMs(currentPositionSec);
        notifyObservers();
    }
    
    @Deprecated
    public int getTotalDurationSec() {
        return durationSec;
    }
    
    @Deprecated
    public void setTotalDurationSec(int totalDurationSec) {
        this.durationSec = totalDurationSec;
        notifyObservers();
    }
    
    public float getVolume() {
        return volume;
    }
    
    public void setVolume(float volume) {
        this.volume = Math.max(0.0f, Math.min(1.0f, volume));
        notifyObservers();
    }
    
    /**
     * Gets the current position as a percentage (0.0 to 1.0).
     * 
     * @return the position percentage
     */
    public float getPositionPercent() {
        int totalMs = com.example.player.util.TimeFmt.secToMs(durationSec);
        if (totalMs <= 0) {
            return 0.0f;
        }
        return Math.min(1.0f, (float) positionMs / totalMs);
    }
    
    /**
     * Sets the current position from a percentage (0.0 to 1.0).
     * 
     * @param percent the position percentage
     */
    public void setPositionPercent(float percent) {
        int totalMs = com.example.player.util.TimeFmt.secToMs(durationSec);
        if (totalMs > 0) {
            this.positionMs = (int) (percent * totalMs);
            notifyObservers();
        }
    }
    
    /**
     * Resets the player state.
     */
    public void reset() {
        this.currentSong = null;
        this.isPlaying = false;
        this.positionMs = 0;
        this.durationSec = 0;
        notifyObservers();
    }
}

