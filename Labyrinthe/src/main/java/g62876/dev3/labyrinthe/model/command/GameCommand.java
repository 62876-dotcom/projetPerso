package g62876.dev3.labyrinthe.model.command;

import g62876.dev3.labyrinthe.model.*;
import java.util.List;

/**
 * Commande generique qui sauvegarde l'etat du jeu.
 */
public class GameCommand implements Command {
    private final Game game;
    private final GameStateSnapshot beforeState;
    private GameStateSnapshot afterState;
    private final Runnable action;

    public GameCommand(Game game, Runnable action) {
        this.game = game;
        this.action = action;
        this.beforeState = captureState();
    }

    private GameStateSnapshot captureState() {
        return new GameStateSnapshot(
                game.getBoard(),
                game.getPlayers(),
                game.getCurrentPlayerIndex(),
                game.hasInserted()
        );
    }

    @Override
    public void execute() {
        action.run();
        afterState = captureState();
    }

    @Override
    public void undo() {
        if (beforeState != null) {
            restoreState(beforeState);
        }
    }

    private void restoreState(GameStateSnapshot snapshot) {
        // Restaurer la grille
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Tile tile = snapshot.getGridCopy()[r][c];
                game.getBoard().setTile(new Position(r, c), tile != null ? tile.copy() : null);
            }
        }

        // Restaurer la tuile libre
        game.getBoard().setFreeTile(snapshot.getFreeTileCopy().copy());

        // Restaurer les positions et scores des joueurs
        List<Player> players = game.getPlayers();
        List<GameStateSnapshot.PlayerSnapshot> playersState = snapshot.getPlayersState();
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            GameStateSnapshot.PlayerSnapshot state = playersState.get(i);
            player.setPosition(state.getPosition());

            // Restaurer le score (approximation)
            while (player.getCompletedObjectives() > state.getCompletedObjectives()) {
                // Impossible de vraiment restaurer, limitation
            }
        }

        // Restaurer l'index du joueur courant
        game.setCurrentPlayerIndex(snapshot.getCurrentPlayerIndex());

        // Restaurer le flag hasInserted
        game.setHasInserted(snapshot.hasInserted());
    }
}
