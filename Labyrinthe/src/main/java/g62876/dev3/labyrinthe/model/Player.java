package g62876.dev3.labyrinthe.model;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Joueur du jeu avec nom, position et objectifs.
 */
public class Player {
    private final String name;
    private final PlayerColor color;
    private Position position;
    private final Deque<Treasure> objectives;
    private int completedObjectives;

    /**
     * Construit un joueur.
     *
     * @param name nom du joueur
     * @param color couleur du joueur
     * @param position position de départ
     */
    public Player(String name, PlayerColor color, Position position) {
        this.name = name;
        this.color = color;
        this.position = position;
        this.objectives = new ArrayDeque<>();
        this.completedObjectives = 0;
    }

    /**
     * Retourne le nom du joueur.
     *
     * @return nom
     */
    public String getName() {
        return name;
    }

    /**
     * Retourne la couleur du joueur.
     *
     * @return couleur
     */
    public PlayerColor getColor() {
        return color;
    }

    /**
     * Retourne la position actuelle du joueur.
     *
     * @return position
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Définit la position du joueur.
     *
     * @param position nouvelle position
     */
    public void setPosition(Position position) {
        this.position = position;
    }

    /**
     * Ajoute un objectif à la pile du joueur.
     *
     * @param treasure trésor objectif
     */
    public void addObjective(Treasure treasure) {
        objectives.addLast(treasure);
    }

    /**
     * Retourne l'objectif courant sans le retirer.
     *
     * @return objectif courant ou null
     */
    public Treasure getCurrentObjective() {
        return objectives.peekFirst();
    }

    /**
     * Valide l'objectif courant et passe au suivant.
     *
     * @return trésor complété ou null
     */
    public Treasure completeCurrentObjective() {
        Treasure completed = objectives.pollFirst();
        if (completed != null) {
            completedObjectives++;
        }
        return completed;
    }

    /**
     * Indique si le joueur a encore des objectifs.
     *
     * @return true s'il reste des objectifs
     */
    public boolean hasObjectives() {
        return !objectives.isEmpty();
    }

    /**
     * Retourne le nombre d'objectifs complétés.
     *
     * @return nombre d'objectifs complétés
     */
    public int getCompletedObjectives() {
        return completedObjectives;
    }

    /**
     * Définit le nombre d'objectifs complétés (pour restauration).
     *
     * @param count nombre d'objectifs
     */
    public void setCompletedObjectives(int count) {
        this.completedObjectives = count;
    }

    /**
     * Retourne la file des objectifs (pour sauvegarde).
     *
     * @return deque des objectifs
     */
    public Deque<Treasure> getObjectives() {
        return new ArrayDeque<>(objectives);
    }

    /**
     * Restaure la file des objectifs.
     *
     * @param objectives nouvelle file
     */
    public void setObjectives(Deque<Treasure> objectives) {
        this.objectives.clear();
        this.objectives.addAll(objectives);
    }
}
