package com.comp2042;

import com.comp2042.logic.bricks.Brick;
import com.comp2042.logic.bricks.BrickGenerator;
import com.comp2042.logic.bricks.RandomBrickGenerator;

import java.awt.Point;

/**
 * Main implementation of the Board interface.
 * Handles brick movement, rotation, merging, row clearing, and score updates.
 */
public final class SimpleBoard implements Board {

    private final int width;
    private final int height;
    private final BrickGenerator brickGenerator;
    private final BrickRotator brickRotator;
    private int[][] currentGameMatrix;
    private Point currentBrickPosition;
    private final Score score;

    private int[][] lastBrickShape = null;
    private Point lastBrickPosition = null;

    /**
     * Creates a board with the given height and width.
     */
    public SimpleBoard(int height, int width) {
        this.height = height;
        this.width = width;
        this.currentGameMatrix = new int[height][width];
        this.brickGenerator = new RandomBrickGenerator();
        this.brickRotator = new BrickRotator();
        this.score = new Score();
        this.currentBrickPosition = new Point(0, 0);
    }

    /**
     * Moves the current brick one row down.
     *
     * @return true if the move succeeded, false if collision happened
     */
    @Override
    public boolean moveBrickDown() {
        int[][] brick = brickRotator.getCurrentShape();
        Point newPos = new Point(currentBrickPosition.x, currentBrickPosition.y + 1);

        if (collidesAt(currentGameMatrix, brick, newPos.x, newPos.y)) {
            return false;
        }
        currentBrickPosition = newPos;
        return true;
    }

    /**
     * Moves the brick left by one column.
     *
     * @return true if moved, false if collision or boundary
     */
    @Override
    public boolean moveBrickLeft() {
        int[][] brick = brickRotator.getCurrentShape();
        int minCol = getMinCol(brick);
        int realLeftX = currentBrickPosition.x + minCol;
        if (realLeftX <= 0) {
            return false;
        }
        Point newPos = new Point(currentBrickPosition.x - 1, currentBrickPosition.y);
        if (collidesAt(currentGameMatrix, brick, newPos.x, newPos.y)) {
            return false;
        }
        currentBrickPosition = newPos;
        return true;
    }

    /**
     * Moves the brick right by one column.
     */
    @Override
    public boolean moveBrickRight() {
        int[][] brick = brickRotator.getCurrentShape();
        Point newPos = new Point(currentBrickPosition.x + 1, currentBrickPosition.y);
        if (collidesAt(currentGameMatrix, brick, newPos.x, newPos.y)) {
            return false;
        }
        currentBrickPosition = newPos;
        return true;
    }

    /**
     * Rotates the brick to its next rotation state.
     *
     * @return true if rotation is valid, false if it collides
     */
    @Override
    public boolean rotateLeftBrick() {
        NextShapeInfo next = brickRotator.getNextShape();
        int[][] rotated = next.getShape();
        if (collidesAt(currentGameMatrix, rotated, currentBrickPosition.x, currentBrickPosition.y)) {
            return false;
        }
        brickRotator.setCurrentShape(next.getPosition());
        return true;
    }

    /**
     * Creates a new random brick at the top of the board.
     *
     * @return true if it immediately collides (game over), otherwise false
     */
    @Override
    public boolean createNewBrick() {
        Brick b = brickGenerator.getBrick();
        brickRotator.setBrick(b);
        int[][] brick = brickRotator.getCurrentShape();

        int minCol = getMinCol(brick);
        int maxCol = getMaxCol(brick);
        int brickEffectiveWidth = maxCol - minCol + 1;

        int startX = (width - brickEffectiveWidth) / 2 - minCol;
        if (startX < 0) startX = 0;

        currentBrickPosition = new Point(startX, 0);
        return collidesAt(currentGameMatrix, brick, currentBrickPosition.x, currentBrickPosition.y);
    }

    /**
     * @return a safe copy of the current board matrix
     */
    @Override
    public int[][] getBoardMatrix() {
        return MatrixOperations.copy(currentGameMatrix);
    }

    /**
     * Provides data needed for rendering the board and next brick.
     */
    @Override
    public ViewData getViewData() {
        int[][] brick = brickRotator.getCurrentShape();
        int[][] next = brickGenerator.getNextBrick().getShapeMatrix().get(0);
        return new ViewData(brick, currentBrickPosition.x, currentBrickPosition.y, next);
    }

    /**
     * Merges the current brick into the background matrix (fixed position).
     */
    @Override
    public void mergeBrickToBackground() {
        int[][] brick = brickRotator.getCurrentShape();

        lastBrickShape = MatrixOperations.copy(brick);
        lastBrickPosition = new Point(currentBrickPosition);

        currentGameMatrix = MatrixOperations.merge(
                currentGameMatrix,
                brick,
                currentBrickPosition.x,
                currentBrickPosition.y
        );
    }

    /**
     * Clears any full rows and returns the result.
     */
    @Override
    public ClearRow clearRows() {
        ClearRow cr = MatrixOperations.checkRemoving(currentGameMatrix);
        currentGameMatrix = cr.getNewMatrix();
        return cr;
    }

    /**
     * @return the score object for this board
     */
    @Override
    public Score getScore() {
        return score;
    }

    /**
     * Resets everything and starts a new game.
     */
    @Override
    public void newGame() {
        currentGameMatrix = new int[height][width];
        score.reset();
        lastBrickShape = null;
        lastBrickPosition = null;
        createNewBrick();
    }

    /**
     * Removes the last merged brick (used for animations or undo-like behavior).
     */
    public void removeLastFixedBrick() {
        if (lastBrickShape == null || lastBrickPosition == null) return;

        int[][] shape = lastBrickShape;
        int baseX = lastBrickPosition.x;
        int baseY = lastBrickPosition.y;

        for (int i = 0; i < shape.length; i++) {
            for (int j = 0; j < shape[i].length; j++) {
                if (shape[i][j] != 0) {
                    int tx = baseX + j;
                    int ty = baseY + i;
                    if (tx >= 0 && tx < width && ty >= 0 && ty < height) {
                        currentGameMatrix[ty][tx] = 0;
                    }
                }
            }
        }

        lastBrickShape = null;
        lastBrickPosition = null;
    }

    /**
     * Replaces the board matrix with a new one (defensive copy).
     */
    public void updateBoardMatrix(int[][] newMatrix) {
        if (newMatrix == null) return;
        this.currentGameMatrix = MatrixOperations.copy(newMatrix);
    }

    /**
     * Checks if brick at (x, y) collides with walls or other blocks.
     */
    private boolean collidesAt(int[][] matrix, int[][] brick, int x, int y) {
        if (matrix == null || brick == null) return true;
        int rows = matrix.length;
        int cols = matrix[0].length;

        for (int i = 0; i < brick.length; i++) {
            for (int j = 0; j < brick[i].length; j++) {
                if (brick[i][j] == 0) continue;

                int tx = x + j;
                int ty = y + i;

                if (tx < 0 || ty < 0 || tx >= cols || ty >= rows) return true;
                if (matrix[ty][tx] != 0) return true;
            }
        }
        return false;
    }

    /**
     * Gets the leftmost non-empty column of a brick.
     */
    private int getMinCol(int[][] brick) {
        for (int col = 0; col < brick[0].length; col++) {
            for (int row = 0; row < brick.length; row++) {
                if (brick[row][col] != 0) return col;
            }
        }
        return 0;
    }

    /**
     * Gets the rightmost non-empty column of a brick.
     */
    private int getMaxCol(int[][] brick) {
        for (int col = brick[0].length - 1; col >= 0; col--) {
            for (int row = 0; row < brick.length; row++) {
                if (brick[row][col] != 0) return col;
            }
        }
        return brick[0].length - 1;
    }
}
