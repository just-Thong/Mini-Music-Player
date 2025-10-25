package com.example.player.ui.components;

import com.example.player.audio.PlayerController;
import com.example.player.audio.PlayOrderStrategy;
import com.example.player.audio.impl.*;
import com.example.player.config.Constants;
import com.example.player.model.PlayerState;
import com.example.player.model.Song;
import com.example.player.model.observer.PlayerObserver;
import com.example.player.ui.util.GradientPanel;
import com.example.player.ui.util.Icons;
import com.example.player.ui.util.UIUtils;
import com.example.player.util.ImageUtil;
import com.example.player.util.TimeFmt;
import javax.swing.*;
import java.awt.*;

/**
 * Bottom player bar component with vibrant gradient background.
 * Implements Observer pattern to react to player state changes.
 * 
 * <p><b>Design Pattern:</b> Observer - observes PlayerState changes.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class PlayerBar extends GradientPanel implements PlayerObserver {
    
    private final PlayerController playerController;
    
    private JLabel artworkLabel;
    private JLabel titleLabel;
    private JLabel artistLabel;
    
    private JButton playPauseButton;
    private JButton previousButton;
    private JButton nextButton;
    
    private JSlider progressSlider;
    private JLabel currentTimeLabel;
    private JLabel totalTimeLabel;
    
    private JSlider volumeSlider;
    private JComboBox<String> strategyComboBox;
    
    private boolean isUpdatingSlider = false;
    
    public PlayerBar() {
        super(Constants.GRADIENT_END, Constants.GRADIENT_MID, false);
        this.playerController = PlayerController.getInstance();
        
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(0, Constants.PLAYER_BAR_HEIGHT));
        setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, Constants.ACCENT_PINK));
        
        initComponents();
        layoutComponents();
        
        playerController.getPlayerState().addObserver(this);
    }
    
    private void initComponents() {
        artworkLabel = new JLabel(ImageUtil.createPlaceholder(
            Constants.ARTWORK_LARGE_SIZE, 
            Constants.ARTWORK_LARGE_SIZE, 
            Constants.BG_DARK
        ));
        
        titleLabel = UIUtils.createLabel("No song playing", 14, true);
        artistLabel = UIUtils.createSecondaryLabel("Select a song to play");
        
        previousButton = UIUtils.createIconButton(
            Icons.createPreviousIcon(24, Constants.TEXT_PRIMARY)
        );
        previousButton.addActionListener(e -> playerController.previous());
        
        playPauseButton = UIUtils.createIconButton(
            Icons.createPlayIcon(32, Constants.TEXT_PRIMARY)
        );
        playPauseButton.addActionListener(e -> playerController.togglePlayPause());
        
        nextButton = UIUtils.createIconButton(
            Icons.createNextIcon(24, Constants.TEXT_PRIMARY)
        );
        nextButton.addActionListener(e -> playerController.next());
        
        progressSlider = new JSlider(0, 100000, 0);
        progressSlider.setBackground(Constants.BG_CARD);
        progressSlider.addChangeListener(e -> {
            if (!isUpdatingSlider && !progressSlider.getValueIsAdjusting()) {
                int positionMs = progressSlider.getValue();
                playerController.seekMs(positionMs);
            }
        });
        
        currentTimeLabel = UIUtils.createSecondaryLabel("0:00");
        totalTimeLabel = UIUtils.createSecondaryLabel("0:00");
        
        volumeSlider = new JSlider(0, 100, 80);
        volumeSlider.setBackground(Constants.BG_CARD);
        volumeSlider.setPreferredSize(new Dimension(100, 20));
        volumeSlider.addChangeListener(e -> {
            float volume = volumeSlider.getValue() / 100.0f;
            playerController.setVolume(volume);
        });
        
        String[] strategies = {"▶️  Sequential", "🔀  Shuffle", "🔂  Repeat One", "🔁  Repeat All"};
        strategyComboBox = new JComboBox<>(strategies);
        strategyComboBox.setBackground(Constants.BG_DARK);
        strategyComboBox.setForeground(Constants.TEXT_PRIMARY);
        strategyComboBox.setFont(new Font("Sans-Serif", Font.PLAIN, 12));
        strategyComboBox.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        strategyComboBox.addActionListener(e -> {
            String selected = (String) strategyComboBox.getSelectedItem();
            PlayOrderStrategy strategy = switch (selected) {
                case "🔀  Shuffle" -> new ShuffleStrategy();
                case "🔂  Repeat One" -> new RepeatOneStrategy();
                case "🔁  Repeat All" -> new RepeatAllStrategy();
                default -> new SequentialStrategy();
            };
            playerController.setPlayOrderStrategy(strategy);
        });
    }
    
    private void layoutComponents() {
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        leftPanel.setOpaque(false);
        leftPanel.add(artworkLabel);
        
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        infoPanel.add(titleLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(artistLabel);
        leftPanel.add(infoPanel);
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        controlsPanel.setOpaque(false);
        controlsPanel.add(previousButton);
        controlsPanel.add(playPauseButton);
        controlsPanel.add(nextButton);
        centerPanel.add(controlsPanel, BorderLayout.NORTH);
        
        JPanel progressPanel = new JPanel(new BorderLayout(10, 0));
        progressPanel.setOpaque(false);
        currentTimeLabel.setForeground(Constants.ACCENT_GREEN);
        totalTimeLabel.setForeground(Constants.ACCENT_BLUE);
        progressPanel.add(currentTimeLabel, BorderLayout.WEST);
        progressPanel.add(progressSlider, BorderLayout.CENTER);
        progressPanel.add(totalTimeLabel, BorderLayout.EAST);
        centerPanel.add(progressPanel, BorderLayout.CENTER);
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        rightPanel.setOpaque(false);
        JLabel volumeIcon = new JLabel("🔊");
        volumeIcon.setFont(new Font("Sans-Serif", Font.PLAIN, 20));
        rightPanel.add(volumeIcon);
        rightPanel.add(volumeSlider);
        rightPanel.add(strategyComboBox);
        
        add(leftPanel, BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
    }
    
    @Override
    public void onPlayerStateChanged(PlayerState state) {
        Song currentSong = state.getCurrentSong();
        if (currentSong != null) {
            titleLabel.setText(currentSong.getDisplayName());
            artistLabel.setText(currentSong.getDisplayArtist());
            
            if (currentSong.getArtwork() != null) {
                ImageIcon icon = ImageUtil.bytesToIcon(
                    currentSong.getArtwork(), 
                    Constants.ARTWORK_LARGE_SIZE, 
                    Constants.ARTWORK_LARGE_SIZE
                );
                if (icon != null) {
                    artworkLabel.setIcon(icon);
                }
            } else {
                artworkLabel.setIcon(ImageUtil.createPlaceholder(
                    Constants.ARTWORK_LARGE_SIZE, 
                    Constants.ARTWORK_LARGE_SIZE, 
                    Constants.BG_DARK
                ));
            }
        } else {
            titleLabel.setText("No song playing");
            artistLabel.setText("Select a song to play");
            artworkLabel.setIcon(ImageUtil.createPlaceholder(
                Constants.ARTWORK_LARGE_SIZE, 
                Constants.ARTWORK_LARGE_SIZE, 
                Constants.BG_DARK
            ));
        }
        
        if (state.isPlaying()) {
            playPauseButton.setIcon(Icons.createPauseIcon(32, Constants.TEXT_PRIMARY));
        } else {
            playPauseButton.setIcon(Icons.createPlayIcon(32, Constants.TEXT_PRIMARY));
        }
        
        isUpdatingSlider = true;
        
        int durationMs = TimeFmt.secToMs(state.getDurationSec());
        if (durationMs > 0 && progressSlider.getMaximum() != durationMs) {
            progressSlider.setMaximum(durationMs);
        }
        
        int positionMs = state.getPositionMs();
        progressSlider.setValue(Math.min(positionMs, durationMs));
        isUpdatingSlider = false;
        
        currentTimeLabel.setText(TimeFmt.fmtMs(positionMs));
        totalTimeLabel.setText(TimeFmt.fmtMs(durationMs));
        
        volumeSlider.setValue((int) (state.getVolume() * 100));
    }
}

