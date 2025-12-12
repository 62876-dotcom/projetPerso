package g62876.dev3.labyrinthe.model;

/**
 * Énumération des orientations d'une tuile (rotation par 90°).
 */
public enum Orientation {
    NORTH, SOUTH, EAST, WEST;

    /**
     * Effectue une rotation horaire de 90°.
     *
     * @return nouvelle orientation
     */
    public Orientation rotateClockwise() {
        return switch (this) {
            case NORTH -> EAST;
            case EAST -> SOUTH;
            case SOUTH -> WEST;
            case WEST -> NORTH;
        };
    }

    /**
     * Effectue une rotation antihoraire de 90°.
     *
     * @return nouvelle orientation
     */
    public Orientation rotateCounterClockwise() {
        return switch (this) {
            case NORTH -> WEST;
            case WEST -> SOUTH;
            case SOUTH -> EAST;
            case EAST -> NORTH;
        };
    }
}
