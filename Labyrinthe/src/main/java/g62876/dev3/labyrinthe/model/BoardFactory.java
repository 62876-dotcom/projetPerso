package g62876.dev3.labyrinthe.model;

import java.util.*;

public final class BoardFactory {
    private BoardFactory() {}

    public static Board createStandardBoard() {
        Tile[][] grid = new Tile[Board.SIZE][Board.SIZE];

        // 1. COINS FIXES - Orientations correctes
        grid[0][0] = new Tile(Shape.L, Orientation.EAST, null);   // Haut-gauche
        grid[0][6] = new Tile(Shape.L, Orientation.SOUTH, null);  // Haut-droite
        grid[6][0] = new Tile(Shape.L, Orientation.NORTH, null);  // Bas-gauche
        grid[6][6] = new Tile(Shape.L, Orientation.WEST, null);   // Bas-droite

        // 2. Trésors
        List<Treasure> fixedTreasures = new ArrayList<>();
        List<Treasure> mobileTreasures = new ArrayList<>();
        for (Treasure t : Treasure.values()) {
            if (t.isFixed()) {
                fixedTreasures.add(t);
            } else {
                mobileTreasures.add(t);
            }
        }
        Collections.shuffle(fixedTreasures);
        Collections.shuffle(mobileTreasures);

        // 3. TUILES T FIXES - 12 positions
        int[][] fixedTPositions = {
                {0, 2}, {0, 4},
                {2, 0}, {2, 2}, {2, 4}, {2, 6},
                {4, 0}, {4, 2}, {4, 4}, {4, 6},
                {6, 2}, {6, 4}
        };

        Orientation[] fixedTOrientations = {
                Orientation.SOUTH, Orientation.SOUTH,
                Orientation.EAST,  Orientation.SOUTH, Orientation.SOUTH, Orientation.WEST,
                Orientation.EAST,  Orientation.NORTH, Orientation.NORTH, Orientation.WEST,
                Orientation.NORTH, Orientation.NORTH
        };

        for (int i = 0; i < fixedTPositions.length; i++) {
            int r = fixedTPositions[i][0];
            int c = fixedTPositions[i][1];
            grid[r][c] = new Tile(Shape.T, fixedTOrientations[i], fixedTreasures.get(i));
        }

        // 4. TUILES MOBILES
        List<Tile> mobileTiles = new ArrayList<>();

        for (int i = 0; i < 12; i++) {
            mobileTiles.add(new Tile(Shape.I, randomOrientation(), null));
        }

        for (int i = 0; i < 6; i++) {
            mobileTiles.add(new Tile(Shape.T, randomOrientation(), mobileTreasures.get(i)));
        }

        for (int i = 0; i < 10; i++) {
            mobileTiles.add(new Tile(Shape.L, randomOrientation(), null));
        }

        for (int i = 6; i < 12; i++) {
            mobileTiles.add(new Tile(Shape.L, randomOrientation(), mobileTreasures.get(i)));
        }

        Collections.shuffle(mobileTiles);

        int idx = 0;
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                if (grid[r][c] == null) {
                    grid[r][c] = mobileTiles.get(idx++);
                }
            }
        }

        Tile freeTile = mobileTiles.get(idx);
        return new Board(grid, freeTile);
    }

    private static Orientation randomOrientation() {
        Orientation[] values = Orientation.values();
        return values[new Random().nextInt(values.length)];
    }
}
