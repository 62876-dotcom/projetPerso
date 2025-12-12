package g62876.dev3.labyrinthe.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Tuile du labyrinthe avec forme, orientation et trésor éventuel.
 */
public class Tile {
    private final Shape shape;
    private Orientation orientation;
    private final Treasure treasure;

    /**
     * Construit une tuile.
     *
     * @param shape forme de la tuile
     * @param orientation orientation initiale
     * @param treasure trésor présent (null si aucun)
     */
    public Tile(Shape shape, Orientation orientation, Treasure treasure) {
        this.shape = shape;
        this.orientation = orientation;
        this.treasure = treasure;
    }

    /**
     * Retourne la forme de la tuile.
     *
     * @return forme
     */
    public Shape getShape() {
        return shape;
    }

    /**
     * Retourne l'orientation de la tuile.
     *
     * @return orientation
     */
    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * Modifie l'orientation de la tuile.
     *
     * @param orientation nouvelle orientation
     */
    public void setOrientation(Orientation orientation) {
        this.orientation = orientation;
    }

    /**
     * Effectue une rotation horaire de la tuile.
     */
    public void rotateClockwise() {
        this.orientation = orientation.rotateClockwise();
    }

    /**
     * Retourne le trésor présent sur la tuile.
     *
     * @return trésor ou null
     */
    public Treasure getTreasure() {
        return treasure;
    }

    /**
     * Indique si la tuile contient un trésor.
     *
     * @return true si un trésor est présent
     */
    public boolean hasTreasure() {
        return treasure != null;
    }

    /**
     * Calcule les directions ouvertes selon la forme et l'orientation.
     *
     * @return ensemble des directions ouvertes
     */
    public Set<Direction> getOpenDirections() {
        Set<Direction> base = EnumSet.noneOf(Direction.class);

        switch (shape) {
            case I -> {
                base.add(Direction.UP);
                base.add(Direction.DOWN);
            }
            case L -> {
                base.add(Direction.UP);
                base.add(Direction.RIGHT);
            }
            case T -> {
                base.add(Direction.UP);
                base.add(Direction.LEFT);
                base.add(Direction.RIGHT);
            }
        }

        // Applique les rotations selon l'orientation
        Set<Direction> rotated = EnumSet.noneOf(Direction.class);
        int rotations = switch (orientation) {
            case NORTH -> 0;
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
        };

        for (Direction dir : base) {
            Direction rotatedDir = dir;
            for (int i = 0; i < rotations; i++) {
                rotatedDir = rotateDirection(rotatedDir);
            }
            rotated.add(rotatedDir);
        }

        return rotated;
    }

    private Direction rotateDirection(Direction dir) {
        return switch (dir) {
            case UP -> Direction.RIGHT;
            case RIGHT -> Direction.DOWN;
            case DOWN -> Direction.LEFT;
            case LEFT -> Direction.UP;
        };
    }

    /**
     * Crée une copie profonde de la tuile.
     *
     * @return copie de la tuile
     */
    public Tile copy() {
        return new Tile(shape, orientation, treasure);
    }
}
