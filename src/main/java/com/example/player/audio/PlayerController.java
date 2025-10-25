package com.example.player.audio;

import com.example.player.audio.impl.*;
import com.example.player.model.PlayerState;
import com.example.player.model.Song;
import com.example.player.service.SongService;
import javax.swing.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton controller for music playback.
 * Manages the current queue, playback state, and strategy.
 * 
 * <p><b>Design Pattern:</b> Singleton - ensures only one player controller exists.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class PlayerController {
    
    private static final Logger LOGGER = Logger.getLogger(PlayerController.class.getName());
    
    /** Singleton instance */
    private static volatile PlayerController instance;
    
    private final JLayerAdapter audioPlayer;
    private final PlayerState playerState;
    private final SongService songService;
    
    private List<Song> currentQueue;
    private int currentIndex;
    private PlayOrderStrategy playOrderStrategy;
    
    private Timer updateTimer;
    private int estimatedPositionMs; // Position in milliseconds
    
    /**
     * Private constructor for Singleton pattern.
     */
    private PlayerController() {
        this.audioPlayer = new JLayerAdapter();
        this.playerState = new PlayerState();
        this.songService = new SongService();
        this.currentQueue = new ArrayList<>();
        this.currentIndex = -1;
        this.playOrderStrategy = new SequentialStrategy();
        
        initializeUpdateTimer();
    }
    
    /**
     * Gets the singleton instance of PlayerController.
     * Thread-safe double-checked locking implementation.
     * 
     * @return the singleton instance
     */
    public static PlayerController getInstance() {
        if (instance == null) {
            synchronized (PlayerController.class) {
                if (instance == null) {
                    instance = new PlayerController();
                }
            }
        }
        return instance;
    }
    
    /**
     * Initializes the timer that updates player state periodically.
     */
    private void initializeUpdateTimer() {
        updateTimer = new Timer(200, e -> {
            if (audioPlayer.isPlaying()) {
                estimatedPositionMs += 200;
                SwingUtilities.invokeLater(() -> {
                    playerState.setCurrentPositionMs(estimatedPositionMs);
                });
                
                int totalMs = com.example.player.util.TimeFmt.secToMs(playerState.getDurationSec());
                if (estimatedPositionMs >= totalMs) {
                    onSongEnded();
                }
            }
        });
        updateTimer.start();
    }
    
    /**
     * Plays a specific song with error handling.
     * 
     * @param song the song to play
     */
    public void playSong(Song song) {
        if (song == null) {
            return;
        }
        
        File file = new File(song.getPath());
        if (!file.exists()) {
            LOGGER.warning("File not found: " + song.getPath());
            showErrorDialog("File not found: " + file.getName());
            return;
        }
        
        long fileSizeMB = file.length() / (1024 * 1024);
        if (fileSizeMB > 50) {
            LOGGER.warning("Large file detected: " + fileSizeMB + " MB - " + file.getName());
        }
        
        try {
            SwingUtilities.invokeLater(() -> {
                playerState.setCurrentSong(song);
                playerState.setPlaying(true);
            });
            
            boolean loaded = audioPlayer.load(file);
            if (!loaded) {
                showErrorDialog("Cannot load file: " + file.getName());
                return;
            }
            
            audioPlayer.play();
            
            estimatedPositionMs = 0;
            
            songService.incrementPlayCount(song.getId());
            
            LOGGER.info("Now playing: " + song.getDisplayName() + " (" + fileSizeMB + " MB)");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error playing song: " + song.getDisplayName(), e);
            
            String errorMsg = "❌ Cannot play: " + file.getName() + "\n\n";
            errorMsg += "Error: " + e.getClass().getSimpleName() + "\n";
            
            String exceptionMsg = e.getMessage();
            if (exceptionMsg != null && (exceptionMsg.toLowerCase().contains("header") || 
                                          exceptionMsg.toLowerCase().contains("frame") ||
                                          exceptionMsg.toLowerCase().contains("invalid"))) {
                errorMsg += "\n⚠️ This file has encoding issues.\n\n";
                errorMsg += "Solutions:\n";
                errorMsg += "1. Re-encode with VLC:\n";
                errorMsg += "   Media → Convert/Save → MP3 (192kbps)\n\n";
                errorMsg += "2. Or use a different MP3 file\n\n";
                errorMsg += "Note: VLC can play it, but Java's JLayer is stricter.";
            } else {
                errorMsg += "\nMessage: " + exceptionMsg;
            }
            
            showErrorDialog(errorMsg);
        }
    }
    
    /**
     * Shows an error dialog on the UI thread.
     */
    private void showErrorDialog(String message) {
        SwingUtilities.invokeLater(() -> {
            javax.swing.JOptionPane.showMessageDialog(
                null, 
                message, 
                "Playback Error", 
                javax.swing.JOptionPane.ERROR_MESSAGE
            );
        });
    }
    
    /**
     * Plays a list of songs starting from a specific index.
     * 
     * @param songs the song list
     * @param startIndex the starting index
     */
    public void playQueue(List<Song> songs, int startIndex) {
        if (songs == null || songs.isEmpty()) {
            return;
        }
        
        this.currentQueue = new ArrayList<>(songs);
        this.currentIndex = Math.max(0, Math.min(startIndex, songs.size() - 1));
        
        playOrderStrategy.reset();
        playSong(currentQueue.get(currentIndex));
    }
    
    /**
     * Toggles play/pause.
     */
    public void togglePlayPause() {
        if (audioPlayer.isPlaying()) {
            pause();
        } else {
            resume();
        }
    }
    
    /**
     * Pauses playback.
     */
    public void pause() {
        try {
            audioPlayer.pause();
            SwingUtilities.invokeLater(() -> playerState.setPlaying(false));
            LOGGER.info("Paused");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error pausing playback", e);
        }
    }
    
    /**
     * Resumes playback.
     */
    public void resume() {
        if (playerState.getCurrentSong() != null) {
            try {
                audioPlayer.play();
                SwingUtilities.invokeLater(() -> playerState.setPlaying(true));
                LOGGER.info("Resumed");
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Error resuming playback", e);
                showErrorDialog("Error resuming playback");
            }
        }
    }
    
    /**
     * Skips to the next song.
     */
    public void next() {
        Song nextSong = playOrderStrategy.getNextSong(
            currentQueue, 
            playerState.getCurrentSong(), 
            currentIndex
        );
        
        if (nextSong != null) {
            currentIndex = currentQueue.indexOf(nextSong);
            playSong(nextSong);
        } else {
            stop();
        }
    }
    
    /**
     * Skips to the previous song.
     */
    public void previous() {
        // If more than 3 seconds into the song, restart it
        if (estimatedPositionMs > 3000) {
            seekMs(0);
            return;
        }
        
        Song prevSong = playOrderStrategy.getPreviousSong(
            currentQueue, 
            playerState.getCurrentSong(), 
            currentIndex
        );
        
        if (prevSong != null) {
            currentIndex = currentQueue.indexOf(prevSong);
            playSong(prevSong);
        }
    }
    
    /**
     * Stops playback.
     */
    public void stop() {
        audioPlayer.stop();
        SwingUtilities.invokeLater(() -> {
            playerState.setPlaying(false);
            playerState.setCurrentPositionMs(0);
        });
        estimatedPositionMs = 0;
        LOGGER.info("Stopped");
    }
    
    /**
     * Seeks to a specific position in milliseconds.
     * 
     * @param ms the target position in milliseconds
     */
    public void seekMs(int ms) {
        int seconds = com.example.player.util.TimeFmt.msToSec(ms);
        audioPlayer.seek(seconds);
        estimatedPositionMs = ms;
        SwingUtilities.invokeLater(() -> playerState.setCurrentPositionMs(ms));
    }
    
    /**
     * Gets current position in milliseconds.
     * 
     * @return position in ms
     */
    public int getPositionMs() {
        return estimatedPositionMs;
    }
    
    /**
     * Sets the volume.
     * 
     * @param volume the volume (0.0 to 1.0)
     */
    public void setVolume(float volume) {
        audioPlayer.setVolume(volume);
        SwingUtilities.invokeLater(() -> playerState.setVolume(volume));
    }
    
    /**
     * Sets the play order strategy.
     * 
     * @param strategy the strategy to use
     */
    public void setPlayOrderStrategy(PlayOrderStrategy strategy) {
        if (strategy != null) {
            this.playOrderStrategy = strategy;
            strategy.reset();
            LOGGER.info("Play order strategy changed to: " + strategy.getName());
        }
    }
    
    /**
     * Gets the current play order strategy.
     * 
     * @return the current strategy
     */
    public PlayOrderStrategy getPlayOrderStrategy() {
        return playOrderStrategy;
    }
    
    /**
     * Gets the player state.
     * 
     * @return the player state
     */
    public PlayerState getPlayerState() {
        return playerState;
    }
    
    /**
     * Gets the current queue.
     * 
     * @return the current queue
     */
    public List<Song> getCurrentQueue() {
        return new ArrayList<>(currentQueue);
    }
    
    /**
     * Called when a song ends naturally.
     */
    private void onSongEnded() {
        LOGGER.info("Song ended, moving to next");
        SwingUtilities.invokeLater(this::next);
    }
    
    /**
     * Cleans up resources.
     */
    public void shutdown() {
        if (updateTimer != null) {
            updateTimer.stop();
        }
        stop();
    }
}

