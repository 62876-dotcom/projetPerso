package g62876.dev3.labyrinthe.controller;

import g62876.dev3.labyrinthe.model.*;
import g62876.dev3.labyrinthe.model.ai.RandomStrategy;
import g62876.dev3.labyrinthe.model.ai.Strategy;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

/**
 * Controleur principal avec Undo/Redo par piles de snapshots.
 * - Chaque action du joueur humain (rotation, insertion, move) est sauvée dans undoStack.
 * - Undo/Redo restaurent des snapshots complets (tuiles + positions + objectifs).
 * - Les coups des bots ne sont PAS sauvés (pas d'undo sur IA).
 */
public class GameController {
    private final GameFacade facade;
    private final Map<String, Strategy> aiStrategies;

    private Game game;   // reference au Game interne
    private Object app;  // JavaFxApp pour refreshAll()

    // Gestion du tour humain / bots
    private boolean isHumanTurn = true;

    // Piles Undo / Redo
    private final Stack<GameSnapshot> undoStack = new Stack<>();
    private final Stack<GameSnapshot> redoStack = new Stack<>();
    private static final int MAX_HISTORY = 50; // limite de snapshots

    public GameController(GameFacade facade) {
        this.facade = facade;
        this.aiStrategies = new HashMap<>();
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public void setApp(Object app) {
        this.app = app;
    }

    // -------------------------------------------------------------------------
    // Utilitaires
    // -------------------------------------------------------------------------

    /** Partie verrouillée si finie ou abandonnée. */
    private boolean isLocked() {
        return facade.isGameOver();
    }

    private void refreshApp() {
        if (app != null) {
            try {
                app.getClass().getMethod("refreshAll").invoke(app);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void clearHistory() {
        undoStack.clear();
        redoStack.clear();
    }

    /**
     * Sauvegarde l'etat actuel dans la pile Undo (uniquement pour le joueur humain).
     */
    private void saveStateForUndo() {
        if (!isHumanTurn || game == null || isLocked()) return;

        undoStack.push(new GameSnapshot(game));
        // Limiter l'historique
        if (undoStack.size() > MAX_HISTORY) {
            undoStack.remove(0);
        }
        // Toute nouvelle action invalide la pile Redo
        redoStack.clear();
        System.out.println("Etat sauve dans undoStack, taille = " + undoStack.size());
    }

    // -------------------------------------------------------------------------
    // Demarrage / IA
    // -------------------------------------------------------------------------

    public void startNewGame(int nbPlayers) {
        if (nbPlayers < 2 || nbPlayers > 4) {
            throw new IllegalArgumentException("Le nombre de joueurs doit etre entre 2 et 4");
        }
        facade.startGame(nbPlayers);
        isHumanTurn = true;
        clearHistory();
        // Sauvegarder l'etat initial pour pouvoir annuler la premiere action
        if (game != null) {
            undoStack.push(new GameSnapshot(game));
        }
    }

    public void setAIStrategy(String playerName, Strategy strategy) {
        aiStrategies.put(playerName, strategy);
    }

    public void removeAIStrategy(String playerName) {
        aiStrategies.remove(playerName);
    }

    public void playIfAI() {
        if (isLocked()) {
            return;
        }

        Player current = facade.getCurrentPlayer();
        if (current == null || facade.isGameOver()) {
            return;
        }

        Strategy strategy = aiStrategies.get(current.getName());
        if (strategy != null) {
            // Tour d'un bot
            isHumanTurn = false;

            new Thread(() -> {
                try {
                    Thread.sleep(5000); // ton délai IA
                    javafx.application.Platform.runLater(() -> {
                        // IMPORTANT: on NE SAUVE PAS l'état pour l'IA
                        strategy.playTurn(facade);
                        refreshApp();

                        if (!facade.isGameOver()) {
                            Player next = facade.getCurrentPlayer();
                            Strategy nextStrategy = next != null ? aiStrategies.get(next.getName()) : null;
                            if (nextStrategy != null) {
                                // Encore un bot
                                playIfAI();
                            } else {
                                // Retour au joueur humain
                                isHumanTurn = true;
                                // On ne touche pas aux piles ici, ton historique reste valide
                            }
                        } else {
                            isHumanTurn = true;
                        }
                    });
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        } else {
            // C'est au joueur humain
            isHumanTurn = true;
        }
    }

    // -------------------------------------------------------------------------
    // Actions joueur (rotation / insertion / deplacement)
    // -------------------------------------------------------------------------

    /** Insertion de tuile (NE termine PAS ton tour). */
    public boolean insertTile(Position position) {
        if (isLocked()) return false;
        if (!isHumanTurn) return false;

        saveStateForUndo();
        boolean ok = facade.insertTile(position);
        if (!ok && !undoStack.isEmpty()) {
            // si insertion échoue, enlever le snapshot inutile
            undoStack.pop();
        }
        return ok;
    }

    /** Rotation de la tuile libre (NE termine PAS ton tour). */
    public void rotateFreeTile() {
        if (isLocked()) return;
        if (!isHumanTurn) return;

        saveStateForUndo();
        facade.rotateFreeTile();
    }

    /** Deplacement du joueur (NE termine PAS ton tour). */
    public boolean movePlayer(Position destination) {
        if (isLocked()) return false;
        if (!isHumanTurn) return false;

        saveStateForUndo();
        boolean ok = facade.movePlayer(destination);
        if (!ok && !undoStack.isEmpty()) {
            // si move échoue, enlever le snapshot inutile
            undoStack.pop();
        }
        return ok;
    }

    // -------------------------------------------------------------------------
    // Fin de tour -> bots
    // -------------------------------------------------------------------------

    /** Appelé uniquement par le clic sur "Fin du Tour". */
    public void endTurn() {
        if (isLocked()) return;
        if (!isHumanTurn) return;

        facade.endTurn();
        refreshApp();

        isHumanTurn = false;

        new Thread(() -> {
            try {
                Thread.sleep(5000); // ton délai IA
                javafx.application.Platform.runLater(this::playIfAI);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // -------------------------------------------------------------------------
    // UNDO / REDO (multi-niveaux sur toutes tes actions)
    // -------------------------------------------------------------------------

    public boolean undo() {
        if (isLocked()) return false;
        if (!isHumanTurn) return false;
        if (undoStack.size() <= 1 || game == null) {
            // taille <= 1 : il ne reste que l'etat initial, pas d'undo supplémentaire
            return false;
        }

        // Etat courant -> pile redo
        redoStack.push(new GameSnapshot(game));

        // Etat precedent <- pile undo
        undoStack.pop(); // on enlève l'état courant
        GameSnapshot prev = undoStack.peek(); // on lit le précédent
        prev.restore(game);

        System.out.println("UNDO effectue. undoStack=" + undoStack.size() + " redoStack=" + redoStack.size());
        refreshApp();
        return true;
    }

    public boolean redo() {
        if (isLocked()) return false;
        if (!isHumanTurn) return false;
        if (redoStack.isEmpty() || game == null) return false;

        // Etat courant -> pile undo
        undoStack.push(new GameSnapshot(game));

        // Etat suivant <- pile redo
        GameSnapshot next = redoStack.pop();
        next.restore(game);

        System.out.println("REDO effectue. undoStack=" + undoStack.size() + " redoStack=" + redoStack.size());
        refreshApp();
        return true;
    }

    public boolean canUndo() {
        return !isLocked() && isHumanTurn && undoStack.size() > 1;
    }

    public boolean canRedo() {
        return !isLocked() && isHumanTurn && !redoStack.isEmpty();
    }

    public boolean isHumanTurn() {
        return isHumanTurn;
    }

    // -------------------------------------------------------------------------
    // Autres methodes
    // -------------------------------------------------------------------------

    public void forfeit() {
        facade.forfeit();
        refreshApp();
    }

    public boolean isGameOver() {
        return facade.isGameOver();
    }

    public Player getWinner() {
        return facade.getWinner();
    }

    public boolean hasInsertedThisTurn() {
        return facade.hasInsertedThisTurn();
    }

    public void enableRandomAI() {
        Player current = facade.getCurrentPlayer();
        if (current != null) {
            setAIStrategy(current.getName(), new RandomStrategy());
        }
    }

    public void disableAI() {
        Player current = facade.getCurrentPlayer();
        if (current != null) {
            removeAIStrategy(current.getName());
        }
    }
}
