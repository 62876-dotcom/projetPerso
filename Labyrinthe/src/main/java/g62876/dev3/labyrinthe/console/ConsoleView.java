package g62876.dev3.labyrinthe.console;

import g62876.dev3.labyrinthe.model.*;

import java.util.List;
import java.util.Set;

/**
 * Utilitaires d'affichage g62876.dev3.labyrinthe.console pour le plateau.
 */
public final class ConsoleView {

    private ConsoleView() {
    }

    /**
     * Affiche le plateau avec les joueurs.
     *
     * @param board   plateau
     * @param players liste des joueurs
     */
    public static void printBoard(Board board, List<Player> players) {
        if (board == null) {
            System.out.println("[Plateau non initialisé]");
            return;
        }

        System.out.println("\n  0 1 2 3 4 5 6");
        for (int r = 0; r < Board.SIZE; r++) {
            System.out.print(r + " ");
            for (int c = 0; c < Board.SIZE; c++) {
                Position pos = new Position(r, c);
                Player playerHere = findPlayerAt(players, pos);

                if (playerHere != null) {
                    // Afficher le joueur
                    System.out.print(getPlayerSymbol(playerHere) + " ");
                } else {
                    // Afficher la tuile
                    Tile tile = board.getTile(pos);
                    System.out.print(getTileSymbol(tile) + " ");
                }
            }
            System.out.println();
        }
    }

    /**
     * Affiche les positions atteignables.
     *
     * @param positions ensemble de positions
     */
    public static void printReachable(Set<Position> positions) {
        if (positions.isEmpty()) {
            System.out.println("Aucune position atteignable");
            return;
        }
        System.out.print("Positions atteignables : ");
        for (Position pos : positions) {
            System.out.print(pos + " ");
        }
        System.out.println();
    }

    private static Player findPlayerAt(List<Player> players, Position pos) {
        for (Player p : players) {
            if (p.getPosition().equals(pos)) {
                return p;
            }
        }
        return null;
    }

    private static String getPlayerSymbol(Player player) {
        return switch (player.getColor()) {
            case RED -> "R";
            case YELLOW -> "Y";
            case GREEN -> "G";
            case BLUE -> "B";
        };
    }

    private static String getTileSymbol(Tile tile) {
        if (tile == null) {
            return ".";
        }

        if (tile.hasTreasure()) {
            return "*"; // Tuile avec trésor
        }

        return switch (tile.getShape()) {
            case I -> "I";
            case L -> "L";
            case T -> "T";
        };
    }
}
