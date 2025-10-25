package com.example.player.ui.components;

import com.example.player.config.Constants;
import com.example.player.ui.util.GradientPanel;
import com.example.player.ui.util.UIUtils;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Left sidebar navigation component with vibrant gradient styling.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class Sidebar extends GradientPanel {
    
    private ActionListener navigationListener;
    private final List<JButton> navButtons = new ArrayList<>();
    private JButton activeButton;
    
    public Sidebar() {
        super(Constants.GRADIENT_START, Constants.GRADIENT_MID, true);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(Constants.SIDEBAR_WIDTH, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 2, Constants.ACCENT_COLOR));
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 25, 20));
        
        JLabel iconLabel = new JLabel("🎵");
        iconLabel.setFont(new Font("Sans-Serif", Font.PLAIN, 40));
        iconLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel titleLabel = new JLabel("Music");
        titleLabel.setFont(new Font("Sans-Serif", Font.BOLD, 24));
        titleLabel.setForeground(Constants.ACCENT_GREEN);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Player");
        subtitleLabel.setFont(new Font("Sans-Serif", Font.BOLD, 24));
        subtitleLabel.setForeground(Constants.ACCENT_PINK);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        headerPanel.add(iconLabel);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setOpaque(false);
        navPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        
        JButton homeBtn = createNavButton("  🏠  Home", "home", Constants.ACCENT_BLUE);
        JButton songsBtn = createNavButton("  🎵  Songs", "songs", Constants.ACCENT_PINK);
        JButton playlistsBtn = createNavButton("  📂  Playlists", "playlists", Constants.ACCENT_ORANGE);
        JButton favoritesBtn = createNavButton("  ❤️   Favorites", "favorites", Constants.ACCENT_COLOR);
        
        navPanel.add(homeBtn);
        navPanel.add(Box.createVerticalStrut(5));
        navPanel.add(songsBtn);
        navPanel.add(Box.createVerticalStrut(5));
        navPanel.add(playlistsBtn);
        navPanel.add(Box.createVerticalStrut(5));
        navPanel.add(favoritesBtn);
        navPanel.add(Box.createVerticalStrut(25));
        
        JSeparator separator = new JSeparator();
        separator.setForeground(Constants.ACCENT_COLOR);
        separator.setBackground(Constants.ACCENT_COLOR);
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        navPanel.add(separator);
        navPanel.add(Box.createVerticalStrut(25));
        
        JButton settingsBtn = createNavButton("  ⚙️   Settings", "settings", Constants.ACCENT_GREEN);
        navPanel.add(settingsBtn);
        
        setActiveButton(homeBtn, Constants.ACCENT_BLUE);
        
        add(headerPanel, BorderLayout.NORTH);
        add(navPanel, BorderLayout.CENTER);
    }
    
    private JButton createNavButton(String text, String command, Color accentColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Sans-Serif", Font.BOLD, 15));
        button.setForeground(Constants.TEXT_PRIMARY);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        button.setActionCommand(command);
        
        navButtons.add(button);
        
        // Colorful hover and click effects
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button != activeButton) {
                    button.setOpaque(true);
                    button.setBackground(new Color(accentColor.getRed(), 
                                                  accentColor.getGreen(), 
                                                  accentColor.getBlue(), 50));
                    button.setForeground(accentColor);
                }
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button != activeButton) {
                    button.setOpaque(false);
                    button.setForeground(Constants.TEXT_PRIMARY);
                }
            }
        });
        
        // Add action listener
        button.addActionListener(e -> {
            setActiveButton(button, accentColor);
            if (navigationListener != null) {
                navigationListener.actionPerformed(e);
            }
        });
        
        return button;
    }
    
    /**
     * Sets the active navigation button with colorful highlight.
     */
    private void setActiveButton(JButton button) {
        setActiveButton(button, Constants.ACCENT_COLOR);
    }
    
    /**
     * Sets the active navigation button with specific accent color.
     */
    private void setActiveButton(JButton button, Color accentColor) {
        // Reset all buttons
        for (JButton btn : navButtons) {
            btn.setForeground(Constants.TEXT_PRIMARY);
            btn.setOpaque(false);
        }
        
        // Highlight active button with vibrant glow
        button.setForeground(accentColor);
        button.setOpaque(true);
        button.setBackground(new Color(accentColor.getRed(), 
                                       accentColor.getGreen(), 
                                       accentColor.getBlue(), 80));
        
        activeButton = button;
    }
    
    /**
     * Sets the navigation action listener.
     * 
     * @param listener the listener
     */
    public void setNavigationListener(ActionListener listener) {
        this.navigationListener = listener;
        // Re-add listeners to existing buttons
        for (JButton button : navButtons) {
            for (ActionListener al : button.getActionListeners()) {
                button.removeActionListener(al);
            }
            button.addActionListener(e -> {
                setActiveButton(button);
                if (navigationListener != null) {
                    navigationListener.actionPerformed(e);
                }
            });
        }
    }
}

