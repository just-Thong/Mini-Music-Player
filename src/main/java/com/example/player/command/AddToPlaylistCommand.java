package com.example.player.command;

import com.example.player.model.Song;
import com.example.player.service.PlaylistService;

/**
 * Command to add a song to a playlist.
 * 
 * <p><b>Design Pattern:</b> Command implementation.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class AddToPlaylistCommand implements Command {
    
    private final PlaylistService playlistService;
    private final int playlistId;
    private final Song song;
    
    public AddToPlaylistCommand(PlaylistService playlistService, int playlistId, Song song) {
        this.playlistService = playlistService;
        this.playlistId = playlistId;
        this.song = song;
    }
    
    @Override
    public boolean execute() {
        return playlistService.addSongToPlaylist(playlistId, song);
    }
    
    @Override
    public boolean undo() {
        return playlistService.removeSongFromPlaylist(playlistId, song.getId());
    }
    
    @Override
    public String getDescription() {
        return "Add \"" + song.getDisplayName() + "\" to playlist";
    }
}

