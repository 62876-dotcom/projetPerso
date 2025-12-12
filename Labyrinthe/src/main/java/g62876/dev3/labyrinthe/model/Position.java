package g62876.dev3.labyrinthe.model;

/**
 * Position immuable sur le plateau (ligne, colonne).
 */
public record Position(int row, int col) {

    /**
     * Calcule la position adjacente dans une direction.
     *
     * @param direction direction du déplacement
     * @return nouvelle position
     */
    public Position move(Direction direction) {
        return switch (direction) {
            case UP -> new Position(row - 1, col);
            case DOWN -> new Position(row + 1, col);
            case LEFT -> new Position(row, col - 1);
            case RIGHT -> new Position(row, col + 1);
        };
    }

    /**
     * Vérifie si la position est dans les limites du plateau 7x7.
     *
     * @return true si la position est valide
     */
    public boolean isValid() {
        return row >= 0 && row < 7 && col >= 0 && col < 7;
    }
}
