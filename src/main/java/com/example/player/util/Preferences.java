package com.example.player.util;

import com.example.player.db.AppDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility for managing application preferences stored in the database.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public final class Preferences {
    
    private static final Logger LOGGER = Logger.getLogger(Preferences.class.getName());
    
    private static final Map<String, String> cache = new HashMap<>();
    
    private Preferences() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    /**
     * Gets a preference value.
     * 
     * @param key the preference key
     * @param defaultValue the default value if not found
     * @return the preference value
     */
    public static String get(String key, String defaultValue) {
        // Check cache first
        if (cache.containsKey(key)) {
            return cache.get(key);
        }
        
        // Query database
        String sql = "SELECT value FROM app_settings WHERE key = ?";
        
        try (Connection conn = AppDatabase.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, key);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String value = rs.getString("value");
                    cache.put(key, value);
                    return value;
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to get preference: " + key, e);
        }
        
        return defaultValue;
    }
    
    /**
     * Sets a preference value.
     * 
     * @param key the preference key
     * @param value the preference value
     */
    public static void set(String key, String value) {
        String sql = "INSERT OR REPLACE INTO app_settings (key, value) VALUES (?, ?)";
        
        try (Connection conn = AppDatabase.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, key);
            stmt.setString(2, value);
            stmt.executeUpdate();
            
            cache.put(key, value);
            LOGGER.info("Set preference: " + key + " = " + value);
            
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to set preference: " + key, e);
        }
    }
    
    /**
     * Gets a preference value as an integer.
     * 
     * @param key the preference key
     * @param defaultValue the default value if not found
     * @return the preference value as integer
     */
    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(get(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Gets a preference value as a float.
     * 
     * @param key the preference key
     * @param defaultValue the default value if not found
     * @return the preference value as float
     */
    public static float getFloat(String key, float defaultValue) {
        try {
            return Float.parseFloat(get(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Gets a preference value as a boolean.
     * 
     * @param key the preference key
     * @param defaultValue the default value if not found
     * @return the preference value as boolean
     */
    public static boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }
    
    /**
     * Clears the preference cache.
     */
    public static void clearCache() {
        cache.clear();
    }
}

