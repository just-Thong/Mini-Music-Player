package com.example.player.util;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility for image processing.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public final class ImageUtil {
    
    private static final Logger LOGGER = Logger.getLogger(ImageUtil.class.getName());
    
    private ImageUtil() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    /**
     * Converts byte array to ImageIcon with specified dimensions.
     * 
     * @param imageData the image data
     * @param width the target width
     * @param height the target height
     * @return the scaled ImageIcon, or null if conversion fails
     */
    public static ImageIcon bytesToIcon(byte[] imageData, int width, int height) {
        if (imageData == null || imageData.length == 0) {
            return null;
        }
        
        try {
            ByteArrayInputStream bis = new ByteArrayInputStream(imageData);
            BufferedImage image = ImageIO.read(bis);
            
            if (image != null) {
                Image scaled = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to convert bytes to icon", e);
        }
        
        return null;
    }
    
    /**
     * Creates a placeholder image icon with specified dimensions.
     * 
     * @param width the width
     * @param height the height
     * @param backgroundColor the background color
     * @return a placeholder ImageIcon
     */
    public static ImageIcon createPlaceholder(int width, int height, Color backgroundColor) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        
        g2d.setColor(backgroundColor);
        g2d.fillRect(0, 0, width, height);
        
        // Draw musical note symbol
        g2d.setColor(Color.GRAY);
        g2d.setFont(new Font("Sans-Serif", Font.BOLD, height / 2));
        FontMetrics fm = g2d.getFontMetrics();
        String symbol = "♪";
        int x = (width - fm.stringWidth(symbol)) / 2;
        int y = ((height - fm.getHeight()) / 2) + fm.getAscent();
        g2d.drawString(symbol, x, y);
        
        g2d.dispose();
        
        return new ImageIcon(image);
    }
    
    /**
     * Scales an ImageIcon to specified dimensions.
     * 
     * @param icon the original icon
     * @param width the target width
     * @param height the target height
     * @return the scaled ImageIcon
     */
    public static ImageIcon scaleIcon(ImageIcon icon, int width, int height) {
        if (icon == null) {
            return null;
        }
        
        Image scaled = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}

