package g62876.dev3.labyrinthe.view;

import g62876.dev3.labyrinthe.JavaFxApp;
import g62876.dev3.labyrinthe.controller.GameController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import g62876.dev3.labyrinthe.model.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BoardView {
    private static final double TILE_SIZE = 70.0;
    private static final double PATH_WIDTH = 25.0;

    private final GameFacade facade;
    private final GameController controller;
    private final JavaFxApp app;
    private final GridPane grid = new GridPane();
    private final BorderPane root = new BorderPane();
    private Set<Position> reachable = Set.of();
    private final Map<String, Image> imageCache = new HashMap<>();

    public BoardView(GameFacade facade, GameController controller, JavaFxApp app) {
        this.facade = facade;
        this.controller = controller;
        this.app = app;
        loadImages();
        buildGrid();
        buildInsertionButtons();
    }

    public Node getView() {
        return root;
    }

    private void loadImages() {
        try {
            // Tuiles de base
            imageCache.put("tile_L", loadImage("tiles/L_tile.jpg"));
            imageCache.put("tile_I", loadImage("tiles/I_Shape.jpg"));
            imageCache.put("tile_T", loadImage("tiles/T_Shape.jpg"));

            // Trésors
            for (Treasure treasure : Treasure.values()) {
                try {
                    imageCache.put("treasure_" + treasure.name(), loadImage(treasure.getImageFile()));
                } catch (Exception e) {
                    System.err.println("Image tresor manquante: " + treasure.getImageFile());
                }
            }
            System.out.println("Images chargees: " + imageCache.size());
        } catch (Exception e) {
            System.err.println("Erreur chargement images: " + e.getMessage());
        }
    }

    private Image loadImage(String path) {
        String fullPath = "/images/" + path;
        try {
            return new Image(getClass().getResourceAsStream(fullPath));
        } catch (Exception e) {
            System.err.println("Impossible de charger: " + fullPath);
            return null;
        }
    }

    public void refresh() {
        Board board = facade.getBoard();
        if (board == null) return;

        reachable = facade.getReachablePositions();
        List<Player> players = facade.getPlayers();

        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                StackPane cell = getCell(r, c);
                if (cell == null) continue;
                cell.getChildren().clear();

                Position pos = new Position(r, c);
                Tile tile = board.getTile(pos);
                boolean highlight = reachable.contains(pos);

                // Toutes les tuiles affichées de la même façon
                cell.getChildren().add(drawTile(tile, highlight));

                // Ajouter pions
                for (Player player : players) {
                    if (player.getPosition().equals(pos)) {
                        cell.getChildren().add(drawPawn(player));
                    }
                }
            }
        }
    }

    private void buildGrid() {
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(0);
        grid.setVgap(0);
        grid.setStyle("-fx-background-color: #8B7D6B; -fx-border-color: #5D4E37; -fx-border-width: 3;");

        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                StackPane cell = new StackPane();
                cell.setPrefSize(TILE_SIZE, TILE_SIZE);
                cell.setMinSize(TILE_SIZE, TILE_SIZE);
                cell.setMaxSize(TILE_SIZE, TILE_SIZE);

                int finalR = r;
                int finalC = c;
                cell.setOnMouseClicked(e -> handleCellClick(finalR, finalC));
                grid.add(cell, c, r);
            }
        }

        root.setCenter(grid);
        BorderPane.setMargin(grid, new Insets(15));
    }

    private void buildInsertionButtons() {
        // Haut
        HBox top = new HBox(0);
        top.setAlignment(Pos.CENTER);
        for (int c = 0; c < Board.SIZE; c++) {
            if (c == 1 || c == 3 || c == 5) {
                top.getChildren().add(createInsertButton("↓", new Position(0, c)));
            } else {
                top.getChildren().add(createSpacer());
            }
        }
        root.setTop(top);

        // Bas
        HBox bottom = new HBox(0);
        bottom.setAlignment(Pos.CENTER);
        for (int c = 0; c < Board.SIZE; c++) {
            if (c == 1 || c == 3 || c == 5) {
                bottom.getChildren().add(createInsertButton("↑", new Position(Board.SIZE - 1, c)));
            } else {
                bottom.getChildren().add(createSpacer());
            }
        }
        root.setBottom(bottom);

        // Gauche
        VBox left = new VBox(0);
        left.setAlignment(Pos.CENTER);
        for (int r = 0; r < Board.SIZE; r++) {
            if (r == 1 || r == 3 || r == 5) {
                left.getChildren().add(createInsertButton("→", new Position(r, 0)));
            } else {
                left.getChildren().add(createSpacer());
            }
        }
        root.setLeft(left);

        // Droite
        VBox right = new VBox(0);
        right.setAlignment(Pos.CENTER);
        for (int r = 0; r < Board.SIZE; r++) {
            if (r == 1 || r == 3 || r == 5) {
                right.getChildren().add(createInsertButton("←", new Position(r, Board.SIZE - 1)));
            } else {
                right.getChildren().add(createSpacer());
            }
        }
        root.setRight(right);
    }

    private Button createInsertButton(String arrow, Position position) {
        Button btn = new Button(arrow);
        btn.setStyle("-fx-font-size: 16; -fx-font-weight: bold; " +
                "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                "-fx-cursor: hand; -fx-border-color: #7f8c8d; -fx-border-width: 1;");
        btn.setPrefSize(TILE_SIZE, 30);
        btn.setOnAction(e -> handleInsertion(position));
        return btn;
    }

    private Region createSpacer() {
        Region spacer = new Region();
        spacer.setPrefSize(TILE_SIZE, 30);
        return spacer;
    }

    private void handleInsertion(Position position) {
        boolean success = controller.insertTile(position);
        if (success) {
            app.refreshAll();
        }
    }

    private void handleCellClick(int row, int col) {
        Position dest = new Position(row, col);
        if (!reachable.contains(dest)) return;

        Player currentPlayer = facade.getCurrentPlayer();
        if (currentPlayer == null) return;

        int scoreBefore = currentPlayer.getCompletedObjectives();
        Treasure objectiveBefore = currentPlayer.getCurrentObjective();

        boolean moved = controller.movePlayer(dest);
        if (moved) {
            // Vérifier si un objectif a été complété
            int scoreAfter = currentPlayer.getCompletedObjectives();
            if (scoreAfter > scoreBefore && objectiveBefore != null) {
                showTreasureFoundAnimation(objectiveBefore, scoreAfter);
            }

            // NE PAS finir le tour ici : tu peux encore undo/redo ton move
            app.refreshAll();
        }
    }

    private void showTreasureFoundAnimation(Treasure treasure, int newScore) {
        javafx.application.Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Objectif Complete!");
            alert.setHeaderText("Tresor trouve!");
            alert.setContentText("Vous avez trouve: " + treasure.displayName() +
                    "\nScore: " + newScore);
            alert.show();

            // Notifier l'app pour mise a jour du panneau
            app.notifyTreasureFound(treasure, newScore);

            // Fermer automatiquement apres 2 secondes
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    javafx.application.Platform.runLater(alert::close);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        });
    }

    private Node drawTile(Tile tile, boolean highlight) {
        StackPane pane = new StackPane();

        // Fond texture pierre
        Rectangle bg = new Rectangle(TILE_SIZE, TILE_SIZE);
        bg.setFill(Color.web("#9E9E9E"));
        bg.setStroke(Color.web("#5D4E37"));
        bg.setStrokeWidth(highlight ? 3 : 0.5);
        if (highlight) bg.setStroke(Color.web("#FFA500"));
        pane.getChildren().add(bg);

        if (tile != null) {
            // Utiliser les images si disponibles
            String tileKey = "tile_" + tile.getShape().name();
            Image tileImage = imageCache.get(tileKey);

            if (tileImage != null) {
                ImageView imageView = new ImageView(tileImage);
                imageView.setFitWidth(TILE_SIZE);
                imageView.setFitHeight(TILE_SIZE);
                imageView.setPreserveRatio(false);
                imageView.setSmooth(true);
                imageView.setRotate(getRotationAngle(tile.getOrientation()));
                pane.getChildren().add(imageView);
            } else {
                // Fallback: dessiner chemins blancs
                pane.getChildren().add(drawPaths(tile));
            }

            // Ajouter image du tresor
            if (tile.hasTreasure()) {
                Image treasureImg = imageCache.get("treasure_" + tile.getTreasure().name());
                if (treasureImg != null) {
                    ImageView treasureView = new ImageView(treasureImg);
                    treasureView.setFitWidth(TILE_SIZE * 0.5);
                    treasureView.setFitHeight(TILE_SIZE * 0.5);
                    treasureView.setPreserveRatio(true);
                    treasureView.setSmooth(true);
                    pane.getChildren().add(treasureView);
                }
            }
        }

        return pane;
    }

    private double getRotationAngle(Orientation orientation) {
        return switch (orientation) {
            case NORTH -> 0;
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
        };
    }

    private Node drawPaths(Tile tile) {
        Pane pathPane = new Pane();
        pathPane.setPrefSize(TILE_SIZE, TILE_SIZE);

        double half = TILE_SIZE / 2;
        double arm = (TILE_SIZE - PATH_WIDTH) / 2;
        double halfPath = PATH_WIDTH / 2;

        // Centre blanc
        Rectangle center = new Rectangle(PATH_WIDTH, PATH_WIDTH);
        center.setFill(Color.WHITE);
        center.setX(half - halfPath);
        center.setY(half - halfPath);
        pathPane.getChildren().add(center);

        // Chemins selon directions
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

    private Node drawPawn(Player player) {
        Circle circle = new Circle(12);
        circle.setFill(getPlayerColor(player.getColor()));
        circle.setStroke(Color.BLACK);
        circle.setStrokeWidth(2);

        javafx.scene.effect.DropShadow shadow = new javafx.scene.effect.DropShadow();
        shadow.setRadius(3);
        shadow.setOffsetY(1);
        circle.setEffect(shadow);

        return circle;
    }

    private Color getPlayerColor(PlayerColor color) {
        return switch (color) {
            case RED -> Color.web("#e74c3c");
            case YELLOW -> Color.web("#f1c40f");
            case GREEN -> Color.web("#2ecc71");
            case BLUE -> Color.web("#3498db");
        };
    }

    private StackPane getCell(int row, int col) {
        for (Node node : grid.getChildren()) {
            int r = GridPane.getRowIndex(node) == null ? 0 : GridPane.getRowIndex(node);
            int c = GridPane.getColumnIndex(node) == null ? 0 : GridPane.getColumnIndex(node);
            if (r == row && c == col && node instanceof StackPane) {
                return (StackPane) node;
            }
        }
        return null;
    }
}
