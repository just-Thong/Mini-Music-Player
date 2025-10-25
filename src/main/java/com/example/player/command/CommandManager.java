package com.example.player.command;

import java.util.Stack;
import java.util.logging.Logger;

/**
 * Manages command execution, undo, and redo.
 * 
 * <p><b>Design Pattern:</b> Command - manages command history.</p>
 * 
 * @author Mini Music Player Team
 * @version 1.0
 */
public class CommandManager {
    
    private static final Logger LOGGER = Logger.getLogger(CommandManager.class.getName());
    
    private final Stack<Command> undoStack;
    private final Stack<Command> redoStack;
    
    public CommandManager() {
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
    }
    
    /**
     * Executes a command and adds it to the undo stack.
     * 
     * @param command the command to execute
     * @return true if execution was successful
     */
    public boolean executeCommand(Command command) {
        if (command.execute()) {
            undoStack.push(command);
            redoStack.clear(); // Clear redo stack after new command
            LOGGER.info("Executed: " + command.getDescription());
            return true;
        }
        return false;
    }
    
    /**
     * Undoes the last command.
     * 
     * @return true if undo was successful
     */
    public boolean undo() {
        if (canUndo()) {
            Command command = undoStack.pop();
            if (command.undo()) {
                redoStack.push(command);
                LOGGER.info("Undone: " + command.getDescription());
                return true;
            } else {
                undoStack.push(command); // Put it back if undo failed
            }
        }
        return false;
    }
    
    /**
     * Redoes the last undone command.
     * 
     * @return true if redo was successful
     */
    public boolean redo() {
        if (canRedo()) {
            Command command = redoStack.pop();
            if (command.execute()) {
                undoStack.push(command);
                LOGGER.info("Redone: " + command.getDescription());
                return true;
            } else {
                redoStack.push(command); // Put it back if redo failed
            }
        }
        return false;
    }
    
    /**
     * Checks if undo is available.
     * 
     * @return true if can undo
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }
    
    /**
     * Checks if redo is available.
     * 
     * @return true if can redo
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
    
    /**
     * Gets the description of the next command to undo.
     * 
     * @return the undo command description, or null if none
     */
    public String getUndoDescription() {
        return canUndo() ? undoStack.peek().getDescription() : null;
    }
    
    /**
     * Gets the description of the next command to redo.
     * 
     * @return the redo command description, or null if none
     */
    public String getRedoDescription() {
        return canRedo() ? redoStack.peek().getDescription() : null;
    }
    
    /**
     * Clears all command history.
     */
    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}

