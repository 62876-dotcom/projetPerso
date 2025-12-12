package g62876.dev3.labyrinthe.controller;

import g62876.dev3.labyrinthe.model.command.Command;
import java.util.Stack;

/**
 * Gestionnaire d'historique des commandes pour Undo/Redo.
 */
public class CommandHistory {
    private final Stack<Command> undoStack;
    private final Stack<Command> redoStack;
    private final int maxHistorySize;

    public CommandHistory() {
        this(50); // Limite à 50 actions
    }

    public CommandHistory(int maxHistorySize) {
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
        this.maxHistorySize = maxHistorySize;
    }

    /**
     * Enregistre une commande executee.
     */
    public void push(Command command) {
        if (undoStack.size() >= maxHistorySize) {
            undoStack.remove(0); // Supprimer la plus ancienne
        }
        undoStack.push(command);
        redoStack.clear(); // Annuler le redo quand nouvelle action
    }

    /**
     * Annule la derniere commande.
     */
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        Command command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        return true;
    }

    /**
     * Retablit la derniere commande annulee.
     */
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        Command command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        return true;
    }

    /**
     * Verifie si undo est possible.
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /**
     * Verifie si redo est possible.
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /**
     * Vide l'historique.
     */
    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }

    /**
     * Retourne la taille de l'historique undo.
     */
    public int getUndoSize() {
        return undoStack.size();
    }
}
