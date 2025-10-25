package com.example.player.ui.util;

import com.example.player.config.Constants;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

/**
 * Icon factory for player controls.
 * Creates simple vector icons for buttons.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public final class Icons {
    
    private Icons() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    /**
     * Creates a Play icon.
     * 
     * @param size the icon size
     * @param color the icon color
     * @return a Play icon
     */
    public static Icon createPlayIcon(int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                
                Path2D triangle = new Path2D.Double();
                triangle.moveTo(x, y);
                triangle.lineTo(x + size, y + size / 2.0);
                triangle.lineTo(x, y + size);
                triangle.closePath();
                
                g2.fill(triangle);
                g2.dispose();
            }
            
            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }
    
    /**
     * Creates a Pause icon.
     * 
     * @param size the icon size
     * @param color the icon color
     * @return a Pause icon
     */
    public static Icon createPauseIcon(int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                
                int barWidth = size / 3;
                g2.fillRect(x, y, barWidth, size);
                g2.fillRect(x + size - barWidth, y, barWidth, size);
                
                g2.dispose();
            }
            
            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }
    
    /**
     * Creates a Next/Skip icon.
     * 
     * @param size the icon size
     * @param color the icon color
     * @return a Next icon
     */
    public static Icon createNextIcon(int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                
                Path2D triangle = new Path2D.Double();
                triangle.moveTo(x, y);
                triangle.lineTo(x + size * 0.7, y + size / 2.0);
                triangle.lineTo(x, y + size);
                triangle.closePath();
                g2.fill(triangle);
                
                g2.fillRect(x + (int)(size * 0.7), y, (int)(size * 0.3), size);
                
                g2.dispose();
            }
            
            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }
    
    /**
     * Creates a Previous icon.
     * 
     * @param size the icon size
     * @param color the icon color
     * @return a Previous icon
     */
    public static Icon createPreviousIcon(int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                
                g2.fillRect(x, y, (int)(size * 0.3), size);
                
                Path2D triangle = new Path2D.Double();
                triangle.moveTo(x + size, y);
                triangle.lineTo(x + size * 0.3, y + size / 2.0);
                triangle.lineTo(x + size, y + size);
                triangle.closePath();
                g2.fill(triangle);
                
                g2.dispose();
            }
            
            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }
    
    /**
     * Creates a Heart icon (for Like).
     * 
     * @param size the icon size
     * @param color the icon color
     * @param filled whether the heart is filled
     * @return a Heart icon
     */
    public static Icon createHeartIcon(int size, Color color, boolean filled) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                
                Path2D heart = new Path2D.Double();
                heart.moveTo(x + size / 2.0, y + size * 0.3);
                heart.curveTo(x + size / 2.0, y + size * 0.15, x + size * 0.3, y, x, y + size * 0.3);
                heart.curveTo(x, y + size * 0.5, x + size / 2.0, y + size, x + size / 2.0, y + size);
                heart.curveTo(x + size / 2.0, y + size, x + size, y + size * 0.5, x + size, y + size * 0.3);
                heart.curveTo(x + size * 0.7, y, x + size / 2.0, y + size * 0.15, x + size / 2.0, y + size * 0.3);
                heart.closePath();
                
                if (filled) {
                    g2.fill(heart);
                } else {
                    g2.setStroke(new BasicStroke(2));
                    g2.draw(heart);
                }
                
                g2.dispose();
            }
            
            @Override
            public int getIconWidth() { return size; }
            @Override
            public int getIconHeight() { return size; }
        };
    }
}

