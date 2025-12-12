package g62876.dev3.labyrinthe.model.command;

/**
 * Pattern Command : chaque action du jeu est encapsulee dans un objet Command.
 */
public interface Command {
    /** Execute l'action. */
    void execute();

    /** Annule l'action. */
    void undo();
}
