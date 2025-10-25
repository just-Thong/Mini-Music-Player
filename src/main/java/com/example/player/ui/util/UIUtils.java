package com.example.player.ui.util;

import com.example.player.config.Constants;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * UI utility methods for creating consistent components.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public final class UIUtils {
    
    private UIUtils() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    /**
     * Creates a styled button with Spotify-like appearance.
     * 
     * @param text the button text
     * @return a styled JButton
     */
    public static JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Sans-Serif", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(Constants.ACCENT_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(Constants.ACCENT_COLOR.brighter());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Constants.ACCENT_COLOR);
            }
        });
        
        return button;
    }
    
    /**
     * Creates an icon button (for player controls).
     * 
     * @param icon the button icon
     * @return a styled JButton
     */
    public static JButton createIconButton(Icon icon) {
        JButton button = new JButton(icon);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            private Color originalForeground;
            
            @Override
            public void mouseEntered(MouseEvent e) {
                originalForeground = button.getForeground();
                button.setForeground(Constants.ACCENT_COLOR);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(originalForeground);
            }
        });
        
        return button;
    }
    
    /**
     * Creates a search field with rounded corners.
     * 
     * @param placeholder the placeholder text
     * @return a styled JTextField
     */
    public static JTextField createSearchField(String placeholder) {
        JTextField field = new JTextField(placeholder);
        field.setFont(new Font("Sans-Serif", Font.PLAIN, 14));
        field.setForeground(Constants.TEXT_SECONDARY);
        field.setBackground(Constants.BG_CARD);
        field.setBorder(new EmptyBorder(8, 12, 8, 12));
        
        // Clear placeholder on focus
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Constants.TEXT_PRIMARY);
                }
            }
            
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(Constants.TEXT_SECONDARY);
                }
            }
        });
        
        return field;
    }
    
    /**
     * Creates a styled label.
     * 
     * @param text the label text
     * @param fontSize the font size
     * @param bold whether to use bold font
     * @return a styled JLabel
     */
    public static JLabel createLabel(String text, int fontSize, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Sans-Serif", bold ? Font.BOLD : Font.PLAIN, fontSize));
        label.setForeground(Constants.TEXT_PRIMARY);
        return label;
    }
    
    /**
     * Creates a secondary (muted) label.
     * 
     * @param text the label text
     * @return a styled JLabel
     */
    public static JLabel createSecondaryLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Sans-Serif", Font.PLAIN, 12));
        label.setForeground(Constants.TEXT_SECONDARY);
        return label;
    }
    
    /**
     * Creates a panel with specified background color.
     * 
     * @param backgroundColor the background color
     * @return a styled JPanel
     */
    public static JPanel createPanel(Color backgroundColor) {
        JPanel panel = new JPanel();
        panel.setBackground(backgroundColor);
        return panel;
    }
    
    /**
     * Shows an error dialog.
     * 
     * @param parent the parent component
     * @param message the error message
     */
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Shows an info dialog.
     * 
     * @param parent the parent component
     * @param message the info message
     */
    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Shows a confirmation dialog.
     * 
     * @param parent the parent component
     * @param message the confirmation message
     * @return true if confirmed
     */
    public static boolean showConfirmation(Component parent, String message) {
        int result = JOptionPane.showConfirmDialog(parent, message, "Confirm", 
                                                   JOptionPane.YES_NO_OPTION);
        return result == JOptionPane.YES_OPTION;
    }
}

