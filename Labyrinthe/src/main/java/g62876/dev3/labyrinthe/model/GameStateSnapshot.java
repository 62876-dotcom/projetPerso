package g62876.dev3.labyrinthe.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Snapshot de l'etat du jeu pour undo/redo.
 */
public class GameStateSnapshot {
    private final Tile[][] gridCopy;
    private final Tile freeTileCopy;
    private final List<PlayerSnapshot> playersState;
    private final int currentPlayerIndex;
    private final boolean hasInserted;

    public GameStateSnapshot(Board board, List<Player> players, int currentPlayerIndex, boolean hasInserted) {
        // Copier la grille
        this.gridCopy = new Tile[Board.SIZE][Board.SIZE];
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Tile tile = board.getTile(new Position(r, c));
                this.gridCopy[r][c] = tile != null ? tile.copy() : null;
            }
        }

        // Copier la tuile libre
        this.freeTileCopy = board.getFreeTile().copy();

        // Copier les etats des joueurs
        this.playersState = new ArrayList<>();
        for (Player p : players) {
            playersState.add(new PlayerSnapshot(p));
        }

        this.currentPlayerIndex = currentPlayerIndex;
        this.hasInserted = hasInserted;
    }

    public Tile[][] getGridCopy() {
        return gridCopy;
    }

    public Tile getFreeTileCopy() {
        return freeTileCopy;
    }

    public List<PlayerSnapshot> getPlayersState() {
        return playersState;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public boolean hasInserted() {
        return hasInserted;
    }

    /**
     * Snapshot d'un joueur.
     */
    public static class PlayerSnapshot {
        private final Position position;
        private final int completedObjectives;

        public PlayerSnapshot(Player player) {
            this.position = player.getPosition();
            this.completedObjectives = player.getCompletedObjectives();
        }

        public Position getPosition() {
            return position;
        }

        public int getCompletedObjectives() {
            return completedObjectives;
        }
    }
}
