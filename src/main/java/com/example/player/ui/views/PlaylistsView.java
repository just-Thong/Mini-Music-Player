package com.example.player.ui.views;

import com.example.player.command.CommandManager;
import com.example.player.config.Constants;
import com.example.player.model.Playlist;
import com.example.player.service.PlaylistService;
import com.example.player.ui.components.SongTable;
import com.example.player.ui.util.UIUtils;
import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Playlists view for managing playlists.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class PlaylistsView extends JPanel {
    
    private final PlaylistService playlistService;
    private final CommandManager commandManager;
    
    private JList<Playlist> playlistList;
    private DefaultListModel<Playlist> playlistListModel;
    private SongTable songTable;
    private JLabel playlistNameLabel;
    
    private Playlist currentPlaylist;
    
    public PlaylistsView(CommandManager commandManager) {
        this.commandManager = commandManager;
        this.playlistService = new PlaylistService();
        
        setLayout(new BorderLayout());
        setBackground(Constants.BG_DARK);
        
        initComponents();
        loadPlaylists();
    }
    
    private void initComponents() {
        // Left panel: Playlist list
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Constants.BG_DARK);
        leftPanel.setPreferredSize(new Dimension(250, 0));
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Constants.BG_DARK);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = UIUtils.createLabel("Playlists", 18, true);
        JButton newButton = UIUtils.createStyledButton("+ New");
        newButton.addActionListener(e -> createNewPlaylist());
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(newButton, BorderLayout.EAST);
        
        playlistListModel = new DefaultListModel<>();
        playlistList = new JList<>(playlistListModel);
        playlistList.setBackground(Constants.BG_DARK);
        playlistList.setForeground(Constants.TEXT_PRIMARY);
        playlistList.setSelectionBackground(Constants.BG_HOVER);
        playlistList.setFont(new Font("Sans-Serif", Font.PLAIN, 14));
        playlistList.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        playlistList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadPlaylistSongs(playlistList.getSelectedValue());
            }
        });
        
        JScrollPane listScrollPane = new JScrollPane(playlistList);
        listScrollPane.setBorder(null);
        
        leftPanel.add(headerPanel, BorderLayout.NORTH);
        leftPanel.add(listScrollPane, BorderLayout.CENTER);
        
        // Right panel: Songs in selected playlist
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Constants.BG_DARK);
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        topPanel.setBackground(Constants.BG_DARK);
        
        playlistNameLabel = UIUtils.createLabel("Select a playlist", 20, true);
        topPanel.add(playlistNameLabel);
        
        songTable = new SongTable(commandManager);
        
        rightPanel.add(topPanel, BorderLayout.NORTH);
        rightPanel.add(songTable, BorderLayout.CENTER);
        
        // Add panels
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(250);
        splitPane.setBorder(null);
        add(splitPane, BorderLayout.CENTER);
    }
    
    /**
     * Loads all playlists.
     */
    private void loadPlaylists() {
        SwingWorker<List<Playlist>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Playlist> doInBackground() {
                return playlistService.getAllPlaylists();
            }
            
            @Override
            protected void done() {
                try {
                    List<Playlist> playlists = get();
                    playlistListModel.clear();
                    for (Playlist playlist : playlists) {
                        playlistListModel.addElement(playlist);
                    }
                } catch (Exception e) {
                    UIUtils.showError(PlaylistsView.this, "Failed to load playlists: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
    
    /**
     * Loads songs for a selected playlist.
     * 
     * @param playlist the playlist
     */
    private void loadPlaylistSongs(Playlist playlist) {
        if (playlist == null) {
            return;
        }
        
        this.currentPlaylist = playlist;
        playlistNameLabel.setText(playlist.getName());
        
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                playlist.setSongs(playlistService.getPlaylistSongs(playlist.getId()));
                return null;
            }
            
            @Override
            protected void done() {
                songTable.setSongs(playlist.getSongs());
            }
        };
        worker.execute();
    }
    
    /**
     * Creates a new playlist.
     */
    private void createNewPlaylist() {
        String name = JOptionPane.showInputDialog(this, "Enter playlist name:", 
                                                  "New Playlist", JOptionPane.PLAIN_MESSAGE);
        if (name != null && !name.trim().isEmpty()) {
            SwingWorker<Playlist, Void> worker = new SwingWorker<>() {
                @Override
                protected Playlist doInBackground() {
                    return playlistService.createPlaylist(name.trim());
                }
                
                @Override
                protected void done() {
                    try {
                        Playlist newPlaylist = get();
                        if (newPlaylist != null) {
                            playlistListModel.addElement(newPlaylist);
                            UIUtils.showInfo(PlaylistsView.this, "Playlist created successfully!");
                        } else {
                            UIUtils.showError(PlaylistsView.this, "Failed to create playlist. Name may already exist.");
                        }
                    } catch (Exception e) {
                        UIUtils.showError(PlaylistsView.this, "Failed to create playlist: " + e.getMessage());
                    }
                }
            };
            worker.execute();
        }
    }
    
    /**
     * Refreshes the view.
     */
    public void refresh() {
        loadPlaylists();
    }
}

