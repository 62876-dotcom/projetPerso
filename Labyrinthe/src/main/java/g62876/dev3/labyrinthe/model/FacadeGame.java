package g62876.dev3.labyrinthe.model;

import java.util.List;
import java.util.Set;

/**
 * Interface de la façade du jeu.
 */
public interface FacadeGame {
    /**
     * Démarre une nouvelle partie.
     *
     * @param nbPlayers nombre de joueurs
     */
    void startGame(int nbPlayers);

    /**
     * Retourne le joueur courant.
     *
     * @return joueur courant
     */
    Player getCurrentPlayer();

    /**
     * Retourne la liste des joueurs.
     *
     * @return liste des joueurs
     */
    List<Player> getPlayers();

    /**
     * Retourne le plateau de jeu.
     *
     * @return plateau
     */
    Board getBoard();

    /**
     * Insère la tuile libre à une position.
     *
     * @param position position d'insertion
     * @return true si réussi
     */
    boolean insertTile(Position position);

    /**
     * Fait pivoter la tuile libre.
     */
    void rotateFreeTile();

    /**
     * Déplace le joueur courant.
     *
     * @param destination position de destination
     * @return true si réussi
     */
    boolean movePlayer(Position destination);

    /**
     * Retourne les positions atteignables.
     *
     * @return ensemble des positions
     */
    Set<Position> getReachablePositions();

    /**
     * Termine le tour.
     */
    void endTurn();

    /**
     * Vérifie si la partie est terminée.
     *
     * @return true si terminée
     */
    boolean isGameOver();

    /**
     * Retourne le gagnant.
     *
     * @return joueur gagnant
     */
    Player getWinner();

    /**
     * Abandonne la partie.
     */
    void forfeit();

    /**
     * Vérifie si une insertion a été effectuée.
     *
     * @return true si insertion effectuée
     */
    boolean hasInsertedThisTurn();
}
