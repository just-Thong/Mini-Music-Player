package com.example.player;

import com.example.player.config.AppConfig;
import com.example.player.ui.AppFrame;
import javax.swing.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Main entry point for Mini Music Player.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class Main {
    
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    
    /**
     * Application entry point.
     * 
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        LOGGER.info("Starting Mini Music Player...");
        
        // Initialize Look and Feel on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                // Setup FlatLaf dark theme
                AppConfig.initializeLookAndFeel();
                
                // Create and show main frame
                AppFrame frame = new AppFrame();
                frame.setVisible(true);
                
                LOGGER.info("Mini Music Player started successfully!");
                
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Failed to start application", e);
                
                JOptionPane.showMessageDialog(null, 
                    "Failed to start application:\n" + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                
                System.exit(1);
            }
        });
    }
}

