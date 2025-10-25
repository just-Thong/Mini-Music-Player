package com.example.player.util;

/**
 * Utility for time formatting with ms/sec conversions.
 * 
 * Convention:
 * - Database: duration_sec (seconds)
 * - UI sliders: milliseconds
 * - Display: formatted strings
 * 
 * @author Mini Music Player Team
 * @version 1.1.1
 */
public final class TimeFmt {
    
    private TimeFmt() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    /**
     * Converts seconds to milliseconds.
     */
    public static int secToMs(int sec) {
        return sec * 1000;
    }
    
    /**
     * Converts milliseconds to seconds.
     */
    public static int msToSec(int ms) {
        return ms / 1000;
    }
    
    /**
     * Formats milliseconds as "M:SS" or "H:MM:SS".
     * 
     * @param ms the milliseconds
     * @return formatted string
     */
    public static String fmtMs(int ms) {
        if (ms < 0) ms = 0;
        int totalSec = ms / 1000;
        int hours = totalSec / 3600;
        int minutes = (totalSec % 3600) / 60;
        int secs = totalSec % 60;
        
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, secs);
        } else {
            return String.format("%d:%02d", minutes, secs);
        }
    }
    
    /**
     * Formats seconds to MM:SS or HH:MM:SS format.
     * 
     * @param seconds the time in seconds
     * @return formatted time string
     */
    public static String format(int seconds) {
        if (seconds < 0) {
            seconds = 0;
        }
        
        int hours = seconds / 3600;
        int minutes = (seconds % 3600) / 60;
        int secs = seconds % 60;
        
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, secs);
        } else {
            return String.format("%d:%02d", minutes, secs);
        }
    }
    
    /**
     * Formats seconds to a short string (for table display).
     * 
     * @param seconds the time in seconds
     * @return formatted time string
     */
    public static String formatShort(int seconds) {
        return format(seconds);
    }
}

