package g62876.dev3.labyrinthe.model;

/**
 * Énumération des quatre directions cardinales.
 */
public enum Direction {
    UP, DOWN, LEFT, RIGHT;

    /**
     * Retourne la direction opposée.
     *
     * @return direction opposée
     */
    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
}
