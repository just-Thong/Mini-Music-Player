package com.example.player.audio;

import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.advanced.AdvancedPlayer;
import javazoom.jl.player.advanced.PlaybackEvent;
import javazoom.jl.player.advanced.PlaybackListener;
import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Adapter for JLayer MP3 player with improved pause/resume support.
 * Handles low-level audio playback using JLayer library.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class JLayerAdapter {
    
    private static final Logger LOGGER = Logger.getLogger(JLayerAdapter.class.getName());
    
    private AdvancedPlayer player;
    private Thread playerThread;
    private File currentFile;
    private boolean isPaused;
    private int pausedOnFrame;
    private int currentFrame;
    private float volume;
    
    private volatile boolean stopRequested;
    private volatile boolean isPlaying;
    
    /**
     * Constructor.
     */
    public JLayerAdapter() {
        this.volume = 1.0f;
        this.isPaused = false;
        this.pausedOnFrame = 0;
        this.currentFrame = 0;
        this.isPlaying = false;
    }
    
    /**
     * Loads an MP3 file for playback.
     * 
     * @param file the MP3 file
     * @return true if loaded successfully
     */
    public boolean load(File file) {
        stop();
        
        this.currentFile = file;
        this.pausedOnFrame = 0;
        this.isPaused = false;
        
        return file.exists() && file.canRead();
    }
    
    /**
     * Starts or resumes playback.
     */
    public void play() {
        if (currentFile == null) {
            return;
        }
        
        if (isPaused) {
            isPaused = false;
            startPlaybackThread(pausedOnFrame);
        } else {
            startPlaybackThread(0);
        }
    }
    
    /**
     * Pauses playback.
     * IMPORTANT: Properly stops the player to prevent audio from continuing.
     */
    public void pause() {
        if (isPlaying && !isPaused) {
            isPaused = true;
            pausedOnFrame = currentFrame;
            
            LOGGER.info("Pausing at frame: " + pausedOnFrame);
            
            stopPlayback();
        }
    }
    
    /**
     * Internal method to stop playback immediately.
     */
    private void stopPlayback() {
        stopRequested = true;
        isPlaying = false;
        
        if (player != null) {
            try {
                player.close();
            } catch (Exception e) {
                LOGGER.log(Level.FINE, "Error closing player", e);
            }
            player = null;
        }
        
        if (playerThread != null && playerThread.isAlive()) {
            playerThread.interrupt();
            try {
                playerThread.join(100); // Wait max 100ms
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    /**
     * Stops playback completely and resets position.
     */
    public void stop() {
        isPaused = false;
        pausedOnFrame = 0;
        currentFrame = 0;
        
        stopPlayback();
        
        playerThread = null;
        
        LOGGER.info("Stopped playback");
    }
    
    /**
     * Seeks to a specific position (in seconds).
     * Note: JLayer has limited seek support. This implementation restarts from the target frame.
     * 
     * @param seconds the target position in seconds
     */
    public void seek(int seconds) {
        if (currentFile == null || seconds < 0) {
            LOGGER.warning("Invalid seek request: file=" + currentFile + ", seconds=" + seconds);
            return;
        }
        
        boolean wasPlaying = isPlaying && !isPaused;
        
        LOGGER.info("Seeking to: " + seconds + " seconds (was playing: " + wasPlaying + ")");
        
        stop();
        
        // Better frame calculation for MP3
        // MP3 at 44.1kHz typically has ~38.28 frames per second
        // For other sample rates: frames = seconds * (sampleRate / 1152)
        // We use 26 as a safe average that works for most MP3s
        int targetFrame = Math.max(0, seconds * 26);
        
        LOGGER.info("Calculated target frame: " + targetFrame);
        
        pausedOnFrame = targetFrame;
        currentFrame = targetFrame;
        isPaused = !wasPlaying;
        
        if (wasPlaying) {
            LOGGER.info("Resuming playback from frame: " + targetFrame);
            isPaused = false;
            play();
        } else {
            LOGGER.info("Paused at frame: " + targetFrame);
        }
    }
    
    /**
     * Sets the volume (0.0 to 1.0).
     * Tries to control system volume via Java Sound API.
     * 
     * @param volume the volume level (0.0 = mute, 1.0 = max)
     */
    public void setVolume(float volume) {
        this.volume = Math.max(0.0f, Math.min(1.0f, volume));
        
        try {
            Mixer.Info[] mixers = AudioSystem.getMixerInfo();
            for (Mixer.Info mixerInfo : mixers) {
                Mixer mixer = AudioSystem.getMixer(mixerInfo);
                
                if (mixer.isLineSupported(Port.Info.SPEAKER)) {
                    Port port = (Port) mixer.getLine(Port.Info.SPEAKER);
                    port.open();
                    
                    if (port.isControlSupported(FloatControl.Type.VOLUME)) {
                        FloatControl volumeControl = (FloatControl) port.getControl(FloatControl.Type.VOLUME);
                        volumeControl.setValue(volume);
                        LOGGER.info("Volume set to: " + (volume * 100) + "%");
                        port.close();
                        return;
                    }
                    port.close();
                }
                
                if (mixer.isLineSupported(Port.Info.LINE_OUT)) {
                    Port port = (Port) mixer.getLine(Port.Info.LINE_OUT);
                    port.open();
                    
                    if (port.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                        FloatControl gainControl = (FloatControl) port.getControl(FloatControl.Type.MASTER_GAIN);
                        float min = gainControl.getMinimum();
                        float max = gainControl.getMaximum();
                        float gain = min + (max - min) * volume;
                        gainControl.setValue(gain);
                        LOGGER.info("Gain set to: " + gain + " dB");
                        port.close();
                        return;
                    }
                    port.close();
                }
            }
            
            LOGGER.warning("⚠️ Volume control not available. Please use system volume control.");
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "⚠️ Cannot control volume via Java Sound API. Use system volume.", e);
        }
    }
    
    /**
     * Gets the current volume.
     * 
     * @return the volume level
     */
    public float getVolume() {
        return volume;
    }
    
    /**
     * Checks if currently playing.
     * 
     * @return true if playing
     */
    public boolean isPlaying() {
        return isPlaying && !isPaused;
    }
    
    /**
     * Starts the playback thread with improved error handling.
     */
    private void startPlaybackThread(int startFrame) {
        stopPlayback();
        
        stopRequested = false;
        isPlaying = true;
        currentFrame = startFrame;
        
        playerThread = new Thread(() -> {
            FileInputStream fis = null;
            BufferedInputStream bis = null;
            
            try {
                fis = new FileInputStream(currentFile);
                bis = new BufferedInputStream(fis, 8192); // Larger buffer for big files
                
                player = new AdvancedPlayer(bis);
                
                player.setPlayBackListener(new PlaybackListener() {
                    @Override
                    public void playbackStarted(PlaybackEvent evt) {
                        LOGGER.info("Playback started from frame: " + startFrame);
                    }
                    
                    @Override
                    public void playbackFinished(PlaybackEvent evt) {
                        currentFrame = evt.getFrame();
                        
                        if (isPaused) {
                            pausedOnFrame = currentFrame;
                            LOGGER.info("Paused at frame: " + currentFrame);
                        } else if (!stopRequested) {
                            isPlaying = false;
                            LOGGER.info("Playback finished at frame: " + currentFrame);
                        }
                    }
                });
                
                LOGGER.info("Starting playback from frame " + startFrame + " for file: " + currentFile.getName());
                
                try {
                    player.play(startFrame, Integer.MAX_VALUE);
                } catch (JavaLayerException e) {
                    if (!stopRequested && !isPaused) {
                        LOGGER.log(Level.WARNING, "Playback interrupted", e);
                    }
                }
                
            } catch (OutOfMemoryError e) {
                LOGGER.log(Level.SEVERE, "Out of memory - file too large: " + currentFile.getName(), e);
                isPlaying = false;
            } catch (Exception e) {
                if (!stopRequested && !isPaused) {
                    LOGGER.log(Level.WARNING, "Playback error for file: " + currentFile.getName(), e);
                }
                isPlaying = false;
            } finally {
                if (player != null && !isPaused) {
                    try {
                        player.close();
                    } catch (Exception e) {
                    }
                    player = null;
                }
                
                try {
                    if (bis != null) bis.close();
                    if (fis != null) fis.close();
                } catch (Exception e) {
                }
                
                if (!isPaused) {
                    isPlaying = false;
                }
            }
        }, "AudioPlayer-Thread");
        
        playerThread.setDaemon(true);
        playerThread.setPriority(Thread.MAX_PRIORITY);
        playerThread.start();
    }
}

