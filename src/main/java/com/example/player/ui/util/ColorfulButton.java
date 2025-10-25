package com.example.player.ui.util;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Beautiful button with gradient background and glow effects.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class ColorfulButton extends JButton {
    
    private Color gradientStart;
    private Color gradientEnd;
    private boolean isHovered = false;
    private int cornerRadius = 12;
    
    public ColorfulButton(String text, Color gradientStart, Color gradientEnd) {
        super(text);
        this.gradientStart = gradientStart;
        this.gradientEnd = gradientEnd;
        
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setForeground(Color.WHITE);
        setFont(new Font("Sans-Serif", Font.BOLD, 14));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        
        // Hover listener
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                isHovered = true;
                repaint();
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                isHovered = false;
                repaint();
            }
        });
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int width = getWidth();
        int height = getHeight();
        
        // Glow effect when hovered
        if (isHovered) {
            g2d.setColor(new Color(gradientEnd.getRed(), gradientEnd.getGreen(), 
                                  gradientEnd.getBlue(), 100));
            g2d.fill(new RoundRectangle2D.Float(2, 2, width - 4, height - 4, 
                                               cornerRadius + 4, cornerRadius + 4));
        }
        
        // Gradient background
        GradientPaint gp = new GradientPaint(0, 0, gradientStart, 
                                             width, height, gradientEnd);
        g2d.setPaint(gp);
        g2d.fill(new RoundRectangle2D.Float(0, 0, width, height, 
                                           cornerRadius, cornerRadius));
        
        // Highlight effect
        if (isHovered) {
            g2d.setColor(new Color(255, 255, 255, 30));
            g2d.fill(new RoundRectangle2D.Float(0, 0, width, height / 2, 
                                               cornerRadius, cornerRadius));
        }
        
        g2d.dispose();
        
        super.paintComponent(g);
    }
}

