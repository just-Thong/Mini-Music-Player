package com.example.player.audio;

import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Header;

import java.io.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Reads MP3 duration accurately, handling VBR files.
 * 
 * @author Mini Music Player Team
 * @version 1.1.1
 */
public final class DurationReader {
    
    private static final Logger LOGGER = Logger.getLogger(DurationReader.class.getName());
    
    private DurationReader() {}

    /**
     * Reads duration in SECONDS.
     * Tries JAudioTagger first, then falls back to frame scanning.
     * 
     * @param f the MP3 file
     * @return duration in seconds, or 0 if failed
     */
    public static int readSeconds(File f) {
        if (f == null || !f.exists()) {
            LOGGER.warning("File does not exist: " + f);
            return 0;
        }
        
        LOGGER.info("Reading duration for: " + f.getName());
        
        // Try JAudioTagger first (fast, accurate for most files)
        int len = readByTagger(f);
        if (len > 0) {
            LOGGER.info("✅ JAudioTagger: " + len + " seconds");
            return len;
        }
        
        // Fallback: Frame scanning (slower but works for problematic files)
        len = estimateByFrames(f);
        if (len > 0) {
            LOGGER.info("✅ Frame scanning: " + len + " seconds");
            return len;
        }
        
        LOGGER.warning("⚠️ Could not determine duration for: " + f.getName());
        return 0;
    }

    /**
     * Reads duration using JAudioTagger.
     * Fast and accurate for properly tagged MP3s.
     */
    private static int readByTagger(File f) {
        try {
            AudioFile af = AudioFileIO.read(f);
            int trackLength = af.getAudioHeader().getTrackLength(); // seconds
            
            if (trackLength > 0) {
                return trackLength;
            }
        } catch (Exception e) {
            LOGGER.log(Level.FINE, "JAudioTagger failed for: " + f.getName(), e);
        }
        return -1;
    }

    /**
     * Fallback: Scans MP3 frames and sums up duration.
     * Works for VBR and files with invalid headers.
     * 
     * @param file the MP3 file
     * @return duration in seconds
     */
    private static int estimateByFrames(File file) {
        try (BufferedInputStream in = new BufferedInputStream(new FileInputStream(file), 8192)) {
            Bitstream bitstream = new Bitstream(in);
            Header h;
            double totalMs = 0.0;
            int frameCount = 0;
            
            while ((h = bitstream.readFrame()) != null) {
                totalMs += h.ms_per_frame();
                frameCount++;
                bitstream.closeFrame();
            }
            
            if (frameCount > 0) {
                int seconds = (int) Math.round(totalMs / 1000.0);
                LOGGER.info("Scanned " + frameCount + " frames, total: " + totalMs + " ms → " + seconds + " sec");
                return seconds;
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Frame scanning failed for: " + file.getName(), e);
        }
        return -1;
    }
}

