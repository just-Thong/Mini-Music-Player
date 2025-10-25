package com.example.player.model.observer;

import com.example.player.model.PlayerState;

/**
 * Observer interface for receiving player state updates.
 * 
 * <p><b>Design Pattern:</b> Observer - defines the contract for observers.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public interface PlayerObserver {
    
    /**
     * Called when the player state changes.
     * This method is invoked on the Swing EDT.
     * 
     * @param state the current player state
     */
    void onPlayerStateChanged(PlayerState state);
}

