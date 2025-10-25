package com.example.player.command;

import com.example.player.model.Song;
import com.example.player.service.SongService;

/**
 * Command to toggle the liked status of a song.
 * 
 * <p><b>Design Pattern:</b> Command implementation.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class ToggleLikeSongCommand implements Command {
    
    private final SongService songService;
    private final Song song;
    private final boolean originalLiked;
    
    public ToggleLikeSongCommand(SongService songService, Song song) {
        this.songService = songService;
        this.song = song;
        this.originalLiked = song.isLiked();
    }
    
    @Override
    public boolean execute() {
        songService.toggleLike(song);
        return true;
    }
    
    @Override
    public boolean undo() {
        songService.setLiked(song.getId(), originalLiked);
        song.setLiked(originalLiked);
        return true;
    }
    
    @Override
    public String getDescription() {
        return (originalLiked ? "Unlike" : "Like") + " \"" + song.getDisplayName() + "\"";
    }
}

