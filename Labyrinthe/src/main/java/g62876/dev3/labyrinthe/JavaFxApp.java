package g62876.dev3.labyrinthe;

import g62876.dev3.labyrinthe.controller.GameController;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import g62876.dev3.labyrinthe.model.GameFacade;
import g62876.dev3.labyrinthe.view.*;

/**
 * Point d'entree JavaFX pour le jeu Labyrinthe.
 */
public class JavaFxApp extends Application {
    private GameFacade facade;
    private GameController controller;
    private BoardView boardView;
    private FreeTileView freeTileView;
    private MenuView menuView;
    private InfoPanel infoPanel;

    @Override
    public void start(Stage primaryStage) {
        facade = new GameFacade();
        controller = new GameController(facade);
        controller.setApp(this);
        controller.setGame(facade.getGame()); // IMPORTANT pour Undo/Redo

        boardView = new BoardView(facade, controller, this);
        freeTileView = new FreeTileView(facade, controller);
        menuView = new MenuView(facade, controller, this);
        infoPanel = new InfoPanel();

        // Layout principal : panneau gauche + centre
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #2C3E50;");

        // Panneau gauche
        VBox leftPanel = new VBox(15);
        leftPanel.setStyle("-fx-background-color: #34495e; -fx-padding: 15; -fx-border-color: #1a252f; -fx-border-width: 2;");
        leftPanel.setPrefWidth(280);
        leftPanel.setAlignment(Pos.TOP_CENTER);
        leftPanel.getChildren().addAll(menuView.getView(), infoPanel.getView());

        // Centre
        VBox centerBox = new VBox(15, freeTileView.getView(), boardView.getView());
        centerBox.setPadding(new Insets(15));
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setStyle("-fx-background-color: #2C3E50;");

        root.setLeft(leftPanel);
        root.setCenter(centerBox);

        Scene scene = new Scene(root, 1200, 850);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Labyrinthe - Jeu de Plateau");
        primaryStage.show();
    }

    /** Rafraichit toutes les vues. */
    public void refreshAll() {
        boardView.refresh();
        freeTileView.refresh();
        menuView.updateStatus();
        updateInfo();
    }

    private void updateInfo() {
        if (facade.getCurrentPlayer() == null) {
            infoPanel.updatePlayer(null);
            return;
        }
        var player = facade.getCurrentPlayer();
        infoPanel.updatePlayer(player);
    }

    public void notifyTreasureFound(g62876.dev3.labyrinthe.model.Treasure treasure, int score) {
        infoPanel.showTreasureFound(treasure, score);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
