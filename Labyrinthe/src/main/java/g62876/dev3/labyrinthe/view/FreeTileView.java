package g62876.dev3.labyrinthe.view;

import g62876.dev3.labyrinthe.controller.GameController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import g62876.dev3.labyrinthe.model.*;

/**
 * Vue de la tuile libre avec bouton de rotation.
 */
public class FreeTileView {

    private static final double TILE_SIZE = 100.0;
    private static final double PATH_WIDTH = 40.0;

    private final GameFacade facade;
    private final GameController controller;
    private final VBox root;
    private final StackPane tilePane;
    private final Label instructionLabel;

    /**
     * Crée la vue de la tuile libre.
     *
     * @param facade façade du modèle
     * @param controller contrôleur de jeu
     */
    public FreeTileView(GameFacade facade, GameController controller) {
        this.facade = facade;
        this.controller = controller;

        instructionLabel = new Label("Tuile Libre - Cliquez sur le bouton pour pivoter");
        instructionLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        tilePane = new StackPane();
        tilePane.setPrefSize(TILE_SIZE, TILE_SIZE);
        tilePane.setStyle("-fx-border-color: #34495e; -fx-border-width: 3;");

        Button rotateButton = new Button("⟲ Pivoter (90°)");
        rotateButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14;");
        rotateButton.setOnAction(e -> handleRotation());

        HBox controls = new HBox(15, tilePane, rotateButton);
        controls.setAlignment(Pos.CENTER);

        root = new VBox(10, instructionLabel, controls);
        root.setPadding(new Insets(15));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; -fx-border-width: 2;");
    }

    /**
     * Retourne le nœud racine de la vue.
     *
     * @return nœud racine
     */
    public Node getView() {
        return root;
    }

    /**
     * Rafraîchit l'affichage de la tuile libre.
     */
    public void refresh() {
        Board board = facade.getBoard();
        if (board == null) {
            tilePane.getChildren().clear();
            tilePane.getChildren().add(createEmptyTile());
            instructionLabel.setText("Aucune partie en cours");
            return;
        }

        Tile freeTile = board.getFreeTile();
        tilePane.getChildren().clear();
        tilePane.getChildren().add(drawTile(freeTile));

        String phase = facade.hasInsertedThisTurn() ? "déplacement" : "insertion";
        instructionLabel.setText("Tuile Libre - Phase : " + phase.toUpperCase());
    }

    /**
     * Gère la rotation de la tuile libre.
     */
    private void handleRotation() {
        if (facade.getBoard() == null) {
            return;
        }
        controller.rotateFreeTile();
        refresh();
    }

    private Node createEmptyTile() {
        Rectangle rect = new Rectangle(TILE_SIZE, TILE_SIZE);
        rect.setFill(Color.web("#95a5a6"));
        rect.setStroke(Color.web("#7f8c8d"));
        rect.setStrokeWidth(2);

        Label label = new Label("Aucune tuile");
        label.setStyle("-fx-text-fill: white; -fx-font-size: 12;");

        return new StackPane(rect, label);
    }

    private Node drawTile(Tile tile) {
        StackPane pane = new StackPane();

        Rectangle bg = new Rectangle(TILE_SIZE, TILE_SIZE);
        bg.setFill(Color.web("#D0D0D0"));
        bg.setStroke(Color.web("#7f8c8d"));
        bg.setStrokeWidth(3);
        pane.getChildren().add(bg);

        if (tile != null) {
            pane.getChildren().add(drawPaths(tile));

            if (tile.hasTreasure()) {
                Treasure treasure = tile.getTreasure();
                Label treasureLabel = new Label(formatTreasureName(treasure));
                treasureLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11; -fx-text-fill: #c0392b;");
                StackPane.setAlignment(treasureLabel, Pos.BOTTOM_CENTER);
                StackPane.setMargin(treasureLabel, new Insets(5));
                pane.getChildren().add(treasureLabel);
            }
        }

        return pane;
    }

    private Node drawPaths(Tile tile) {
        Pane pathPane = new Pane();
        pathPane.setPrefSize(TILE_SIZE, TILE_SIZE);

        double half = TILE_SIZE / 2;
        double arm = (TILE_SIZE - PATH_WIDTH) / 2;
        double halfPath = PATH_WIDTH / 2;

        // Centre
        Rectangle center = new Rectangle(PATH_WIDTH, PATH_WIDTH);
        center.setFill(Color.WHITE);
        center.setX(half - halfPath);
        center.setY(half - halfPath);
        pathPane.getChildren().add(center);

        // Dessiner les chemins selon les directions ouvertes
        for (Direction dir : tile.getOpenDirections()) {
            Rectangle path = new Rectangle();
            path.setFill(Color.WHITE);

            switch (dir) {
                case UP -> {
                    path.setX(half - halfPath);
                    path.setY(0);
                    path.setWidth(PATH_WIDTH);
                    path.setHeight(arm + halfPath);
                }
                case DOWN -> {
                    path.setX(half - halfPath);
                    path.setY(half + halfPath);
                    path.setWidth(PATH_WIDTH);
                    path.setHeight(arm + halfPath);
                }
                case LEFT -> {
                    path.setX(0);
                    path.setY(half - halfPath);
                    path.setWidth(arm + halfPath);
                    path.setHeight(PATH_WIDTH);
                }
                case RIGHT -> {
                    path.setX(half + halfPath);
                    path.setY(half - halfPath);
                    path.setWidth(arm + halfPath);
                    path.setHeight(PATH_WIDTH);
                }
            }
            pathPane.getChildren().add(path);
        }

        return pathPane;
    }

    private String formatTreasureName(Treasure treasure) {
        String name = treasure.displayName();
        return name.length() > 8 ? name.substring(0, 8) + "." : name;
    }
}
