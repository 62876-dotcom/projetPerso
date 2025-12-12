package g62876.dev3.labyrinthe.model.ai;

import g62876.dev3.labyrinthe.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Stratégie aléatoire simple pour l'IA.
 */
public class RandomStrategy implements Strategy {

    private final Random random = new Random();

    @Override
    public void playTurn(GameFacade facade) {
        Board board = facade.getBoard();
        Player current = facade.getCurrentPlayer();

        if (board == null || current == null) {
            return;
        }

        // 1. Rotation aléatoire de la tuile libre
        int rotations = random.nextInt(4);
        for (int i = 0; i < rotations; i++) {
            facade.rotateFreeTile();
        }

        // 2. Insertion aléatoire
        List<Position> validInsertions = new ArrayList<>();
        for (int i = 1; i < Board.SIZE; i += 2) {
            validInsertions.add(new Position(0, i)); // Haut
            validInsertions.add(new Position(Board.SIZE - 1, i)); // Bas
            validInsertions.add(new Position(i, 0)); // Gauche
            validInsertions.add(new Position(i, Board.SIZE - 1)); // Droite
        }

        // Filtrer les insertions valides
        List<Position> allowed = new ArrayList<>();
        for (Position pos : validInsertions) {
            if (board.canInsertAt(pos)) {
                allowed.add(pos);
            }
        }

        if (!allowed.isEmpty()) {
            Position insertPos = allowed.get(random.nextInt(allowed.size()));
            facade.insertTile(insertPos);
        }

        // 3. Déplacement aléatoire
        Set<Position> reachable = facade.getReachablePositions();
        if (!reachable.isEmpty()) {
            List<Position> list = new ArrayList<>(reachable);
            Position dest = list.get(random.nextInt(list.size()));
            facade.movePlayer(dest);
        }

        // 4. Fin de tour
        facade.endTurn();
    }
}
