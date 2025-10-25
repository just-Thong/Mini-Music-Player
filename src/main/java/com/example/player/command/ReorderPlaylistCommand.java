package com.example.player.command;

import com.example.player.service.PlaylistService;

/**
 * Command to reorder a song in a playlist.
 * 
 * <p><b>Design Pattern:</b> Command implementation.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class ReorderPlaylistCommand implements Command {
    
    private final PlaylistService playlistService;
    private final int playlistId;
    private final int songId;
    private final int oldPosition;
    private final int newPosition;
    
    public ReorderPlaylistCommand(PlaylistService playlistService, int playlistId, 
                                  int songId, int oldPosition, int newPosition) {
        this.playlistService = playlistService;
        this.playlistId = playlistId;
        this.songId = songId;
        this.oldPosition = oldPosition;
        this.newPosition = newPosition;
    }
    
    @Override
    public boolean execute() {
        return playlistService.reorderSong(playlistId, songId, newPosition);
    }
    
    @Override
    public boolean undo() {
        return playlistService.reorderSong(playlistId, songId, oldPosition);
    }
    
    @Override
    public String getDescription() {
        return "Reorder song in playlist";
    }
}

