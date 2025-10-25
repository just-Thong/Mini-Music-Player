package com.example.player.ui.views;

import com.example.player.command.CommandManager;
import com.example.player.config.Constants;
import com.example.player.model.Song;
import com.example.player.service.SongService;
import com.example.player.ui.components.SearchField;
import com.example.player.ui.components.SongTable;
import com.example.player.ui.util.UIUtils;
import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Songs view with search functionality.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class SongsView extends JPanel {
    
    private final SongService songService;
    private final CommandManager commandManager;
    
    private SearchField searchField;
    private SongTable songTable;
    private JLabel countLabel;
    
    public SongsView(CommandManager commandManager) {
        this.commandManager = commandManager;
        this.songService = new SongService();
        
        setLayout(new BorderLayout());
        setBackground(Constants.BG_DARK);
        
        initComponents();
        loadAllSongs();
    }
    
    private void initComponents() {
        // Top panel with search
        JPanel topPanel = new JPanel(new BorderLayout(15, 15));
        topPanel.setBackground(Constants.BG_DARK);
        topPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 20, 30));
        
        // Left side: Title and count
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(Constants.BG_DARK);
        
        JLabel titleLabel = UIUtils.createLabel("🎵 All Songs", 28, true);
        titleLabel.setForeground(Constants.ACCENT_PINK);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        countLabel = UIUtils.createSecondaryLabel("0 songs");
        countLabel.setFont(new Font("Sans-Serif", Font.PLAIN, 14));
        countLabel.setForeground(Constants.TEXT_SECONDARY);
        countLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        leftPanel.add(titleLabel);
        leftPanel.add(Box.createVerticalStrut(5));
        leftPanel.add(countLabel);
        
        // Right side: Search field
        searchField = new SearchField();
        searchField.setPreferredSize(new Dimension(350, 40));
        searchField.setMaximumSize(new Dimension(350, 40));
        searchField.setSearchCallback(this::performSearch);
        
        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.EAST);
        
        // Song table
        songTable = new SongTable(commandManager);
        
        add(topPanel, BorderLayout.NORTH);
        add(songTable, BorderLayout.CENTER);
    }
    
    /**
     * Loads all songs.
     */
    private void loadAllSongs() {
        SwingWorker<List<Song>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Song> doInBackground() {
                return songService.getAllSongs();
            }
            
            @Override
            protected void done() {
                try {
                    List<Song> songs = get();
                    songTable.setSongs(songs);
                    updateCount(songs.size());
                } catch (Exception e) {
                    UIUtils.showError(SongsView.this, "Failed to load songs: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
    
    /**
     * Performs a search.
     * 
     * @param query the search query
     */
    private void performSearch(String query) {
        SwingWorker<List<Song>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Song> doInBackground() {
                return songService.searchSongs(query);
            }
            
            @Override
            protected void done() {
                try {
                    List<Song> songs = get();
                    songTable.setSongs(songs);
                    updateCount(songs.size());
                } catch (Exception e) {
                    UIUtils.showError(SongsView.this, "Search failed: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
    
    /**
     * Updates the song count label.
     * 
     * @param count the number of songs
     */
    private void updateCount(int count) {
        countLabel.setText(count + (count == 1 ? " song" : " songs"));
    }
    
    /**
     * Refreshes the view.
     */
    public void refresh() {
        searchField.clear();
        loadAllSongs();
    }
}

