package g62876.dev3.labyrinthe.console;

import g62876.dev3.labyrinthe.controller.GameController;
import g62876.dev3.labyrinthe.model.*;

import java.util.Scanner;
import java.util.Set;

/**
 * Point d'entrée g62876.dev3.labyrinthe.console pour tester le jeu.
 */
public final class ConsoleMain {

    private ConsoleMain() {
    }

    /**
     * Lance une partie en mode g62876.dev3.labyrinthe.console.
     *
     * @param args arguments de ligne de commande
     */
    public static void main(String[] args) {
        GameFacade facade = new GameFacade();
        GameController controller = new GameController(facade);

        System.out.println("=== LABYRINTHE - Mode Console ===");
        System.out.print("Nombre de joueurs (2-4) : ");

        try (Scanner sc = new Scanner(System.in)) {
            int nbPlayers = sc.nextInt();
            controller.startNewGame(nbPlayers);

            while (!controller.isGameOver()) {
                Player current = facade.getCurrentPlayer();
                System.out.println("\n========================================");
                System.out.println("Tour du joueur : " + current.getName() + " (" + current.getColor() + ")");
                System.out.println("Position : " + current.getPosition());

                Treasure objective = current.getCurrentObjective();
                if (objective != null) {
                    System.out.println("Objectif actuel : " + objective.displayName());
                } else {
                    System.out.println("Plus d'objectifs !");
                }

                System.out.println("Objectifs complétés : " + current.getCompletedObjectives());

                ConsoleView.printBoard(facade.getBoard(), facade.getPlayers());
                System.out.println("\nTuile libre : " + facade.getBoard().getFreeTile());

                // Phase 1: Insertion
                System.out.println("\n--- PHASE 1 : INSERTION ---");
                System.out.println("Positions d'insertion valides :");
                System.out.println("  Haut    : colonnes 1, 3, 5");
                System.out.println("  Bas     : colonnes 1, 3, 5");
                System.out.println("  Gauche  : lignes 1, 3, 5");
                System.out.println("  Droite  : lignes 1, 3, 5");

                System.out.print("Entrez la position d'insertion (ligne colonne) : ");
                int r = sc.nextInt();
                int c = sc.nextInt();

                System.out.print("Faire pivoter la tuile libre ? (0-3 rotations) : ");
                int rotations = sc.nextInt();
                for (int i = 0; i < rotations; i++) {
                    controller.rotateFreeTile();
                }

                if (controller.insertTile(new Position(r, c))) {
                    System.out.println("✓ Insertion réussie");
                } else {
                    System.out.println("✗ Insertion impossible");
                    continue;
                }

                // Phase 2: Déplacement
                System.out.println("\n--- PHASE 2 : DÉPLACEMENT ---");
                Set<Position> reachable = facade.getReachablePositions();
                ConsoleView.printReachable(reachable);

                System.out.print("Entrez la destination (ligne colonne) : ");
                int dr = sc.nextInt();
                int dc = sc.nextInt();

                if (controller.movePlayer(new Position(dr, dc))) {
                    System.out.println("✓ Déplacement réussi");
                } else {
                    System.out.println("✗ Déplacement impossible");
                    continue;
                }

                controller.endTurn();
            }

            System.out.println("\n========================================");
            System.out.println("PARTIE TERMINÉE !");
            Player winner = controller.getWinner();
            if (winner != null) {
                System.out.println("Vainqueur : " + winner.getName() + " (" + winner.getColor() + ")");
                System.out.println("Objectifs complétés : " + winner.getCompletedObjectives());
            }
        }
    }
}
