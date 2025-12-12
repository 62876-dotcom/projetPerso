package g62876.dev3.labyrinthe.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Modèle principal du jeu Labyrinthe.
 */
public class Game {
    private Board board;
    private final List<Player> players;
    private int currentPlayerIndex;
    private boolean hasInserted;
    private GameState state;

    /**
     * Construit une partie vide.
     */
    public Game() {
        this.players = new ArrayList<>();
        this.currentPlayerIndex = 0;
        this.hasInserted = false;
        this.state = GameState.NOT_STARTED;
    }

    /**
     * Initialise une nouvelle partie.
     *
     * @param nbPlayers nombre de joueurs (2-4)
     */
    public void startNewGame(int nbPlayers) {
        if (nbPlayers < 2 || nbPlayers > 4) {
            throw new IllegalArgumentException("Nombre de joueurs invalide: " + nbPlayers);
        }

        // Création du plateau
        board = BoardFactory.createStandardBoard();

        // Création des joueurs avec positions selon le nombre
        players.clear();
        PlayerColor[] colors = {PlayerColor.RED, PlayerColor.YELLOW, PlayerColor.GREEN, PlayerColor.BLUE};
        Position[] starts = {
                new Position(6, 0), // Joueur 1 - Bas-gauche (RED)
                new Position(6, 6), // Joueur 2 - Bas-droite (YELLOW)
                new Position(0, 6), // Joueur 3 - Haut-droite (GREEN)
                new Position(0, 0)  // Joueur 4 - Haut-gauche (BLUE)
        };

        for (int i = 0; i < nbPlayers; i++) {
            players.add(new Player("Joueur " + (i + 1), colors[i], starts[i]));
        }

        // Distribution des objectifs
        List<Treasure> allTreasures = new ArrayList<>(List.of(Treasure.values()));
        Collections.shuffle(allTreasures);
        int idx = 0;
        for (Treasure treasure : allTreasures) {
            players.get(idx % nbPlayers).addObjective(treasure);
            idx++;
        }

        currentPlayerIndex = 0;
        hasInserted = false;
        state = GameState.PLAYING;
    }

    /**
     * Retourne le plateau de jeu.
     *
     * @return plateau
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Retourne la liste des joueurs.
     *
     * @return liste immuable des joueurs
     */
    public List<Player> getPlayers() {
        return List.copyOf(players);
    }

    /**
     * Retourne le joueur courant.
     *
     * @return joueur courant
     */
    public Player getCurrentPlayer() {
        if (players.isEmpty()) {
            return null;
        }
        return players.get(currentPlayerIndex);
    }

    /**
     * Retourne l'index du joueur courant.
     *
     * @return index du joueur courant
     */
    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    /**
     * Définit l'index du joueur courant.
     *
     * @param index nouvel index
     */
    public void setCurrentPlayerIndex(int index) {
        if (index >= 0 && index < players.size()) {
            this.currentPlayerIndex = index;
        }
    }

    /**
     * Insère la tuile libre à une position donnée.
     *
     * @param insertPosition position d'insertion
     * @return true si l'insertion a réussi
     */
    public boolean insertTile(Position insertPosition) {
        if (hasInserted || !board.canInsertAt(insertPosition)) {
            return false;
        }

        board.insertFreeTile(insertPosition);
        // Ajuster les positions des joueurs affectés
        adjustPlayerPositions(insertPosition);
        hasInserted = true;
        return true;
    }

    private void adjustPlayerPositions(Position insertPosition) {
        int r = insertPosition.row();
        int c = insertPosition.col();

        for (Player player : players) {
            Position pos = player.getPosition();

            if (r == 0 && pos.col() == c) { // Insertion haut
                int newRow = (pos.row() + 1) % Board.SIZE;
                player.setPosition(new Position(newRow, c));
            } else if (r == Board.SIZE - 1 && pos.col() == c) { // Insertion bas
                int newRow = (pos.row() - 1 + Board.SIZE) % Board.SIZE;
                player.setPosition(new Position(newRow, c));
            } else if (c == 0 && pos.row() == r) { // Insertion gauche
                int newCol = (pos.col() + 1) % Board.SIZE;
                player.setPosition(new Position(r, newCol));
            } else if (c == Board.SIZE - 1 && pos.row() == r) { // Insertion droite
                int newCol = (pos.col() - 1 + Board.SIZE) % Board.SIZE;
                player.setPosition(new Position(r, newCol));
            }
        }
    }

    /**
     * Déplace le joueur courant vers une position.
     *
     * @param destination position de destination
     * @return true si le déplacement a réussi
     */
    public boolean moveCurrentPlayer(Position destination) {
        if (!hasInserted) {
            return false;
        }

        Player current = getCurrentPlayer();
        if (!board.getReachablePositions(current.getPosition()).contains(destination)) {
            return false;
        }

        current.setPosition(destination);

        // Vérifier si le joueur atteint son objectif
        Tile tile = board.getTile(destination);
        if (tile.hasTreasure() && tile.getTreasure() == current.getCurrentObjective()) {
            current.completeCurrentObjective();
            // Vérifier victoire
            if (!current.hasObjectives()) {
                state = GameState.FINISHED;
            }
        }

        return true;
    }

    /**
     * Termine le tour du joueur courant.
     */
    public void endTurn() {
        if (!hasInserted) {
            return;
        }

        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        hasInserted = false;
    }

    /**
     * Retourne l'état du jeu.
     *
     * @return état du jeu
     */
    public GameState getState() {
        return state;
    }

    /**
     * Définit l'état du jeu.
     *
     * @param state nouvel état
     */
    public void setState(GameState state) {
        this.state = state;
    }

    /**
     * Indique si une insertion a été effectuée ce tour.
     *
     * @return true si insertion effectuée
     */
    public boolean hasInserted() {
        return hasInserted;
    }

    /**
     * Définit si une insertion a été effectuée.
     *
     * @param hasInserted flag d'insertion
     */
    public void setHasInserted(boolean hasInserted) {
        this.hasInserted = hasInserted;
    }

    /**
     * Retourne le gagnant si la partie est terminée.
     *
     * @return joueur gagnant ou null
     */
    public Player getWinner() {
        if (state != GameState.FINISHED) {
            return null;
        }

        for (Player player : players) {
            if (!player.hasObjectives()) {
                return player;
            }
        }
        return null;
    }

    /**
     * Termine la partie (pour abandon).
     */
    public void endGame() {
        this.state = GameState.FINISHED;
    }

    /**
     * Définit le plateau de jeu.
     *
     * @param board nouveau plateau
     */
    public void setBoard(Board board) {
        this.board = board;
    }

    /**
     * Retourne la liste mutable des joueurs (pour restauration).
     *
     * @return liste des joueurs
     */
    public List<Player> getPlayersMutable() {
        return players;
    }
}
