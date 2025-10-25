package com.example.player.command;

/**
 * Command interface for implementing the Command pattern.
 * Supports undo/redo functionality.
 * 
 * <p><b>Design Pattern:</b> Command - defines the contract for executable commands.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public interface Command {
    
    /**
     * Executes the command.
     * 
     * @return true if execution was successful
     */
    boolean execute();
    
    /**
     * Undoes the command.
     * 
     * @return true if undo was successful
     */
    boolean undo();
    
    /**
     * Gets a description of this command.
     * 
     * @return the command description
     */
    String getDescription();
}

