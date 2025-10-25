package com.example.player.command;

import com.example.player.model.Song;
import com.example.player.service.PlaylistService;

/**
 * Command to remove a song from a playlist.
 * 
 * <p><b>Design Pattern:</b> Command implementation.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class RemoveFromPlaylistCommand implements Command {
    
    private final PlaylistService playlistService;
    private final int playlistId;
    private final Song song;
    private final int originalPosition;
    
    public RemoveFromPlaylistCommand(PlaylistService playlistService, int playlistId, Song song, int originalPosition) {
        this.playlistService = playlistService;
        this.playlistId = playlistId;
        this.song = song;
        this.originalPosition = originalPosition;
    }
    
    @Override
    public boolean execute() {
        return playlistService.removeSongFromPlaylist(playlistId, song.getId());
    }
    
    @Override
    public boolean undo() {
        return playlistService.addSongToPlaylist(playlistId, song);
    }
    
    @Override
    public String getDescription() {
        return "Remove \"" + song.getDisplayName() + "\" from playlist";
    }
}

