package com.example.player.ui.views;

import com.example.player.audio.PlayerController;
import com.example.player.command.CommandManager;
import com.example.player.config.Constants;
import com.example.player.model.Song;
import com.example.player.service.SongService;
import com.example.player.ui.components.SongTable;
import com.example.player.ui.util.UIUtils;
import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Home view showing recently added, most played, and favorite songs.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class HomeView extends JPanel {
    
    private final SongService songService;
    private final PlayerController playerController;
    private final CommandManager commandManager;
    
    private SongTable recentlyAddedTable;
    private SongTable mostPlayedTable;
    private SongTable favoritesTable;
    
    public HomeView(CommandManager commandManager) {
        this.commandManager = commandManager;
        this.songService = new SongService();
        this.playerController = PlayerController.getInstance();
        
        setLayout(new BorderLayout());
        setBackground(Constants.BG_DARK);
        
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Constants.BG_DARK);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Constants.BG_DARK);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(Constants.BG_DARK);
        
        JLabel welcomeLabel = UIUtils.createLabel("Welcome to Music Player", 28, true);
        welcomeLabel.setForeground(Constants.TEXT_PRIMARY);
        
        JLabel subtitleLabel = UIUtils.createSecondaryLabel("Start by importing your music collection");
        subtitleLabel.setFont(new Font("Sans-Serif", Font.PLAIN, 14));
        
        titlePanel.add(welcomeLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitleLabel);
        
        com.example.player.ui.util.ColorfulButton importButton = 
            new com.example.player.ui.util.ColorfulButton("📂  Import Music", 
                Constants.ACCENT_PINK, Constants.ACCENT_ORANGE);
        importButton.setFont(new Font("Sans-Serif", Font.BOLD, 16));
        importButton.setPreferredSize(new Dimension(200, 50));
        importButton.addActionListener(e -> showImportDialog());
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(importButton, BorderLayout.EAST);
        
        contentPanel.add(headerPanel);
        contentPanel.add(Box.createVerticalStrut(30));
        
        contentPanel.add(createSectionHeader("Recently Added"));
        recentlyAddedTable = new SongTable(commandManager);
        recentlyAddedTable.setPreferredSize(new Dimension(0, 200));
        contentPanel.add(recentlyAddedTable);
        contentPanel.add(Box.createVerticalStrut(20));
        
        contentPanel.add(createSectionHeader("Most Played"));
        mostPlayedTable = new SongTable(commandManager);
        mostPlayedTable.setPreferredSize(new Dimension(0, 200));
        contentPanel.add(mostPlayedTable);
        contentPanel.add(Box.createVerticalStrut(20));
        
        contentPanel.add(createSectionHeader("Favorites"));
        favoritesTable = new SongTable(commandManager);
        favoritesTable.setPreferredSize(new Dimension(0, 200));
        contentPanel.add(favoritesTable);
        
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JLabel createSectionHeader(String title) {
        JLabel label = UIUtils.createLabel(title, 20, true);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        if (title.contains("Recently")) {
            label.setForeground(Constants.ACCENT_BLUE);
        } else if (title.contains("Most")) {
            label.setForeground(Constants.ACCENT_PINK);
        } else if (title.contains("Favorites")) {
            label.setForeground(Constants.ACCENT_COLOR);
        }
        
        return label;
    }
    
    /**
     * Loads data for all sections.
     */
    public void loadData() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            private List<Song> recentSongs;
            private List<Song> mostPlayedSongs;
            private List<Song> favoriteSongs;
            
            @Override
            protected Void doInBackground() {
                recentSongs = songService.getRecentlyAdded(10);
                mostPlayedSongs = songService.getMostPlayed(10);
                favoriteSongs = songService.getLikedSongs();
                return null;
            }
            
            @Override
            protected void done() {
                recentlyAddedTable.setSongs(recentSongs);
                mostPlayedTable.setSongs(mostPlayedSongs);
                favoritesTable.setSongs(favoriteSongs);
            }
        };
        worker.execute();
    }
    
    /**
     * Refreshes all data.
     */
    public void refresh() {
        loadData();
    }
    
    /**
     * Shows the import music dialog.
     */
    private void showImportDialog() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Music Folder to Import");
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY        );
        
        String lastFolder = com.example.player.util.Preferences.get(
            Constants.SETTING_LAST_SCAN_FOLDER,
            System.getProperty("user.home")
        );
        fileChooser.setCurrentDirectory(new java.io.File(lastFolder));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File selectedFolder = fileChooser.getSelectedFile();
            com.example.player.util.Preferences.set(
                Constants.SETTING_LAST_SCAN_FOLDER, 
                selectedFolder.getAbsolutePath()
            );
            
            performScan(selectedFolder);
        }
    }
    
    /**
     * Performs music folder scan.
     */
    private void performScan(java.io.File folder) {
        JDialog progressDialog = new JDialog((java.awt.Frame) SwingUtilities.getWindowAncestor(this), 
                                             "Importing Music", true);
        progressDialog.setLayout(new BorderLayout(10, 10));
        progressDialog.setSize(400, 150);
        progressDialog.setLocationRelativeTo(this);
        
        JLabel statusLabel = UIUtils.createLabel("Scanning folder: " + folder.getName(), 14, false);
        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(Constants.ACCENT_COLOR);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contentPanel.add(statusLabel);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(progressBar);
        
        progressDialog.add(contentPanel);
        
        SwingWorker<List<Song>, Integer> worker = new SwingWorker<>() {
            @Override
            protected List<Song> doInBackground() {
                com.example.player.service.ScanService scanService = 
                    new com.example.player.service.ScanService();
                return scanService.scanFolder(folder, (current, total) -> {
                    int percent = (int) ((current / (float) total) * 100);
                    publish(percent);
                });
            }
            
            @Override
            protected void process(java.util.List<Integer> chunks) {
                int latest = chunks.get(chunks.size() - 1);
                progressBar.setValue(latest);
                statusLabel.setText("Importing: " + latest + "%");
            }
            
            @Override
            protected void done() {
                try {
                    List<Song> importedSongs = get();
                    progressDialog.dispose();
                    
                    if (importedSongs != null && !importedSongs.isEmpty()) {
                        com.example.player.command.ImportSongsCommand command = 
                            new com.example.player.command.ImportSongsCommand(songService, importedSongs);
                        commandManager.executeCommand(command);
                        
                        UIUtils.showInfo(HomeView.this, 
                            "✅ Import Complete!\n\n" +
                            "Successfully imported " + importedSongs.size() + " songs.\n\n" +
                            "💡 Tip: Use Edit → Undo (Ctrl+Z) to remove imported songs.");
                    } else {
                        UIUtils.showInfo(HomeView.this, 
                            "No new songs found in selected folder.");
                    }
                    
                    loadData();
                    
                } catch (Exception e) {
                    progressDialog.dispose();
                    UIUtils.showError(HomeView.this, 
                        "❌ Import Failed\n\n" + e.getMessage());
                }
            }
        };
        
        worker.execute();
        progressDialog.setVisible(true);
    }
}

