package com.example.player.ui.components;

import com.example.player.config.Constants;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.function.Consumer;

/**
 * Search field component with real-time filtering.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class SearchField extends JPanel {
    
    private final JTextField textField;
    private Consumer<String> searchCallback;
    
    public SearchField() {
        setLayout(new BorderLayout());
        setBackground(Constants.BG_CARD);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Constants.ACCENT_COLOR, 2, true),
            BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        
        JLabel iconLabel = new JLabel("🔍");
        iconLabel.setFont(new Font("Sans-Serif", Font.PLAIN, 18));
        iconLabel.setForeground(Constants.ACCENT_BLUE);
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 5));
        
        textField = new JTextField("Search songs...");
        textField.setFont(new Font("Sans-Serif", Font.PLAIN, 14));
        textField.setForeground(Constants.TEXT_SECONDARY);
        textField.setBackground(Constants.BG_CARD);
        textField.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 12));
        textField.setCaretColor(Constants.ACCENT_COLOR);
        
        add(iconLabel, BorderLayout.WEST);
        add(textField, BorderLayout.CENTER);
        
        // Real-time search
        textField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                performSearch();
            }
            
            @Override
            public void removeUpdate(DocumentEvent e) {
                performSearch();
            }
            
            @Override
            public void changedUpdate(DocumentEvent e) {
                performSearch();
            }
            
            private void performSearch() {
                if (searchCallback != null) {
                    SwingUtilities.invokeLater(() -> 
                        searchCallback.accept(textField.getText())
                    );
                }
            }
        });
        
        // Focus effects for border highlight
        textField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (textField.getText().equals("Search songs...")) {
                    textField.setText("");
                    textField.setForeground(Constants.TEXT_PRIMARY);
                }
                // Highlight border on focus with vibrant pink
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Constants.ACCENT_PINK, 3, true),
                    BorderFactory.createEmptyBorder(1, 4, 1, 4)
                ));
            }
            
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (textField.getText().isEmpty()) {
                    textField.setText("Search songs...");
                    textField.setForeground(Constants.TEXT_SECONDARY);
                }
                // Reset border with purple
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Constants.ACCENT_COLOR, 2, true),
                    BorderFactory.createEmptyBorder(2, 5, 2, 5)
                ));
            }
        });
    }
    
    /**
     * Sets the search callback.
     * 
     * @param callback the callback to invoke on text change
     */
    public void setSearchCallback(Consumer<String> callback) {
        this.searchCallback = callback;
    }
    
    /**
     * Gets the current search text.
     * 
     * @return the search text
     */
    public String getText() {
        return textField.getText();
    }
    
    /**
     * Clears the search field.
     */
    public void clear() {
        textField.setText("");
    }
}

