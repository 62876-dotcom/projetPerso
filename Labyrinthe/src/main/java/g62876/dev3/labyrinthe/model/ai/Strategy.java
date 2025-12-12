package g62876.dev3.labyrinthe.model.ai;

import g62876.dev3.labyrinthe.model.GameFacade;

/**
 * Interface pour les stratégies d'IA.
 */
public interface Strategy {

    /**
     * Joue un tour complet pour une IA.
     *
     * @param facade façade du jeu
     */
    void playTurn(GameFacade facade);
}
