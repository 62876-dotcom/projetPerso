package g62876.dev3.labyrinthe.model;

/**
 * Observateur du jeu : pattern Observer.
 * Les vues ou le controller peuvent s'y abonner pour etre notifies.
 */
public interface GameObserver {
    void gameChanged();
}
