package g62876.dev3.labyrinthe.controller;

import g62876.dev3.labyrinthe.model.*;

import java.util.*;

/**
 * Snapshot complet de l'etat du jeu pour Undo/Redo.
 */
public class GameSnapshot {
    private final Board boardCopy;
    private final Map<String, PlayerData> playersData;
    private final int currentPlayerIndex;
    private final boolean hasInserted;

    public GameSnapshot(Game game) {
        // Copie profonde du plateau
        this.boardCopy = game.getBoard().copy();

        // Sauvegarde des joueurs (position, score, objectifs)
        this.playersData = new HashMap<>();
        for (Player p : game.getPlayers()) {
            playersData.put(p.getName(), new PlayerData(p));
        }

        this.currentPlayerIndex = game.getCurrentPlayerIndex();
        this.hasInserted = game.hasInserted();
    }

    /**
     * Restaure l'etat dans l'objet Game donne.
     */
    public void restore(Game game) {
        // Restaurer le plateau
        Board currentBoard = game.getBoard();
        Tile[][] grid = currentBoard.getGrid();
        Tile[][] savedGrid = boardCopy.getGrid();

        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                grid[r][c] = savedGrid[r][c] != null ? savedGrid[r][c].copy() : null;
            }
        }

        currentBoard.setFreeTile(boardCopy.getFreeTile().copy());
        currentBoard.setLastInsertion(boardCopy.getLastInsertion());

        // Restaurer les joueurs (dont ta position)
        List<Player> players = game.getPlayersMutable();
        for (Player p : players) {
            PlayerData data = playersData.get(p.getName());
            if (data != null) {
                p.setPosition(data.position);
                p.setCompletedObjectives(data.completedObjectives);
                p.setObjectives(new ArrayDeque<>(data.objectives));
            }
        }

        // Restaurer le joueur courant et le flag d'insertion
        game.setCurrentPlayerIndex(currentPlayerIndex);
        game.setHasInserted(hasInserted);
    }

    /**
     * Donnees d'un joueur a restaurer.
     */
    private static class PlayerData {
        final Position position;
        final int completedObjectives;
        final List<Treasure> objectives;

        PlayerData(Player player) {
            this.position = player.getPosition();
            this.completedObjectives = player.getCompletedObjectives();
            this.objectives = new ArrayList<>(player.getObjectives());
        }
    }
}
