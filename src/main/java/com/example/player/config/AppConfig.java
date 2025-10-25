package com.example.player.config;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Application configuration and initialization.
 * Handles FlatLaf theme setup and UI customization.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public final class AppConfig {
    
    private static final Logger LOGGER = Logger.getLogger(AppConfig.class.getName());
    
    private AppConfig() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    /**
     * Initializes the application with FlatLaf dark theme and custom colors.
     * Must be called before creating any UI components.
     */
    public static void initializeLookAndFeel() {
        try {
            // Set FlatLaf Dark theme
            FlatDarkLaf.setup();
            
            // Customize FlatLaf colors
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ScrollBar.width", 12);
            UIManager.put("ScrollBar.thumbArc", 6);
            
            // Accent color
            UIManager.put("Component.accentColor", Constants.ACCENT_COLOR);
            UIManager.put("Button.default.background", Constants.ACCENT_COLOR);
            UIManager.put("ProgressBar.foreground", Constants.ACCENT_COLOR);
            
            // Background colors
            UIManager.put("Panel.background", Constants.BG_DARK);
            UIManager.put("Table.background", Constants.BG_DARK_LIGHT);
            UIManager.put("TableHeader.background", Constants.BG_CARD);
            
            // Text colors
            UIManager.put("Label.foreground", Constants.TEXT_PRIMARY);
            UIManager.put("Table.foreground", Constants.TEXT_PRIMARY);
            
            // Selection colors
            UIManager.put("Table.selectionBackground", Constants.BG_HOVER);
            UIManager.put("Table.selectionForeground", Constants.TEXT_PRIMARY);
            
            LOGGER.info("FlatLaf Dark theme initialized successfully");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize Look and Feel", e);
            
            // Fallback to system look and feel
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "Failed to set system Look and Feel", ex);
            }
        }
    }
    
    /**
     * Switches to light theme.
     */
    public static void switchToLightTheme() {
        try {
            FlatLightLaf.setup();
            updateAllWindows();
            LOGGER.info("Switched to light theme");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to switch to light theme", e);
        }
    }
    
    /**
     * Switches to dark theme.
     */
    public static void switchToDarkTheme() {
        try {
            FlatDarkLaf.setup();
            updateAllWindows();
            LOGGER.info("Switched to dark theme");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to switch to dark theme", e);
        }
    }
    
    /**
     * Updates all open windows to reflect theme changes.
     */
    private static void updateAllWindows() {
        for (Window window : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(window);
        }
    }
    
    /**
     * Gets the application data directory.
     * Creates it if it doesn't exist.
     * Uses fixed path: D:\Downloads\2212469_NguyenThanhHuyThong_MusicPlayer\Database
     * 
     * @return the application data directory
     */
    public static File getAppDataDirectory() {
        // Fixed database location
        File appDir = new File("D:\\Downloads\\2212469_NguyenThanhHuyThong_MusicPlayer\\Database");
        
        if (!appDir.exists()) {
            if (appDir.mkdirs()) {
                LOGGER.info("Created app data directory: " + appDir.getAbsolutePath());
            } else {
                LOGGER.warning("Failed to create app data directory: " + appDir.getAbsolutePath());
            }
        }
        
        return appDir;
    }
    
    /**
     * Gets the database file path.
     * 
     * @return the database file
     */
    public static File getDatabaseFile() {
        return new File(getAppDataDirectory(), Constants.DB_NAME);
    }
}

