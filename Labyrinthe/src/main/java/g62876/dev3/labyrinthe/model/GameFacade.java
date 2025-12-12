package g62876.dev3.labyrinthe.model;

import java.util.List;
import java.util.Set;

/**
 * Implémentation de la façade du jeu Labyrinthe.
 */
public class GameFacade implements FacadeGame {
    private final Game game;

    /**
     * Crée une nouvelle façade.
     */
    public GameFacade() {
        this.game = new Game();
    }

    @Override
    public void startGame(int nbPlayers) {
        game.startNewGame(nbPlayers);
    }

    @Override
    public Player getCurrentPlayer() {
        return game.getCurrentPlayer();
    }

    @Override
    public List<Player> getPlayers() {
        return game.getPlayers();
    }

    @Override
    public Board getBoard() {
        return game.getBoard();
    }

    @Override
    public boolean insertTile(Position position) {
        if (game.hasInserted()) {
            return false; // Une seule insertion par tour
        }
        return game.insertTile(position);
    }

    @Override
    public void rotateFreeTile() {
        game.getBoard().getFreeTile().rotateClockwise();
    }

    @Override
    public boolean movePlayer(Position destination) {
        if (!game.hasInserted()) {
            return false; // Doit insérer avant de bouger
        }
        return game.moveCurrentPlayer(destination);
    }

    @Override
    public Set<Position> getReachablePositions() {
        if (game.getCurrentPlayer() == null) {
            return Set.of();
        }
        return game.getBoard().getReachablePositions(game.getCurrentPlayer().getPosition());
    }

    @Override
    public void endTurn() {
        game.endTurn();
    }

    @Override
    public boolean isGameOver() {
        return game.getState() == GameState.FINISHED;
    }

    @Override
    public Player getWinner() {
        return game.getWinner();
    }

    @Override
    public void forfeit() {
        game.endGame();
    }

    @Override
    public boolean hasInsertedThisTurn() {
        return game.hasInserted();
    }

    /** Accès direct à Game pour GameSnapshot / GameController. */
    public Game getGame() {
        return game;
    }
}
