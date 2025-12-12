package g62876.dev3.labyrinthe.model;

import java.util.*;

/**
 * Plateau de jeu 7x7 avec tuile libre.
 */
public class Board {
    public static final int SIZE = 7;

    private final Tile[][] grid;
    private Tile freeTile;
    private Position lastInsertion;

    /**
     * Construit un plateau.
     *
     * @param grid grille de tuiles
     * @param freeTile tuile libre
     */
    public Board(Tile[][] grid, Tile freeTile) {
        if (grid.length != SIZE || grid[0].length != SIZE) {
            throw new IllegalArgumentException("La grille doit être " + SIZE + "x" + SIZE);
        }
        this.grid = grid;
        this.freeTile = freeTile;
        this.lastInsertion = null;
    }

    /**
     * Retourne la tuile à une position donnée.
     *
     * @param position position de la tuile
     * @return tuile à cette position
     */
    public Tile getTile(Position position) {
        if (!isValidPosition(position)) {
            return null;
        }
        return grid[position.row()][position.col()];
    }

    /**
     * Définit la tuile à une position donnée.
     *
     * @param position position
     * @param tile nouvelle tuile
     */
    public void setTile(Position position, Tile tile) {
        if (isValidPosition(position)) {
            grid[position.row()][position.col()] = tile;
        }
    }

    /**
     * Retourne la tuile libre.
     *
     * @return tuile libre
     */
    public Tile getFreeTile() {
        return freeTile;
    }

    /**
     * Définit la tuile libre.
     *
     * @param tile nouvelle tuile libre
     */
    public void setFreeTile(Tile tile) {
        this.freeTile = tile;
    }

    /**
     * Vérifie si une position est valide.
     *
     * @param pos position à vérifier
     * @return true si valide
     */
    private boolean isValidPosition(Position pos) {
        return pos.row() >= 0 && pos.row() < SIZE && pos.col() >= 0 && pos.col() < SIZE;
    }

    /**
     * Vérifie si on peut insérer à cette position.
     *
     * @param position position d'insertion
     * @return true si insertion possible
     */
    public boolean canInsertAt(Position position) {
        int r = position.row();
        int c = position.col();

        // Vérifier que c'est bien sur un bord et sur une position impaire
        boolean isValidBorder =
                (r == 0 || r == SIZE - 1) && (c == 1 || c == 3 || c == 5) ||
                        (c == 0 || c == SIZE - 1) && (r == 1 || r == 3 || r == 5);

        if (!isValidBorder) {
            return false;
        }

        // Empêcher l'insertion à l'opposé de la dernière insertion
        if (lastInsertion != null) {
            if (r == 0 && lastInsertion.row() == SIZE - 1 && c == lastInsertion.col()) return false;
            if (r == SIZE - 1 && lastInsertion.row() == 0 && c == lastInsertion.col()) return false;
            if (c == 0 && lastInsertion.col() == SIZE - 1 && r == lastInsertion.row()) return false;
            if (c == SIZE - 1 && lastInsertion.col() == 0 && r == lastInsertion.row()) return false;
        }

        return true;
    }

    /**
     * Insère la tuile libre à une position.
     *
     * @param position position d'insertion
     */
    public void insertFreeTile(Position position) {
        int r = position.row();
        int c = position.col();

        Tile ejected;

        if (r == 0) { // Insertion depuis le haut
            ejected = grid[SIZE - 1][c];
            for (int i = SIZE - 1; i > 0; i--) {
                grid[i][c] = grid[i - 1][c];
            }
            grid[0][c] = freeTile;
        } else if (r == SIZE - 1) { // Insertion depuis le bas
            ejected = grid[0][c];
            for (int i = 0; i < SIZE - 1; i++) {
                grid[i][c] = grid[i + 1][c];
            }
            grid[SIZE - 1][c] = freeTile;
        } else if (c == 0) { // Insertion depuis la gauche
            ejected = grid[r][SIZE - 1];
            for (int i = SIZE - 1; i > 0; i--) {
                grid[r][i] = grid[r][i - 1];
            }
            grid[r][0] = freeTile;
        } else { // Insertion depuis la droite (c == SIZE - 1)
            ejected = grid[r][0];
            for (int i = 0; i < SIZE - 1; i++) {
                grid[r][i] = grid[r][i + 1];
            }
            grid[r][SIZE - 1] = freeTile;
        }

        freeTile = ejected;
        lastInsertion = position;
    }

    /**
     * Calcule les positions atteignables depuis une position de départ.
     *
     * @param start position de départ
     * @return ensemble des positions atteignables
     */
    public Set<Position> getReachablePositions(Position start) {
        Set<Position> reachable = new HashSet<>();
        Queue<Position> queue = new LinkedList<>();

        queue.add(start);
        reachable.add(start);

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            Tile currentTile = getTile(current);

            if (currentTile == null) continue;

            for (Direction dir : currentTile.getOpenDirections()) {
                Position next = getNextPosition(current, dir);

                if (next != null && !reachable.contains(next)) {
                    Tile nextTile = getTile(next);

                    if (nextTile != null && canMove(current, next, dir)) {
                        reachable.add(next);
                        queue.add(next);
                    }
                }
            }
        }

        return reachable;
    }

    /**
     * Vérifie si on peut se déplacer d'une position à une autre.
     *
     * @param from position de départ
     * @param to position d'arrivée
     * @param dir direction du mouvement
     * @return true si le mouvement est possible
     */
    private boolean canMove(Position from, Position to, Direction dir) {
        Tile fromTile = getTile(from);
        Tile toTile = getTile(to);

        if (fromTile == null || toTile == null) {
            return false;
        }

        // Vérifier que la tuile de départ a une ouverture dans cette direction
        if (!fromTile.getOpenDirections().contains(dir)) {
            return false;
        }

        // Vérifier que la tuile d'arrivée a une ouverture dans la direction opposée
        Direction opposite = getOppositeDirection(dir);
        return toTile.getOpenDirections().contains(opposite);
    }

    /**
     * Retourne la position suivante dans une direction.
     *
     * @param pos position actuelle
     * @param dir direction
     * @return position suivante ou null si hors limites
     */
    private Position getNextPosition(Position pos, Direction dir) {
        int r = pos.row();
        int c = pos.col();

        return switch (dir) {
            case UP -> r > 0 ? new Position(r - 1, c) : null;
            case DOWN -> r < SIZE - 1 ? new Position(r + 1, c) : null;
            case LEFT -> c > 0 ? new Position(r, c - 1) : null;
            case RIGHT -> c < SIZE - 1 ? new Position(r, c + 1) : null;
        };
    }

    /**
     * Retourne la direction opposée.
     *
     * @param dir direction
     * @return direction opposée
     */
    private Direction getOppositeDirection(Direction dir) {
        return switch (dir) {
            case UP -> Direction.DOWN;
            case DOWN -> Direction.UP;
            case LEFT -> Direction.RIGHT;
            case RIGHT -> Direction.LEFT;
        };
    }

    /**
     * Retourne la dernière position d'insertion.
     *
     * @return dernière insertion ou null
     */
    public Position getLastInsertion() {
        return lastInsertion;
    }

    /**
     * Définit la dernière position d'insertion.
     *
     * @param position position d'insertion
     */
    public void setLastInsertion(Position position) {
        this.lastInsertion = position;
    }

    /**
     * Crée une copie profonde du plateau.
     *
     * @return copie du plateau
     */
    public Board copy() {
        Tile[][] gridCopy = new Tile[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                gridCopy[r][c] = grid[r][c] != null ? grid[r][c].copy() : null;
            }
        }
        Board copy = new Board(gridCopy, freeTile.copy());
        copy.setLastInsertion(lastInsertion);
        return copy;
    }

    /**
     * Retourne la grille (pour restauration).
     *
     * @return grille de tuiles
     */
    public Tile[][] getGrid() {
        return grid;
    }
}
