package ch.bfh.bti3001.quadstrike;

import java.util.Objects;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import javafx.geometry.*;
import javafx.scene.text.Text;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class JavaFXApp extends Application {

    private Game game;
    private Label currentPlayerLabel;
    private GridPane gameBoard;
    private VBox moveHistory;
    private Text resultText;
    private MediaPlayer mediaPlayer; // For playing music

    @Override
    public void start(@SuppressWarnings("exports") Stage stage) {
        stage.setTitle("QuadStrike");

        // Main layout
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Load the background image
        Image backgroundImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/background.jpg")));
        BackgroundImage bgImage = new BackgroundImage(
                backgroundImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true)
        );
        root.setBackground(new Background(bgImage));

        // Create the scene and apply CSS
        Scene scene = new Scene(root, 800, 600);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        // Top panel for game title
        Label titleLabel = new Label("QuadStrike");
        titleLabel.getStyleClass().add("title-label");

        HBox titleBox = new HBox(titleLabel);
        titleBox.setAlignment(Pos.CENTER);
        root.setTop(titleBox);

        // Left panel for player input
        VBox playerInput = new VBox(10);
        playerInput.setAlignment(Pos.CENTER_LEFT);

        Label player1Label = new Label("Player 1:");
        TextField player1Input = new TextField("Alice");
        Label player2Label = new Label("Player 2:");
        TextField player2Input = new TextField("Bob");

        Button startGameButton = new Button("Start new game");
        startGameButton.setOnAction(e -> startNewGame(player1Input.getText(), player2Input.getText()));

        playerInput.getChildren().addAll(player1Label, player1Input, player2Label, player2Input, startGameButton);

        // Center panel for game board
        gameBoard = new GridPane();
        gameBoard.setAlignment(Pos.CENTER);

        // Bottom panel for current player and result
        VBox bottomPanel = new VBox(10);
        bottomPanel.setAlignment(Pos.CENTER);
        currentPlayerLabel = new Label("Next player: ");
        resultText = new Text();
        resultText.getStyleClass().add("result-text");

        bottomPanel.getChildren().addAll(currentPlayerLabel, resultText);

        // Right panel for move history
        moveHistory = new VBox(10);
        moveHistory.setAlignment(Pos.TOP_CENTER);
        moveHistory.getStyleClass().add("move-history-container");

        Label moveHistoryLabel = new Label("Moves");
        moveHistory.getChildren().add(moveHistoryLabel);

        // Wrap moveHistory in a StackPane
        StackPane moveHistoryContainer = new StackPane(moveHistory);
        moveHistoryContainer.getStyleClass().add("move-history-container");

        // Set up layout
        root.setLeft(playerInput);
        root.setCenter(gameBoard);
        root.setBottom(bottomPanel);
        root.setRight(moveHistoryContainer);

        // Set the scene and show the stage
        stage.setScene(scene);
        stage.show();
    }

    private void startNewGame(String player1, String player2) {
        game = new Game(player1, player2);

        // Reset UI elements
        currentPlayerLabel.setText("Next player: " + game.getCurrentPlayer());
        resultText.setText("");
        moveHistory.getChildren().clear();
        moveHistory.getChildren().add(new Label("Moves"));

        // Clear the board
        updateBoard();

        // Remove the victory picture overlay (if displayed)
        Scene scene = currentPlayerLabel.getScene();
        BorderPane root = (BorderPane) scene.getRoot();
        root.setCenter(gameBoard);

        // Stop the music if it's playing
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
    }

    private void updateBoard() {
        gameBoard.getChildren().clear();

        int minX = game.getBoard().getMinX();
        int maxX = game.getBoard().getMaxX();
        int minY = game.getBoard().getMinY();
        int maxY = game.getBoard().getMaxY();

        for (int y = maxY; y >= minY; y--) {
            for (int x = minX; x <= maxX; x++) {
                Button cell = new Button();
                cell.setPrefSize(50, 50);
                cell.getStyleClass().add("game-board-button"); // Add CSS class for styling

                if (game.getBoard().isCrossed(x, y)) {
                    cell.setText("X");
                } else if (game.getBoard().isCircled(x, y)) {
                    cell.setText("O");
                }

                final int fx = x;
                final int fy = y;
                cell.setOnAction(e -> playMove(fx, fy));

                gameBoard.add(cell, x - minX, maxY - y);
            }
        }

        gameBoard.setHgap(10); // Horizontal spacing between cells
        gameBoard.setVgap(10); // Vertical spacing between cells


        // Add column and row numbers
        for (int x = minX; x <= maxX; x++) {
            Label colLabel = new Label(Integer.toString(x));
            gameBoard.add(colLabel, x - minX, maxY - minY + 1);
            GridPane.setHalignment(colLabel, HPos.CENTER);
        }

        for (int y = minY; y <= maxY; y++) {
            Label rowLabel = new Label(Integer.toString(y));
            gameBoard.add(rowLabel, maxX - minX + 1, maxY - y);
            GridPane.setValignment(rowLabel, VPos.CENTER);
        }
    }

    private void playMove(int x, int y) {
        if (resultText.getText().isEmpty()) {
            try {
                game.play(new Move(x, y));
                updateBoard();
                currentPlayerLabel.setText("Next player: " + game.getCurrentPlayer());
                addMoveToHistory(game.getCurrentPlayer(), x, y);

                if (game.gameOver()) {
                    resultText.setText(game.getCurrentPlayer() + " WINS THE GAME");
                    showVictoryPicture();
                    playVictoryMusic();
                }
            } catch (RuntimeException ex) {
                showAlert("Invalid move", ex.getMessage());
            }
        }
    }

    private void showVictoryPicture() {
        Image victoryImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/giphy.gif")));
        ImageView imageView = new ImageView(victoryImage);
        imageView.setFitWidth(400);
        imageView.setPreserveRatio(true);

        StackPane overlay = new StackPane(imageView);
        overlay.getStyleClass().add("overlay");

        Scene scene = currentPlayerLabel.getScene();
        BorderPane root = (BorderPane) scene.getRoot();
        root.setCenter(overlay);
    }

    private void playVictoryMusic() {
        try {
            String musicFile = Objects.requireNonNull(getClass().getResource("/victory.mp3")).toExternalForm();
            Media media = new Media(musicFile);
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();
        } catch (Exception e) {
            showAlert("Music Error", "Unable to play victory music.");
        }
    }

    private void addMoveToHistory(String player, int x, int y) {
        Label moveLabel = new Label(player + ": " + x + "/" + y);
        moveHistory.getChildren().add(moveLabel);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
