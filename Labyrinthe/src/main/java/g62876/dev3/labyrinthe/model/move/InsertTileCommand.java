package g62876.dev3.labyrinthe.model.move;

import g62876.dev3.labyrinthe.model.*;
import g62876.dev3.labyrinthe.model.command.Command;

/**
 * Commande pour insérer la tuile libre.
 */
public class InsertTileCommand implements Command {
    private final Board board;
    private final Position insertPosition;
    private Tile previousFreeTile;
    private Tile expelledTile;
    private Position previousLastInsertion;

    public InsertTileCommand(Board board, Position insertPosition) {
        this.board = board;
        this.insertPosition = insertPosition;
    }

    @Override
    public void execute() {
        // Sauvegarder l'état avant l'insertion
        previousFreeTile = board.getFreeTile().copy();
        previousLastInsertion = board.getLastInsertion();

        // Déterminer quelle tuile sera expulsée
        int r = insertPosition.row();
        int c = insertPosition.col();

        if (r == 0) { // Insertion depuis le haut
            expelledTile = board.getTile(new Position(Board.SIZE - 1, c)).copy();
        } else if (r == Board.SIZE - 1) { // Insertion depuis le bas
            expelledTile = board.getTile(new Position(0, c)).copy();
        } else if (c == 0) { // Insertion depuis la gauche
            expelledTile = board.getTile(new Position(r, Board.SIZE - 1)).copy();
        } else { // Insertion depuis la droite
            expelledTile = board.getTile(new Position(r, 0)).copy();
        }

        // Effectuer l'insertion
        board.insertFreeTile(insertPosition);
    }

    @Override
    public void undo() {
        if (expelledTile == null || previousFreeTile == null) {
            return;
        }

        // Restaurer en insérant dans la direction opposée
        Position oppositePosition = getOppositePosition(insertPosition);

        // Sauvegarder la tuile libre actuelle et la remplacer par l'expulsée
        Tile currentFree = board.getFreeTile();
        board.setFreeTile(expelledTile.copy());

        // Insérer à la position opposée
        board.insertFreeTile(oppositePosition);

        // Restaurer la tuile libre précédente
        board.setFreeTile(previousFreeTile.copy());

        // Restaurer la dernière insertion
        board.setLastInsertion(previousLastInsertion);
    }

    /**
     * Retourne la position opposée pour l'annulation.
     */
    private Position getOppositePosition(Position pos) {
        int r = pos.row();
        int c = pos.col();

        if (r == 0) {
            return new Position(Board.SIZE - 1, c);
        } else if (r == Board.SIZE - 1) {
            return new Position(0, c);
        } else if (c == 0) {
            return new Position(r, Board.SIZE - 1);
        } else {
            return new Position(r, 0);
        }
    }
}
