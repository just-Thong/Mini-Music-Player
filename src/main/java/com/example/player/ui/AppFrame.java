package com.example.player.ui;

import com.example.player.audio.PlayerController;
import com.example.player.command.CommandManager;
import com.example.player.config.Constants;
import com.example.player.db.AppDatabase;
import com.example.player.ui.components.PlayerBar;
import com.example.player.ui.components.Sidebar;
import com.example.player.ui.views.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main application frame.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class AppFrame extends JFrame {
    
    private final CommandManager commandManager;
    private final PlayerController playerController;
    
    private Sidebar sidebar;
    private PlayerBar playerBar;
    private JPanel contentPanel;
    
    private HomeView homeView;
    private SongsView songsView;
    private PlaylistsView playlistsView;
    private SongsView favoritesView;
    private SettingsView settingsView;
    
    public AppFrame() {
        this.commandManager = new CommandManager();
        this.playerController = PlayerController.getInstance();
        
        setTitle(Constants.APP_NAME);
        setSize(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
        setupKeyBindings();
        setupMenuBar();
        setupWindowListener();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        com.example.player.ui.util.GradientPanel mainPanel = 
            new com.example.player.ui.util.GradientPanel(
                Constants.BG_DARK, 
                Constants.BG_DARK_LIGHT, 
                true
            );
        mainPanel.setLayout(new BorderLayout());
        setContentPane(mainPanel);
        
        sidebar = new Sidebar();
        sidebar.setNavigationListener(e -> {
            String command = e.getActionCommand();
            System.out.println("Navigation to: " + command);
            navigateTo(command);
        });
        
        contentPanel = new JPanel(new CardLayout());
        contentPanel.setOpaque(false);
        
        homeView = new HomeView(commandManager);
        songsView = new SongsView(commandManager);
        playlistsView = new PlaylistsView(commandManager);
        favoritesView = new SongsView(commandManager) {
        };
        settingsView = new SettingsView();
        settingsView.setOnScanCompleteCallback(this::refreshAllViews);
        
        contentPanel.add(homeView, "home");
        contentPanel.add(songsView, "songs");
        contentPanel.add(playlistsView, "playlists");
        contentPanel.add(favoritesView, "favorites");
        contentPanel.add(settingsView, "settings");
        
        playerBar = new PlayerBar();
        
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        add(playerBar, BorderLayout.SOUTH);
        
        navigateTo("home");
    }
    
    private void navigateTo(String view) {
        CardLayout cardLayout = (CardLayout) contentPanel.getLayout();
        cardLayout.show(contentPanel, view);
        
        switch (view) {
            case "home" -> homeView.refresh();
            case "songs" -> songsView.refresh();
            case "playlists" -> playlistsView.refresh();
            case "favorites" -> favoritesView.refresh();
        }
    }
    
    private void setupKeyBindings() {
        JRootPane rootPane = getRootPane();
        InputMap inputMap = rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = rootPane.getActionMap();
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "playPause");
        actionMap.put("playPause", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                playerController.togglePlayPause();
            }
        });
        
        // Ctrl+Right - Next
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, KeyEvent.CTRL_DOWN_MASK), "next");
        actionMap.put("next", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                playerController.next();
            }
        });
        
        // Ctrl+Left - Previous
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, KeyEvent.CTRL_DOWN_MASK), "previous");
        actionMap.put("previous", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                playerController.previous();
            }
        });
    }
    
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> shutdown());
        fileMenu.add(exitItem);
        
        // Edit menu
        JMenu editMenu = new JMenu("Edit");
        JMenuItem undoItem = new JMenuItem("Undo");
        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, KeyEvent.CTRL_DOWN_MASK));
        undoItem.addActionListener(e -> {
            if (commandManager.undo()) {
                refreshAllViews();
            }
        });
        
        JMenuItem redoItem = new JMenuItem("Redo");
        redoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, KeyEvent.CTRL_DOWN_MASK));
        redoItem.addActionListener(e -> {
            if (commandManager.redo()) {
                refreshAllViews();
            }
        });
        
        editMenu.add(undoItem);
        editMenu.add(redoItem);
        
        // Help menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void setupWindowListener() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                shutdown();
            }
        });
    }
    
    private void refreshAllViews() {
        homeView.refresh();
        songsView.refresh();
        playlistsView.refresh();
        favoritesView.refresh();
    }
    
    private void showAboutDialog() {
        String message = Constants.APP_NAME + " v" + Constants.APP_VERSION + "\n\n" +
                        "A Spotify-like music player built with Java 23 + Swing\n\n" +
                        "Design Patterns:\n" +
                        "• Singleton: AppDatabase, PlayerController\n" +
                        "• Strategy: PlayOrderStrategy (Sequential, Shuffle, Repeat)\n" +
                        "• Observer: PlayerState → UI components\n" +
                        "• Command: Undo/Redo for playlist operations";
        
        JOptionPane.showMessageDialog(this, message, "About", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void shutdown() {
        int choice = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to exit?", 
            "Exit", 
            JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            playerController.shutdown();
            AppDatabase.getInstance().close();
            dispose();
            System.exit(0);
        }
    }
}

