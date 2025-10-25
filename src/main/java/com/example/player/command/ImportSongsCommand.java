package com.example.player.command;

import com.example.player.model.Song;
import com.example.player.service.SongService;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Command for importing songs with undo/redo support.
 * Undo = delete imported songs
 * Redo = re-import songs
 * 
 * @author Mini Music Player Team
 * @version 1.1
 */
public class ImportSongsCommand implements Command {
    
    private static final Logger LOGGER = Logger.getLogger(ImportSongsCommand.class.getName());
    
    private final SongService songService;
    private final List<Song> importedSongs;
    private final List<Integer> songIds;
    
    /**
     * Creates a new ImportSongsCommand.
     * 
     * @param songService the song service
     * @param importedSongs list of songs that were imported
     */
    public ImportSongsCommand(SongService songService, List<Song> importedSongs) {
        this.songService = songService;
        this.importedSongs = new ArrayList<>(importedSongs);
        this.songIds = new ArrayList<>();
        
        // Store IDs
        for (Song song : importedSongs) {
            songIds.add(song.getId());
        }
    }
    
    @Override
    public boolean execute() {
        // Already executed during import
        LOGGER.info("Execute: " + importedSongs.size() + " songs imported");
        return true;
    }
    
    @Override
    public boolean undo() {
        // Delete all imported songs
        LOGGER.info("Undo: Deleting " + songIds.size() + " imported songs");
        
        int deleted = 0;
        for (Integer songId : songIds) {
            if (songService.deleteSong(songId)) {
                deleted++;
            }
        }
        
        LOGGER.info("Undo: Deleted " + deleted + "/" + songIds.size() + " songs");
        return deleted > 0;
    }
    
    @Override
    public String getDescription() {
        return "Import " + importedSongs.size() + " song(s)";
    }
}

