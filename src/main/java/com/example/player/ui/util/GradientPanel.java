package com.example.player.ui.util;

import javax.swing.*;
import java.awt.*;

/**
 * JPanel with gradient background.
 * Creates beautiful color gradients for modern UI.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class GradientPanel extends JPanel {
    
    private Color startColor;
    private Color endColor;
    private boolean isVertical;
    
    /**
     * Creates a gradient panel.
     * 
     * @param startColor the starting color
     * @param endColor the ending color
     * @param isVertical true for vertical gradient, false for horizontal
     */
    public GradientPanel(Color startColor, Color endColor, boolean isVertical) {
        this.startColor = startColor;
        this.endColor = endColor;
        this.isVertical = isVertical;
        setOpaque(false);
    }
    
    /**
     * Creates a vertical gradient panel.
     * 
     * @param startColor the starting color
     * @param endColor the ending color
     */
    public GradientPanel(Color startColor, Color endColor) {
        this(startColor, endColor, true);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        int width = getWidth();
        int height = getHeight();
        
        GradientPaint gp;
        if (isVertical) {
            gp = new GradientPaint(0, 0, startColor, 0, height, endColor);
        } else {
            gp = new GradientPaint(0, 0, startColor, width, 0, endColor);
        }
        
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, width, height);
        g2d.dispose();
    }
    
    /**
     * Sets the gradient colors.
     * 
     * @param startColor the starting color
     * @param endColor the ending color
     */
    public void setGradientColors(Color startColor, Color endColor) {
        this.startColor = startColor;
        this.endColor = endColor;
        repaint();
    }
}

