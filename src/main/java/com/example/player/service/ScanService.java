package com.example.player.service;

import com.example.player.model.Song;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.images.Artwork;
import javax.swing.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service for scanning music folders and extracting metadata.
 * Uses JAudioTagger to read MP3 tags.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class ScanService {
    
    private static final Logger LOGGER = Logger.getLogger(ScanService.class.getName());
    
    private final SongService songService;
    
    public ScanService() {
        this.songService = new SongService();
    }
    
    /**
     * Scans a folder for MP3 files and imports them into the database.
     * This is a long-running operation and should be executed on a background thread.
     * 
     * @param folder the folder to scan
     * @param progressCallback callback to report progress (song count)
     * @return list of imported songs
     */
    public List<Song> scanFolder(File folder, ProgressCallback progressCallback) {
        List<Song> importedSongs = new ArrayList<>();
        List<File> mp3Files = findMP3Files(folder);
        
        LOGGER.info("Found " + mp3Files.size() + " MP3 files in " + folder.getAbsolutePath());
        
        int count = 0;
        for (File file : mp3Files) {
            try {
                Song song = extractMetadata(file);
                if (song != null) {
                    Song added = songService.addSong(song);
                    if (added != null) {
                        importedSongs.add(added);
                    }
                }
                
                count++;
                if (progressCallback != null) {
                    progressCallback.onProgress(count, mp3Files.size());
                }
                
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Failed to process file: " + file.getAbsolutePath(), e);
            }
        }
        
        LOGGER.info("Imported " + importedSongs.size() + " songs");
        return importedSongs;
    }
    
    /**
     * Recursively finds all MP3 files in a folder.
     * 
     * @param folder the folder to search
     * @return list of MP3 files
     */
    private List<File> findMP3Files(File folder) {
        List<File> mp3Files = new ArrayList<>();
        
        if (!folder.exists() || !folder.isDirectory()) {
            return mp3Files;
        }
        
        File[] files = folder.listFiles();
        if (files == null) {
            return mp3Files;
        }
        
        for (File file : files) {
            if (file.isDirectory()) {
                mp3Files.addAll(findMP3Files(file));
            } else if (file.getName().toLowerCase().endsWith(".mp3")) {
                mp3Files.add(file);
            }
        }
        
        return mp3Files;
    }
    
    /**
     * Extracts metadata from an MP3 file using JAudioTagger + DurationReader.
     * 
     * @param file the MP3 file
     * @return a Song object with extracted metadata
     */
    private Song extractMetadata(File file) {
        try {
            LOGGER.info("Reading metadata from: " + file.getName());
            
            AudioFile audioFile = AudioFileIO.read(file);
            Tag tag = audioFile.getTag();
            
            String title = tag != null ? tag.getFirst(FieldKey.TITLE) : "";
            String artist = tag != null ? tag.getFirst(FieldKey.ARTIST) : "";
            String album = tag != null ? tag.getFirst(FieldKey.ALBUM) : "";
            
            if (title == null || title.isBlank()) {
                title = file.getName().replaceFirst("\\.mp3$", "");
            }
            
            // Use DurationReader for accurate duration (handles VBR)
            int duration = com.example.player.audio.DurationReader.readSeconds(file);
            
            LOGGER.info("Extracted - Title: " + title + ", Duration: " + duration + "s, Path: " + file.getAbsolutePath());
            
            Song song = new Song(file.getAbsolutePath(), title, artist, album, duration);
            
            if (tag != null && tag.getFirstArtwork() != null) {
                try {
                    Artwork artwork = tag.getFirstArtwork();
                    song.setArtwork(artwork.getBinaryData());
                    LOGGER.info("Artwork extracted successfully");
                } catch (Exception e) {
                    LOGGER.log(Level.FINE, "Failed to extract artwork", e);
                }
            }
            
            return song;
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "❌ METADATA EXTRACTION FAILED for: " + file.getAbsolutePath(), e);
            
            // Fallback: Create song with DurationReader only
            String title = file.getName().replaceFirst("\\.mp3$", "");
            int duration = com.example.player.audio.DurationReader.readSeconds(file);
            
            LOGGER.warning("⚠️ Creating fallback song: " + title + " (" + duration + "s)");
            
            return new Song(file.getAbsolutePath(), title, "Unknown Artist", "Unknown Album", duration);
        }
    }
    
    /**
     * Callback interface for progress reporting.
     */
    @FunctionalInterface
    public interface ProgressCallback {
        void onProgress(int current, int total);
    }
}

