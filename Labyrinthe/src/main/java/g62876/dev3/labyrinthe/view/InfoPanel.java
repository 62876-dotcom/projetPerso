package g62876.dev3.labyrinthe.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import g62876.dev3.labyrinthe.model.Player;
import g62876.dev3.labyrinthe.model.Treasure;

/**
 * Panneau d'informations du joueur courant.
 */
public class InfoPanel {
    private final VBox root;
    private final Label titleLabel;
    private final Label playerInfoLabel;
    private final ImageView objectiveImageView;
    private final Label objectiveLabel;
    private final Label scoreLabel;

    public InfoPanel() {
        titleLabel = new Label("JOUEUR ACTUEL");
        titleLabel.setFont(Font.font("Arial", 16));
        titleLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #ecf0f1;");

        playerInfoLabel = new Label("Demarrez une partie");
        playerInfoLabel.setWrapText(true);
        playerInfoLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #ecf0f1;");
        playerInfoLabel.setMaxWidth(240);

        // Image de l'objectif courant
        objectiveImageView = new ImageView();
        objectiveImageView.setFitWidth(100);
        objectiveImageView.setFitHeight(100);
        objectiveImageView.setPreserveRatio(true);
        objectiveImageView.setSmooth(true);
        objectiveImageView.setVisible(false);

        objectiveLabel = new Label("Objectif:");
        objectiveLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #f39c12;");
        objectiveLabel.setVisible(false);

        scoreLabel = new Label("Score: 0");
        scoreLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #2ecc71;");

        VBox content = new VBox(12,
                titleLabel,
                playerInfoLabel,
                scoreLabel,
                objectiveLabel,
                objectiveImageView
        );
        content.setPadding(new Insets(15));
        content.setAlignment(Pos.TOP_CENTER);
        content.setStyle("-fx-background-color: #34495e; -fx-border-color: #1a252f; -fx-border-width: 2; -fx-border-radius: 5;");
        content.setPrefWidth(260);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        root = new VBox(scrollPane);
        root.setPrefWidth(280);
    }

    public Node getView() {
        return root;
    }

    /**
     * Met a jour avec les informations du joueur.
     */
    public void updatePlayer(Player player) {
        if (player == null) {
            playerInfoLabel.setText("Demarrez une partie");
            scoreLabel.setVisible(false);
            objectiveLabel.setVisible(false);
            objectiveImageView.setVisible(false);
            return;
        }

        // Info du joueur
        playerInfoLabel.setText(
                "Nom: " + player.getName() + "\n" +
                        "Couleur: " + player.getColor() + "\n" +
                        "Position: " + player.getPosition()
        );

        // Score
        scoreLabel.setText("Tresors trouves: " + player.getCompletedObjectives());
        scoreLabel.setVisible(true);

        // Objectif courant
        Treasure objective = player.getCurrentObjective();
        if (objective != null) {
            objectiveLabel.setText("Objectif actuel:");
            objectiveLabel.setVisible(true);

            // Charger l'image du tresor
            try {
                String imagePath = "/images/" + objective.getImageFile();
                Image image = new Image(getClass().getResourceAsStream(imagePath));
                objectiveImageView.setImage(image);
                objectiveImageView.setVisible(true);
            } catch (Exception e) {
                objectiveImageView.setVisible(false);
                objectiveLabel.setText("Objectif: " + objective.displayName());
            }
        } else {
            objectiveLabel.setText("Aucun objectif restant!");
            objectiveLabel.setVisible(true);
            objectiveImageView.setVisible(false);
        }
    }

    /**
     * Affiche une notification de tresor trouve.
     */
    public void showTreasureFound(Treasure treasure, int newScore) {
        objectiveLabel.setText("TRESOR TROUVE!\n" + treasure.displayName());
        objectiveLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #f1c40f;");

        // Remettre le style normal apres 2 secondes
        new Thread(() -> {
            try {
                Thread.sleep(2000);
                javafx.application.Platform.runLater(() -> {
                    objectiveLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #f39c12;");
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}
