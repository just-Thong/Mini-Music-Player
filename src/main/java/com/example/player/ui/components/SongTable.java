package com.example.player.ui.components;

import com.example.player.audio.PlayerController;
import com.example.player.command.CommandManager;
import com.example.player.command.ToggleLikeSongCommand;
import com.example.player.config.Constants;
import com.example.player.model.Song;
import com.example.player.service.SongService;
import com.example.player.ui.util.Icons;
import com.example.player.util.ImageUtil;
import com.example.player.util.TimeFmt;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Table component for displaying songs.
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class SongTable extends JPanel {
    
    private final JTable table;
    private final SongTableModel tableModel;
    private final PlayerController playerController;
    private final SongService songService;
    private final CommandManager commandManager;
    
    public SongTable(CommandManager commandManager) {
        this.commandManager = commandManager;
        this.playerController = PlayerController.getInstance();
        this.songService = new SongService();
        this.tableModel = new SongTableModel();
        this.table = new JTable(tableModel);
        
        setLayout(new BorderLayout());
        initTable();
    }
    
    private void initTable() {
        table.setBackground(Constants.BG_DARK_LIGHT);
        table.setForeground(Constants.TEXT_PRIMARY);
        table.setSelectionBackground(Constants.BG_HOVER);
        table.setSelectionForeground(Constants.TEXT_PRIMARY);
        table.setRowHeight(50);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        
        // Column widths
        TableColumn likeCol = table.getColumnModel().getColumn(0);
        likeCol.setPreferredWidth(50);
        likeCol.setMaxWidth(50);
        
        TableColumn artworkCol = table.getColumnModel().getColumn(1);
        artworkCol.setPreferredWidth(60);
        artworkCol.setMaxWidth(60);
        
        TableColumn deleteCol = table.getColumnModel().getColumn(7);
        deleteCol.setPreferredWidth(50);
        deleteCol.setMaxWidth(50);
        
        // Custom renderer for artwork
        artworkCol.setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                if (value instanceof ImageIcon icon) {
                    JLabel label = new JLabel(icon);
                    label.setHorizontalAlignment(CENTER);
                    if (isSelected) {
                        label.setBackground(table.getSelectionBackground());
                        label.setOpaque(true);
                    }
                    return label;
                }
                return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            }
        });
        
        // Custom renderer for like column
        likeCol.setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = new JLabel();
                boolean liked = (Boolean) value;
                label.setIcon(Icons.createHeartIcon(16, 
                    liked ? Constants.ACCENT_COLOR : Constants.TEXT_SECONDARY, liked));
                label.setHorizontalAlignment(CENTER);
                if (isSelected) {
                    label.setBackground(table.getSelectionBackground());
                    label.setOpaque(true);
                }
                return label;
            }
        });
        
        // Custom renderer for delete column
        deleteCol.setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = new JLabel("🗑️");
                label.setFont(new Font("Sans-Serif", Font.PLAIN, 16));
                label.setHorizontalAlignment(CENTER);
                label.setForeground(Constants.ACCENT_ORANGE);
                label.setCursor(new Cursor(Cursor.HAND_CURSOR));
                if (isSelected) {
                    label.setBackground(table.getSelectionBackground());
                    label.setOpaque(true);
                }
                return label;
            }
        });
        
        // Click listeners
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                
                if (row >= 0) {
                    Song song = tableModel.getSongAt(row);
                    
                    if (col == 0) {
                        // Like column clicked
                        ToggleLikeSongCommand command = new ToggleLikeSongCommand(songService, song);
                        commandManager.executeCommand(command);
                        tableModel.fireTableRowsUpdated(row, row);
                    } else if (col == 7) {
                        // Delete column clicked
                        deleteSong(song, row);
                    } else if (e.getClickCount() == 2 && col != 0 && col != 7) {
                        // Double-click to play (not on like or delete column)
                        List<Song> allSongs = tableModel.getAllSongs();
                        playerController.playQueue(allSongs, row);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(Constants.BG_DARK_LIGHT);
        scrollPane.getViewport().setBackground(Constants.BG_DARK_LIGHT);
        scrollPane.setBorder(null);
        
        add(scrollPane, BorderLayout.CENTER);
    }
    
    /**
     * Sets the songs to display.
     * 
     * @param songs the songs
     */
    public void setSongs(List<Song> songs) {
        tableModel.setSongs(songs);
    }
    
    /**
     * Refreshes the table.
     */
    public void refresh() {
        tableModel.fireTableDataChanged();
    }
    
    /**
     * Deletes a song with confirmation.
     */
    private void deleteSong(Song song, int row) {
        String message = "Are you sure you want to delete this song?\n\n" +
                        "Title: " + song.getDisplayName() + "\n" +
                        "Artist: " + song.getDisplayArtist() + "\n\n" +
                        "⚠️ This will remove the song from the database only.\n" +
                        "The MP3 file will NOT be deleted from your computer.";
        
        int choice = JOptionPane.showConfirmDialog(
            this,
            message,
            "Delete Song from Library",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
                @Override
                protected Boolean doInBackground() {
                    return songService.deleteSong(song.getId());
                }
                
                @Override
                protected void done() {
                    try {
                        boolean success = get();
                        if (success) {
                            tableModel.removeSong(row);
                            JOptionPane.showMessageDialog(
                                SongTable.this,
                                "✅ Song removed from library successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                            );
                        } else {
                            JOptionPane.showMessageDialog(
                                SongTable.this,
                                "❌ Failed to delete song from database.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                            );
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(
                            SongTable.this,
                            "❌ Error: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            };
            worker.execute();
        }
    }
    
    /**
     * Table model for songs with delete column.
     */
    private static class SongTableModel extends AbstractTableModel {
        
        private final String[] columnNames = {"♡", "🎵", "Title", "Artist", "Album", "Duration", "Plays", "🗑️"};
        private List<Song> songs = new ArrayList<>();
        
        public void setSongs(List<Song> songs) {
            this.songs = new ArrayList<>(songs);
            fireTableDataChanged();
        }
        
        public List<Song> getAllSongs() {
            return new ArrayList<>(songs);
        }
        
        public Song getSongAt(int row) {
            return songs.get(row);
        }
        
        public void removeSong(int row) {
            if (row >= 0 && row < songs.size()) {
                songs.remove(row);
                fireTableRowsDeleted(row, row);
            }
        }
        
        @Override
        public int getRowCount() {
            return songs.size();
        }
        
        @Override
        public int getColumnCount() {
            return columnNames.length;
        }
        
        @Override
        public String getColumnName(int column) {
            return columnNames[column];
        }
        
        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Song song = songs.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> song.isLiked();
                case 1 -> {
                    if (song.getArtwork() != null) {
                        yield ImageUtil.bytesToIcon(song.getArtwork(), 
                            Constants.ARTWORK_SIZE, Constants.ARTWORK_SIZE);
                    }
                    yield ImageUtil.createPlaceholder(Constants.ARTWORK_SIZE, 
                        Constants.ARTWORK_SIZE, Constants.BG_DARK);
                }
                case 2 -> song.getDisplayName();
                case 3 -> song.getDisplayArtist();
                case 4 -> song.getDisplayAlbum();
                case 5 -> TimeFmt.format(song.getDurationSec());
                case 6 -> song.getPlayCount();
                case 7 -> "🗑️"; // Delete icon
                default -> "";
            };
        }
        
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return switch (columnIndex) {
                case 0 -> Boolean.class;
                case 1 -> ImageIcon.class;
                case 6 -> Integer.class;
                case 7 -> String.class; // Delete icon
                default -> String.class;
            };
        }
    }
}

