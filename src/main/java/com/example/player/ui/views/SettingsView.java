package com.example.player.ui.views;

import com.example.player.config.AppConfig;
import com.example.player.config.Constants;
import com.example.player.service.ScanService;
import com.example.player.ui.util.UIUtils;
import com.example.player.util.Preferences;
import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * Settings view for configuring the application.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class SettingsView extends JPanel {
    
    private final ScanService scanService;
    
    private JComboBox<String> themeComboBox;
    private JButton scanButton;
    private JProgressBar scanProgressBar;
    
    private Runnable onScanCompleteCallback;
    
    public SettingsView() {
        this.scanService = new ScanService();
        
        setLayout(new BorderLayout());
        setBackground(Constants.BG_DARK);
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Constants.BG_DARK);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Title
        JLabel titleLabel = UIUtils.createLabel("Settings", 24, true);
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(30));
        
        // Theme selection
        contentPanel.add(createSettingPanel("Theme", createThemeSelector()));
        contentPanel.add(Box.createVerticalStrut(20));
        
        // Scan music folder with better UI
        JPanel scanPanel = new JPanel();
        scanPanel.setLayout(new BoxLayout(scanPanel, BoxLayout.Y_AXIS));
        scanPanel.setBackground(Constants.BG_DARK);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(Constants.BG_DARK);
        
        scanButton = new com.example.player.ui.util.ColorfulButton(
            "📂  Import Music Folder",
            Constants.ACCENT_BLUE,
            Constants.ACCENT_GREEN
        );
        scanButton.setFont(new Font("Sans-Serif", Font.BOLD, 14));
        scanButton.addActionListener(e -> scanMusicFolder());
        
        buttonPanel.add(scanButton);
        
        scanProgressBar = new JProgressBar(0, 100);
        scanProgressBar.setPreferredSize(new Dimension(300, 30));
        scanProgressBar.setStringPainted(true);
        scanProgressBar.setForeground(Constants.ACCENT_COLOR);
        scanProgressBar.setVisible(false);
        
        JLabel infoLabel = UIUtils.createSecondaryLabel("Import MP3 files from a folder on your computer");
        infoLabel.setFont(new Font("Sans-Serif", Font.ITALIC, 12));
        infoLabel.setAlignmentY(Component.TOP_ALIGNMENT);
        
        scanPanel.add(buttonPanel);
        scanPanel.add(Box.createVerticalStrut(5));
        scanPanel.add(infoLabel);
        scanPanel.add(Box.createVerticalStrut(10));
        scanPanel.add(scanProgressBar);
        
        contentPanel.add(createSettingPanel("Music Library", scanPanel));
        contentPanel.add(Box.createVerticalStrut(20));
        
        // App info
        contentPanel.add(createSettingPanel("Version", 
            UIUtils.createSecondaryLabel(Constants.APP_NAME + " v" + Constants.APP_VERSION)));
        
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createSettingPanel(String label, Component component) {
        JPanel panel = new JPanel(new BorderLayout(20, 10));
        panel.setBackground(Constants.BG_DARK);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        
        JLabel labelComponent = UIUtils.createLabel(label, 14, true);
        labelComponent.setPreferredSize(new Dimension(200, 30));
        
        panel.add(labelComponent, BorderLayout.WEST);
        panel.add(component, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JComboBox<String> createThemeSelector() {
        String[] themes = {"Dark", "Light"};
        themeComboBox = new JComboBox<>(themes);
        themeComboBox.setBackground(Constants.BG_CARD);
        themeComboBox.setForeground(Constants.TEXT_PRIMARY);
        
        // Load saved theme
        String savedTheme = Preferences.get(Constants.SETTING_THEME, Constants.DEFAULT_THEME);
        themeComboBox.setSelectedItem(savedTheme.equals("dark") ? "Dark" : "Light");
        
        themeComboBox.addActionListener(e -> {
            String selected = (String) themeComboBox.getSelectedItem();
            if ("Dark".equals(selected)) {
                AppConfig.switchToDarkTheme();
                Preferences.set(Constants.SETTING_THEME, "dark");
            } else {
                AppConfig.switchToLightTheme();
                Preferences.set(Constants.SETTING_THEME, "light");
            }
        });
        
        return themeComboBox;
    }
    
    private void scanMusicFolder() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        
        // Load last scan folder
        String lastFolder = Preferences.get(Constants.SETTING_LAST_SCAN_FOLDER, 
                                           System.getProperty("user.home"));
        fileChooser.setCurrentDirectory(new File(lastFolder));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFolder = fileChooser.getSelectedFile();
            Preferences.set(Constants.SETTING_LAST_SCAN_FOLDER, selectedFolder.getAbsolutePath());
            
            performScan(selectedFolder);
        }
    }
    
    private void performScan(File folder) {
        scanButton.setEnabled(false);
        scanProgressBar.setVisible(true);
        scanProgressBar.setValue(0);
        
        SwingWorker<Integer, Integer> worker = new SwingWorker<>() {
            @Override
            protected Integer doInBackground() {
                return scanService.scanFolder(folder, (current, total) -> {
                    int percent = (int) ((current / (float) total) * 100);
                    publish(percent);
                }).size();
            }
            
            @Override
            protected void process(java.util.List<Integer> chunks) {
                int latest = chunks.get(chunks.size() - 1);
                scanProgressBar.setValue(latest);
            }
            
            @Override
            protected void done() {
                try {
                    int count = get();
                    scanProgressBar.setVisible(false);
                    scanButton.setEnabled(true);
                    
                    UIUtils.showInfo(SettingsView.this, 
                        "Scan complete! Imported " + count + " songs.");
                    
                    if (onScanCompleteCallback != null) {
                        onScanCompleteCallback.run();
                    }
                    
                } catch (Exception e) {
                    scanProgressBar.setVisible(false);
                    scanButton.setEnabled(true);
                    UIUtils.showError(SettingsView.this, 
                        "Scan failed: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
    
    /**
     * Sets the callback to invoke when scan completes.
     * 
     * @param callback the callback
     */
    public void setOnScanCompleteCallback(Runnable callback) {
        this.onScanCompleteCallback = callback;
    }
}

