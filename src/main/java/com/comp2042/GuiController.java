package com.comp2042;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class GuiController implements Initializable {

    private static final int BRICK_SIZE = 20;
    private static final int FALL_INTERVAL = 400;
    private static final int BRICK_ARC = 4;
    private static final int BRICK_STROKE_WIDTH = 1;

    @FXML private GridPane gamePanel;
    @FXML private Group groupNotification;
    @FXML private GridPane brickPanel;
    @FXML private GameOverPanel gameOverPanel;
    @FXML private Label scoreLabel;
    @FXML private Button pauseButton;
    @FXML private Button newGameButton;

    private Rectangle[][] displayMatrix;
    private Rectangle[][] brickRectangles;
    private InputEventListener eventListener;
    private Timeline fallTimeline;
    private final BooleanProperty isPaused = new SimpleBooleanProperty(false);
    private final BooleanProperty isGameOver = new SimpleBooleanProperty(false);

    private VBox zSkillBox;
    private StackPane zSkillIcon;
    private Label zCooldownLabel;
    private final int Z_SKILL_COOLDOWN = 20;
    private int zSkillTimeLeft = Z_SKILL_COOLDOWN;
    private Timeline zSkillTimeline;

    private VBox xSkillBox;
    private StackPane xSkillIcon;
    private Label xCooldownLabel;
    private final int X_SKILL_COOLDOWN = 30;
    private int xSkillTimeLeft = X_SKILL_COOLDOWN;
    private Timeline xSkillTimeline;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadDigitalFont();
        initGamePanel();
        initGameOverPanel();
        initTextEffects();
        initSkillUI();
    }

    private void loadDigitalFont() {
        try {
            URL fontUrl = getClass().getClassLoader().getResource("digital.ttf");
            if (fontUrl != null) Font.loadFont(fontUrl.toExternalForm(), 38);
        } catch (Exception e) {
            System.err.println("Loading failed. Using default font.：" + e.getMessage());
        }
    }

    private void initGamePanel() {
        gamePanel.setFocusTraversable(true);
        gamePanel.requestFocus();
        gamePanel.setOnKeyPressed(this::handleKeyPress);
        gamePanel.setHgap(1);
        gamePanel.setVgap(1);
        gamePanel.setLayoutX(36);
        gamePanel.setLayoutY(30);
        gamePanel.setPrefWidth((BRICK_SIZE + gamePanel.getHgap()) * 10 - gamePanel.getHgap());
        gamePanel.setPrefHeight((BRICK_SIZE + gamePanel.getVgap()) * 20 - gamePanel.getVgap());
    }

    private void initGameOverPanel() {
        gameOverPanel.setVisible(false);
    }

    private void initTextEffects() {
    }

    private void handleKeyPress(KeyEvent keyEvent) {
        if (isGameOver.get()) {
            if (keyEvent.getCode() == KeyCode.N) newGame(null);
            keyEvent.consume();
            return;
        }

        KeyCode code = keyEvent.getCode();
        switch (code) {
            case LEFT:
            case A:
                if (!isPaused.get()) refreshBrick(eventListener.onLeftEvent(new MoveEvent(EventType.LEFT, EventSource.USER)));
                break;
            case RIGHT:
            case D:
                if (!isPaused.get()) refreshBrick(eventListener.onRightEvent(new MoveEvent(EventType.RIGHT, EventSource.USER)));
                break;
            case UP:
            case W:
                if (!isPaused.get()) refreshBrick(eventListener.onRotateEvent(new MoveEvent(EventType.ROTATE, EventSource.USER)));
                break;
            case DOWN:
            case S:
                if (!isPaused.get()) moveBrickDown(new MoveEvent(EventType.DOWN, EventSource.USER));
                break;
            case P:
            case SPACE:
                togglePause();
                break;
            case N:
                newGame(null);
                break;
            case Z:
                if (!isPaused.get() && zSkillTimeLeft <= 0) {
                    triggerZSkill();
                    startZSkillCooldown();
                }
                break;
            case X:
                if (!isPaused.get() && xSkillTimeLeft <= 0) {
                    triggerXSkill();
                    startXSkillCooldown();
                }
                break;
            default:
                break;
        }
        keyEvent.consume();
    }

    public void initGameView(int[][] boardMatrix, ViewData viewData) {
        initBackgroundBricks(boardMatrix);
        initCurrentBrick(viewData);
        initFallTimeline();
    }

    private void initBackgroundBricks(int[][] boardMatrix) {
        displayMatrix = new Rectangle[boardMatrix.length][boardMatrix[0].length];
        gamePanel.setHgap(1);
        gamePanel.setVgap(1);
        for (int row = 0; row < boardMatrix.length; row++) {
            for (int col = 0; col < boardMatrix[row].length; col++) {
                Rectangle brick = new Rectangle(BRICK_SIZE, BRICK_SIZE);
                setBrickStyle(brick, boardMatrix[row][col]);
                displayMatrix[row][col] = brick;
                gamePanel.add(brick, col, row);
            }
        }
    }

    private void initCurrentBrick(ViewData viewData) {
        int[][] brickMatrix = viewData.getBrickData();
        brickRectangles = new Rectangle[brickMatrix.length][brickMatrix[0].length];
        brickPanel.getChildren().clear();
        brickPanel.setHgap(1);
        brickPanel.setVgap(1);
        for (int row = 0; row < brickMatrix.length; row++) {
            for (int col = 0; col < brickMatrix[row].length; col++) {
                Rectangle brick = new Rectangle(BRICK_SIZE, BRICK_SIZE);
                setBrickStyle(brick, brickMatrix[row][col]);
                brickRectangles[row][col] = brick;
                brickPanel.add(brick, col, row);
            }
        }
        updateBrickPosition(viewData);
    }

    private void setBrickStyle(Rectangle brick, int colorCode) {
        brick.setFill(getBrickColor(colorCode));
        brick.setArcHeight(BRICK_ARC);
        brick.setArcWidth(BRICK_ARC);
        brick.setStrokeWidth(BRICK_STROKE_WIDTH);
        brick.setStroke(colorCode == 0 ? Color.TRANSPARENT : Color.BLACK);
    }

    private Paint getBrickColor(int colorCode) {
        return switch (colorCode) {
            case 0 -> Color.TRANSPARENT;
            case 1 -> Color.AQUA;
            case 2 -> Color.BLUEVIOLET;
            case 3 -> Color.DARKGREEN;
            case 4 -> Color.YELLOW;
            case 5 -> Color.RED;
            case 6 -> Color.BEIGE;
            case 7 -> Color.BURLYWOOD;
            default -> Color.WHITE;
        };
    }

    private void updateBrickPosition(ViewData viewData) {
        if (isPaused.get()) return;
        int x = viewData.getxPosition();
        int y = viewData.getyPosition();
        double layoutX = gamePanel.getLayoutX() + (x * (BRICK_SIZE + gamePanel.getHgap()));
        double layoutY = gamePanel.getLayoutY() + (y * (BRICK_SIZE + gamePanel.getVgap()));
        brickPanel.setLayoutX(layoutX);
        brickPanel.setLayoutY(layoutY);
    }

    public void refreshBrick(ViewData viewData) {
        updateBrickPosition(viewData);
        int[][] brickMatrix = viewData.getBrickData();
        if (brickRectangles == null
                || brickRectangles.length != brickMatrix.length
                || brickRectangles[0].length != brickMatrix[0].length) {
            brickPanel.getChildren().clear();
            brickRectangles = new Rectangle[brickMatrix.length][brickMatrix[0].length];
            for (int row = 0; row < brickMatrix.length; row++) {
                for (int col = 0; col < brickMatrix[row].length; col++) {
                    Rectangle brick = new Rectangle(BRICK_SIZE, BRICK_SIZE);
                    setBrickStyle(brick, brickMatrix[row][col]);
                    brickRectangles[row][col] = brick;
                    brickPanel.add(brick, col, row);
                }
            }
        } else {
            for (int row = 0; row < brickMatrix.length; row++) {
                for (int col = 0; col < brickMatrix[row].length; col++) {
                    setBrickStyle(brickRectangles[row][col], brickMatrix[row][col]);
                }
            }
        }
    }

    public void refreshGameBackground(int[][] boardMatrix) {
        for (int row = 0; row < boardMatrix.length; row++) {
            for (int col = 0; col < boardMatrix[row].length; col++) {
                setBrickStyle(displayMatrix[row][col], boardMatrix[row][col]);
            }
        }
    }

    private void moveBrickDown(MoveEvent event) {
        if (isPaused.get()) return;
        DownData downData = eventListener.onDownEvent(event);
        if (downData.getClearRow() != null && downData.getClearRow().getLinesRemoved() > 0) {
            NotificationPanel bonusPanel = new NotificationPanel("+" + downData.getClearRow().getScoreBonus());
            groupNotification.getChildren().add(bonusPanel);
            bonusPanel.showScore(groupNotification.getChildren());
        }
        refreshBrick(downData.getViewData());
        gamePanel.requestFocus();
    }

    private void initFallTimeline() {
        fallTimeline = new Timeline(new KeyFrame(
                Duration.millis(FALL_INTERVAL),
                ae -> moveBrickDown(new MoveEvent(EventType.DOWN, EventSource.THREAD))
        ));
        fallTimeline.setCycleCount(Timeline.INDEFINITE);
        fallTimeline.play();
    }

    private void togglePause() {
        isPaused.set(!isPaused.get());
        if (isPaused.get()) {
            if (fallTimeline != null) fallTimeline.pause();
            if (zSkillTimeline != null) zSkillTimeline.pause();
            if (xSkillTimeline != null) xSkillTimeline.pause();
            pauseButton.setText("Resume");
        } else {
            if (fallTimeline != null) fallTimeline.play();
            if (zSkillTimeline != null) zSkillTimeline.play();
            if (xSkillTimeline != null) xSkillTimeline.play();
            pauseButton.setText("Pause");
        }
        gamePanel.requestFocus();
    }

    public void bindScore(IntegerProperty scoreProperty) {
        scoreLabel.textProperty().bind(scoreProperty.asString("Score: %d"));
    }

    public void gameOver() {
        if (fallTimeline != null) fallTimeline.stop();
        if (zSkillTimeline != null) zSkillTimeline.stop();
        if (xSkillTimeline != null) xSkillTimeline.stop();
        gameOverPanel.setVisible(true);
        isGameOver.set(true);
        pauseButton.setDisable(true);
    }

    @FXML
    public void newGame(ActionEvent actionEvent) {
        if (fallTimeline != null) fallTimeline.stop();
        gameOverPanel.setVisible(false);
        isGameOver.set(false);
        isPaused.set(false);
        eventListener.createNewGame();
        gamePanel.requestFocus();
        if (fallTimeline != null) fallTimeline.play();
        pauseButton.setText("Pause");
        pauseButton.setDisable(false);

        startZSkillCooldown();
        startXSkillCooldown();
    }

    @FXML
    public void pauseGame(ActionEvent actionEvent) {
        togglePause();
    }

    public void setEventListener(InputEventListener eventListener) {
        this.eventListener = eventListener;
    }

    private void initSkillUI() {
        zSkillIcon = new StackPane();
        zSkillIcon.setPrefSize(BRICK_SIZE, BRICK_SIZE);
        zSkillIcon.setMinSize(BRICK_SIZE, BRICK_SIZE);
        zSkillIcon.setMaxSize(BRICK_SIZE, BRICK_SIZE);
        zSkillIcon.setStyle("-fx-background-color: #2196F3; -fx-border-color: black; -fx-border-width: 1;");
        Label zLabel = new Label("Z");
        zLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14;");
        zSkillIcon.getChildren().add(zLabel);
        zCooldownLabel = new Label(String.valueOf(Z_SKILL_COOLDOWN));
        zCooldownLabel.setTextAlignment(TextAlignment.CENTER);
        zCooldownLabel.setAlignment(Pos.CENTER);
        int cdWidth = BRICK_SIZE * 2;
        zCooldownLabel.setPrefWidth(cdWidth);
        zCooldownLabel.setMinWidth(cdWidth);
        zCooldownLabel.setMaxWidth(cdWidth);
        zCooldownLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
        zCooldownLabel.setVisible(true);
        zSkillBox = new VBox(2);
        zSkillBox.setAlignment(Pos.TOP_CENTER);
        zSkillBox.getChildren().addAll(zSkillIcon, zCooldownLabel);

        xSkillIcon = new StackPane();
        xSkillIcon.setPrefSize(BRICK_SIZE, BRICK_SIZE);
        xSkillIcon.setMinSize(BRICK_SIZE, BRICK_SIZE);
        xSkillIcon.setMaxSize(BRICK_SIZE, BRICK_SIZE);
        xSkillIcon.setStyle("-fx-background-color: #1976D2; -fx-border-color: black; -fx-border-width: 1;");
        Label xLabel = new Label("X");
        xLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14;");
        xSkillIcon.getChildren().add(xLabel);
        xCooldownLabel = new Label(String.valueOf(X_SKILL_COOLDOWN));
        xCooldownLabel.setTextAlignment(TextAlignment.CENTER);
        xCooldownLabel.setAlignment(Pos.CENTER);
        xCooldownLabel.setPrefWidth(cdWidth);
        xCooldownLabel.setMinWidth(cdWidth);
        xCooldownLabel.setMaxWidth(cdWidth);
        xCooldownLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
        xCooldownLabel.setVisible(true);
        xSkillBox = new VBox(2);
        xSkillBox.setAlignment(Pos.TOP_CENTER);
        xSkillBox.getChildren().addAll(xSkillIcon, xCooldownLabel);

        Pane rootPane = (Pane) gamePanel.getParent();
        rootPane.getChildren().addAll(zSkillBox, xSkillBox);

        double layoutX = gamePanel.getLayoutX() + gamePanel.getPrefWidth() + 8;
        double layoutY = gamePanel.getLayoutY() + 8;
        zSkillBox.setLayoutX(layoutX);
        zSkillBox.setLayoutY(layoutY);

        double unit = BRICK_SIZE + gamePanel.getVgap();
        double xLayoutX = layoutX;
        double xLayoutY = layoutY + unit * 3;
        xSkillBox.setLayoutX(xLayoutX);
        xSkillBox.setLayoutY(xLayoutY);

        startZSkillCooldown();
        startXSkillCooldown();
    }

    private void startZSkillCooldown() {
        zSkillTimeLeft = Z_SKILL_COOLDOWN;
        zCooldownLabel.setText(String.valueOf(zSkillTimeLeft));
        zCooldownLabel.setVisible(true);
        if (zSkillTimeline != null) zSkillTimeline.stop();
        zSkillTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (!isPaused.get()) {
                zSkillTimeLeft--;
                if (zSkillTimeLeft > 0) {
                    zCooldownLabel.setText(String.valueOf(zSkillTimeLeft));
                } else {
                    zCooldownLabel.setText("0");
                    zCooldownLabel.setVisible(false);
                    zSkillTimeline.stop();
                }
            }
        }));
        zSkillTimeline.setCycleCount(Timeline.INDEFINITE);
        zSkillTimeline.play();
    }

    private void startXSkillCooldown() {
        xSkillTimeLeft = X_SKILL_COOLDOWN;
        xCooldownLabel.setText(String.valueOf(xSkillTimeLeft));
        xCooldownLabel.setVisible(true);
        if (xSkillTimeline != null) xSkillTimeline.stop();
        xSkillTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (!isPaused.get()) {
                xSkillTimeLeft--;
                if (xSkillTimeLeft > 0) {
                    xCooldownLabel.setText(String.valueOf(xSkillTimeLeft));
                } else {
                    xCooldownLabel.setText("0");
                    xCooldownLabel.setVisible(false);
                    xSkillTimeline.stop();
                }
            }
        }));
        xSkillTimeline.setCycleCount(Timeline.INDEFINITE);
        xSkillTimeline.play();
    }

    private void triggerZSkill() {
        if (!(eventListener instanceof GameController)) return;
        SimpleBoard board = ((GameController) eventListener).getBoard();

        int[][] matrix = board.getBoardMatrix();
        int height = matrix.length;
        int width = matrix[0].length;
        List<Integer> candidateRows = new ArrayList<>();
        for (int row = 0; row < height; row++) {
            boolean hasBlock = false;
            for (int col = 0; col < width; col++) {
                if (matrix[row][col] != 0) {
                    hasBlock = true;
                    break;
                }
            }
            if (hasBlock) candidateRows.add(row);
        }
        if (candidateRows.isEmpty()) return;

        int randomIndex = (int) (Math.random() * candidateRows.size());
        int targetRow = candidateRows.get(randomIndex);

        for (int col = 0; col < width; col++) matrix[targetRow][col] = 0;

        for (int col = 0; col < width; col++) {
            int writeRow = height - 1;
            for (int r = height - 1; r >= 0; r--) {
                if (matrix[r][col] != 0) {
                    int val = matrix[r][col];
                    matrix[r][col] = 0;
                    matrix[writeRow][col] = val;
                    writeRow--;
                }
            }
        }

        board.updateBoardMatrix(matrix);
        refreshGameBackground(matrix);
    }

    private void triggerXSkill() {
        if (!(eventListener instanceof GameController)) return;
        SimpleBoard board = ((GameController) eventListener).getBoard();

        board.removeLastFixedBrick();
        refreshGameBackground(board.getBoardMatrix());
    }
}