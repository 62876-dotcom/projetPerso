package g62876.dev3.labyrinthe.view;

import g62876.dev3.labyrinthe.JavaFxApp;
import g62876.dev3.labyrinthe.controller.GameController;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import g62876.dev3.labyrinthe.model.GameFacade;
import g62876.dev3.labyrinthe.model.Player;

import java.util.List;

/**
 * Menu lateral : controles de la partie.
 */
public class MenuView {
    private final GameFacade facade;
    private final GameController controller;
    private final JavaFxApp app;

    private final VBox root;
    private final Label statusLabel;
    private final Button newGameButton;
    private final Button forfeitButton;
    private final Button rotateButton;
    private final Button endTurnButton;
    private final Button undoButton;
    private final Button redoButton;

    public MenuView(GameFacade facade, GameController controller, JavaFxApp app) {
        this.facade = facade;
        this.controller = controller;
        this.app = app;

        // Label de statut
        statusLabel = new Label("Nouvelle partie");
        statusLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #ecf0f1; -fx-wrap-text: true;");
        statusLabel.setMaxWidth(240);
        statusLabel.setWrapText(true);

        // Mode fixe
        Label modeLabel = new Label("Mode: 1 Joueur vs 3 Bots");
        modeLabel.setStyle("-fx-text-fill: #ecf0f1; -fx-font-size: 12; -fx-font-weight: bold;");

        // Boutons principaux
        newGameButton = new Button("Nouvelle Partie");
        styleButtonFull(newGameButton, "#27ae60");
        newGameButton.setOnAction(e -> startNewGame());

        forfeitButton = new Button("Abandonner");
        styleButtonFull(forfeitButton, "#e74c3c");
        forfeitButton.setOnAction(e -> forfeit());
        forfeitButton.setDisable(true);

        rotateButton = new Button("Pivoter Tuile");
        styleButtonFull(rotateButton, "#3498db");
        rotateButton.setOnAction(e -> {
            rotateTile();
            updateButtonStates();
        });

        endTurnButton = new Button("Fin du Tour");
        styleButtonFull(endTurnButton, "#f39c12");
        endTurnButton.setOnAction(e -> {
            endTurn();
            updateButtonStates();
        });

        // Boutons Undo / Redo
        undoButton = new Button("⟲ Annuler");
        styleButtonHalf(undoButton, "#95a5a6");
        undoButton.setOnAction(e -> {
            if (controller.undo()) {
                updateStatus();
                updateButtonStates();
                app.refreshAll();
            } else {
                showWarning("Impossible d'annuler ce tour.");
            }
        });

        redoButton = new Button("Refaire ⟳");
        styleButtonHalf(redoButton, "#95a5a6");
        redoButton.setOnAction(e -> {
            if (controller.redo()) {
                updateStatus();
                updateButtonStates();
                app.refreshAll();
            } else {
                showWarning("Impossible de refaire ce tour.");
            }
        });

        HBox undoRedoBox = new HBox(5, undoButton, redoButton);

        VBox controls = new VBox(8,
                statusLabel,
                new Separator(),
                modeLabel,
                newGameButton,
                forfeitButton,
                new Separator(),
                rotateButton,
                endTurnButton,
                new Separator(),
                undoRedoBox
        );
        controls.setPadding(new Insets(12));
        controls.setStyle("-fx-background-color: #2C3E50; -fx-border-color: #1a252f; -fx-border-width: 2; -fx-border-radius: 5;");

        root = new VBox(controls);
        root.setPadding(new Insets(5));

        updateButtonStates();
    }

    private void styleButtonFull(Button btn, String color) {
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                "-fx-font-size: 11; -fx-cursor: hand; -fx-pref-width: 230; " +
                "-fx-background-radius: 3; -fx-padding: 8;");
        btn.setMaxWidth(Double.MAX_VALUE);
    }

    private void styleButtonHalf(Button btn, String color) {
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                "-fx-font-size: 11; -fx-cursor: hand; -fx-pref-width: 110; " +
                "-fx-background-radius: 3; -fx-padding: 8;");
    }

    public Node getView() {
        return root;
    }

    // ------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------

    private void startNewGame() {
        try {
            controller.startNewGame(4);

            // Activer l'IA pour les joueurs 2, 3, 4
            List<Player> players = facade.getPlayers();
            for (int i = 1; i < 4; i++) {
                controller.setAIStrategy(players.get(i).getName(),
                        new g62876.dev3.labyrinthe.model.ai.RandomStrategy());
            }

            forfeitButton.setDisable(false);
            updateStatus();
            app.refreshAll();
            updateButtonStates();

            showInfo("Nouvelle partie demarree\nVous etes le joueur RED\n3 Bots: YELLOW, GREEN, BLUE");
        } catch (Exception e) {
            showError("Erreur au demarrage : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void forfeit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Abandonner");
        alert.setHeaderText("Etes-vous sur ?");
        alert.setContentText("La partie sera terminee.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                controller.forfeit();
                forfeitButton.setDisable(true);
                updateStatus();
                app.refreshAll();
                updateButtonStates();
                showInfo("Partie abandonnee");
            }
        });
    }

    private void rotateTile() {
        if (facade.getBoard() == null) {
            showError("Aucune partie en cours");
            return;
        }
        controller.rotateFreeTile();
        app.refreshAll();
    }

    private void endTurn() {
        if (!controller.hasInsertedThisTurn()) {
            showWarning("Vous devez d'abord inserer une tuile");
            return;
        }

        controller.endTurn();

        if (controller.isGameOver()) {
            Player winner = controller.getWinner();
            showGameOver(winner);
            forfeitButton.setDisable(true);
        }

        updateStatus();
        app.refreshAll();
    }

    // ------------------------------------------------------------
    // Statut + boutons undo/redo
    // ------------------------------------------------------------

    private void updateButtonStates() {
        undoButton.setDisable(!controller.canUndo());
        redoButton.setDisable(!controller.canRedo());
    }

    public void updateStatus() {
        updateButtonStates();

        if (controller.isGameOver()) {
            Player winner = controller.getWinner();
            statusLabel.setText("Victoire : " +
                    (winner != null ? winner.getName() : "Aucun"));
            statusLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #2ecc71; -fx-wrap-text: true;");
            return;
        }

        Player current = facade.getCurrentPlayer();
        if (current == null) {
            statusLabel.setText("Demarrez une nouvelle partie");
            statusLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #ecf0f1; -fx-wrap-text: true;");
            return;
        }

        String phase = facade.hasInsertedThisTurn() ? "DEPLACEMENT" : "INSERTION";
        String playerType = current.getName().equals("Joueur 1") ? " (VOUS)" : " (BOT)";

        statusLabel.setText("Joueur: " + current.getName() + playerType +
                "\nCouleur: " + current.getColor() +
                "\nPhase: " + phase);
        statusLabel.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-text-fill: #3498db; -fx-wrap-text: true;");
    }

    // ------------------------------------------------------------
    // Boites de dialogue
    // ------------------------------------------------------------

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Attention");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showGameOver(Player winner) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Partie Terminee");
        alert.setHeaderText("Victoire !");

        if (winner != null) {
            String winnerType = winner.getName().equals("Joueur 1") ? " (VOUS)" : " (BOT)";
            alert.setContentText(
                    "Le vainqueur est " + winner.getName() + winnerType +
                            " (" + winner.getColor() + ")\n" +
                            "Objectifs completes : " + winner.getCompletedObjectives()
            );
        } else {
            alert.setContentText("Partie terminee sans vainqueur");
        }

        alert.showAndWait();
    }
}
