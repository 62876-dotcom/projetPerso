package g62876.dev3.labyrinthe.model;

/**
 * Énumération des 24 trésors du jeu avec leurs fichiers d'images.
 */
public enum Treasure {
    // 12 trésors sur tuiles T FIXES (dans Fixed_tiles/)
    GRIMOIRE("Fixed_tiles/goal_book.jpg", true),
    CHANDELIER("Fixed_tiles/goal_candleholder.jpg", true),
    COFFRE("Fixed_tiles/goal_coffre.jpg", true),
    COURONNE("Fixed_tiles/goal_crown.jpg", true),
    HEAUME("Fixed_tiles/goal_helmet.jpg", true),
    CLEFS("Fixed_tiles/goal_keys.jpg", true),
    CARTE("Fixed_tiles/goal_map.jpg", true),
    BOURSE("Fixed_tiles/goal_money.jpg", true),
    BAGUE("Fixed_tiles/goal_ring.jpg", true),
    EMERAUDE("Fixed_tiles/goal_saphir.jpg", true),
    OSSEMENTS("Fixed_tiles/goal_skull.jpg", true),
    EPEE("Fixed_tiles/goal_sword.jpg", true),

    // 12 trésors sur tuiles MOBILES (à la racine d'images/)
    DRAGON("goal_dragon.jpg", false),
    FEE("goal_witch.jpg", false),
    PAPILLON("goal_butteryfly.jpg", false),
    HIBOU("goal_hibou.jpg", false),
    LEZARD("goal_lezard.jpg", false),
    GENIE("goal_pig.jpg", false),
    RAT("goal_mouse.jpg", false),
    FANTOME("goal_ghost.jpg", false),
    ARAIGNEE("goal_spider.jpg", false),
    SCARABEE("goal_insecte.jpg", false),
    CHAUVE_SOURIS("goal_bat.jpg", false),
    GNOME("goal_pig.jpg", false);

    private final String imageFile;
    private final boolean isFixed;

    Treasure(String imageFile, boolean isFixed) {
        this.imageFile = imageFile;
        this.isFixed = isFixed;
    }

    /**
     * Retourne le chemin du fichier image associé.
     *
     * @return chemin du fichier
     */
    public String getImageFile() {
        return imageFile;
    }

    /**
     * Indique si le trésor est sur une tuile fixe.
     *
     * @return true si fixe
     */
    public boolean isFixed() {
        return isFixed;
    }

    /**
     * Retourne le nom du trésor en minuscules.
     *
     * @return nom formaté
     */
    public String displayName() {
        return name().toLowerCase().replace('_', '-');
    }
}
