package com.comp2042;

/**
 * Controls the game logic and talks to the GUI.
 * Handles moving, rotating, and dropping bricks.
 */
public class GameController implements InputEventListener {

    private Board board = new SimpleBoard(20, 10);
    private final GuiController viewGuiController;

    /**
     * Sets up the game and connects it to the GUI.
     *
     * @param c the GUI controller
     */
    public GameController(GuiController c) {
        viewGuiController = c;
        board.createNewBrick();
        viewGuiController.setEventListener(this);
        viewGuiController.initGameView(board.getBoardMatrix(), board.getViewData());
        viewGuiController.bindScore(board.getScore().scoreProperty());
    }

    /**
     * Moves the brick down. Updates score and clears rows if needed.
     *
     * @param event the move event
     * @return info about cleared rows and current view
     */
    @Override
    public DownData onDownEvent(MoveEvent event) {
        boolean canMove = board.moveBrickDown();
        ClearRow clearRow = null;

        if (!canMove) {
            board.mergeBrickToBackground();
            clearRow = board.clearRows();
            if (clearRow.getLinesRemoved() > 0) {
                board.getScore().add(clearRow.getScoreBonus());
            }
            if (board.createNewBrick()) {
                viewGuiController.gameOver();
            }
            viewGuiController.refreshGameBackground(board.getBoardMatrix());
        } else {
            if (event.getEventSource() == EventSource.USER) {
                board.getScore().add(1);
            }
        }

        return new DownData(clearRow, board.getViewData());
    }

    /** Moves the brick left. */
    @Override
    public ViewData onLeftEvent(MoveEvent event) {
        board.moveBrickLeft();
        return board.getViewData();
    }

    /** Moves the brick right. */
    @Override
    public ViewData onRightEvent(MoveEvent event) {
        board.moveBrickRight();
        return board.getViewData();
    }

    /** Rotates the brick. */
    @Override
    public ViewData onRotateEvent(MoveEvent event) {
        board.rotateLeftBrick();
        return board.getViewData();
    }

    /** Starts a new game. */
    @Override
    public void createNewGame() {
        board.newGame();
        viewGuiController.refreshGameBackground(board.getBoardMatrix());
    }

    /** Gets the board as a SimpleBoard. */
    public SimpleBoard getBoard() {
        return (SimpleBoard) board;
    }
}
