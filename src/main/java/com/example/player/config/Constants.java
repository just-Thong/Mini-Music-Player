package com.example.player.config;

import java.awt.Color;

/**
 * Application-wide constants.
 * Contains color schemes, dimensions, and configuration values.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public final class Constants {
    
    private Constants() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    // ========== Vibrant Color Scheme ==========
    /** Primary accent color - Vibrant Purple */
    public static final Color ACCENT_COLOR = Color.decode("#9D4EDD");
    
    /** Secondary accent - Bright Pink */
    public static final Color ACCENT_PINK = Color.decode("#FF006E");
    
    /** Tertiary accent - Electric Blue */
    public static final Color ACCENT_BLUE = Color.decode("#3A86FF");
    
    /** Accent Orange */
    public static final Color ACCENT_ORANGE = Color.decode("#FF6B35");
    
    /** Accent Green */
    public static final Color ACCENT_GREEN = Color.decode("#06FFA5");
    
    /** Gradient start - Deep Purple */
    public static final Color GRADIENT_START = Color.decode("#240046");
    
    /** Gradient middle - Dark Purple */
    public static final Color GRADIENT_MID = Color.decode("#5A189A");
    
    /** Gradient end - Bright Purple */
    public static final Color GRADIENT_END = Color.decode("#9D4EDD");
    
    /** Dark background with slight gradient */
    public static final Color BG_DARK = Color.decode("#0D0221");
    
    /** Slightly lighter background */
    public static final Color BG_DARK_LIGHT = Color.decode("#1A0B3E");
    
    /** Card/component background with transparency */
    public static final Color BG_CARD = Color.decode("#1E1537");
    
    /** Hover background - Vibrant */
    public static final Color BG_HOVER = Color.decode("#2E1F47");
    
    /** Text color - primary */
    public static final Color TEXT_PRIMARY = Color.decode("#FFFFFF");
    
    /** Text color - secondary/muted */
    public static final Color TEXT_SECONDARY = Color.decode("#B8B8FF");
    
    /** Border color - Glow effect */
    public static final Color BORDER_COLOR = Color.decode("#7209B7");
    
    /** Glass effect color */
    public static final Color GLASS_COLOR = new Color(157, 78, 221, 30);
    
    // ========== Database ==========
    /** Database file name */
    public static final String DB_NAME = "music_player.db";
    
    /** Application data directory name */
    public static final String APP_DIR = ".mini-music-player";
    
    // ========== UI Dimensions ==========
    /** Sidebar width */
    public static final int SIDEBAR_WIDTH = 230;
    
    /** Player bar height */
    public static final int PLAYER_BAR_HEIGHT = 90;
    
    /** Top bar height */
    public static final int TOP_BAR_HEIGHT = 60;
    
    /** Default window width */
    public static final int WINDOW_WIDTH = 1280;
    
    /** Default window height */
    public static final int WINDOW_HEIGHT = 800;
    
    /** Artwork thumbnail size */
    public static final int ARTWORK_SIZE = 48;
    
    /** Large artwork size (player bar) */
    public static final int ARTWORK_LARGE_SIZE = 64;
    
    // ========== Audio ==========
    /** Player state update interval (milliseconds) */
    public static final int PLAYER_UPDATE_INTERVAL = 200;
    
    /** Default volume (0.0 to 1.0) */
    public static final float DEFAULT_VOLUME = 0.8f;
    
    // ========== Settings Keys ==========
    /** Theme setting key */
    public static final String SETTING_THEME = "theme";
    
    /** Volume setting key */
    public static final String SETTING_VOLUME = "volume";
    
    /** Play mode setting key */
    public static final String SETTING_PLAY_MODE = "play_mode";
    
    /** Last scan folder setting key */
    public static final String SETTING_LAST_SCAN_FOLDER = "last_scan_folder";
    
    // ========== Default Values ==========
    /** Default theme value */
    public static final String DEFAULT_THEME = "dark";
    
    /** Default play mode */
    public static final String DEFAULT_PLAY_MODE = "sequential";
    
    // ========== Application Info ==========
    /** Application name */
    public static final String APP_NAME = "Mini Music Player";
    
    /** Application version */
    public static final String APP_VERSION = "1.0.0";
}

