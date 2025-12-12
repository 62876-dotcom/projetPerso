package g62876.dev3.labyrinthe.controller;

import g62876.dev3.labyrinthe.model.*;
import java.util.*;

/**
 * Memento pour sauvegarder/restaurer l'etat complet du jeu.
 */
public class GameStateMemento {
    private final Board boardCopy;
    private final Map<String, PlayerState> playersState;
    private final String currentPlayerName;
    private final boolean hasInserted;
    private final GameState gameState;

    public GameStateMemento(GameFacade facade) {
        // Copier le plateau
        this.boardCopy = facade.getBoard().copy();

        // Sauvegarder l'etat des joueurs
        this.playersState = new HashMap<>();
        for (Player player : facade.getPlayers()) {
            playersState.put(player.getName(), new PlayerState(player));
        }

        // Sauvegarder le joueur courant
        Player current = facade.getCurrentPlayer();
        this.currentPlayerName = current != null ? current.getName() : null;

        // Sauvegarder les flags
        this.hasInserted = facade.hasInsertedThisTurn();
        this.gameState = facade.isGameOver() ? GameState.FINISHED : GameState.PLAYING;
    }

    public void restore(GameFacade facade) {
        // Cette methode necessite d'ajouter des setters dans Game via GameFacade
        // Pour l'instant, on ne peut pas vraiment restaurer completement
        // C'est une limitation du design actuel

        System.out.println("Restoration d'etat (limitation: non completement implemente)");
    }

    /**
     * Classe interne pour sauvegarder l'etat d'un joueur.
     */
    private static class PlayerState {
        final Position position;
        final int completedObjectives;
        final Deque<Treasure> objectives;

        PlayerState(Player player) {
            this.position = player.getPosition();
            this.completedObjectives = player.getCompletedObjectives();
            this.objectives = new ArrayDeque<>(player.getObjectives());
        }
    }
}
