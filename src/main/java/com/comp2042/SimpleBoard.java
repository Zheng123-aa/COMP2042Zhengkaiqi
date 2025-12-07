package com.comp2042;

import com.comp2042.logic.bricks.Brick;
import com.comp2042.logic.bricks.BrickGenerator;
import com.comp2042.logic.bricks.RandomBrickGenerator;

import java.awt.Point;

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

    public SimpleBoard(int height, int width) {
        this.height = height;
        this.width = width;
        this.currentGameMatrix = new int[height][width];
        this.brickGenerator = new RandomBrickGenerator();
        this.brickRotator = new BrickRotator();
        this.score = new Score();
        this.currentBrickPosition = new Point(0, 0);
    }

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

    @Override
    public int[][] getBoardMatrix() {
        return MatrixOperations.copy(currentGameMatrix);
    }

    @Override
    public ViewData getViewData() {
        int[][] brick = brickRotator.getCurrentShape();
        int[][] next = brickGenerator.getNextBrick().getShapeMatrix().get(0);
        return new ViewData(brick, currentBrickPosition.x, currentBrickPosition.y, next);
    }

    @Override
    public void mergeBrickToBackground() {
        int[][] brick = brickRotator.getCurrentShape();

        lastBrickShape = MatrixOperations.copy(brick);
        lastBrickPosition = new Point(currentBrickPosition);

        currentGameMatrix = MatrixOperations.merge(currentGameMatrix, brick, currentBrickPosition.x, currentBrickPosition.y);
    }

    @Override
    public ClearRow clearRows() {
        ClearRow cr = MatrixOperations.checkRemoving(currentGameMatrix);
        currentGameMatrix = cr.getNewMatrix();
        return cr;
    }

    @Override
    public Score getScore() {
        return score;
    }

    @Override
    public void newGame() {
        currentGameMatrix = new int[height][width];
        score.reset();
        lastBrickShape = null;
        lastBrickPosition = null;
        createNewBrick();
    }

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

    public void updateBoardMatrix(int[][] newMatrix) {
        if (newMatrix == null) return;
        this.currentGameMatrix = MatrixOperations.copy(newMatrix);
    }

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

    private int getMinCol(int[][] brick) {
        for (int col = 0; col < brick[0].length; col++) {
            for (int row = 0; row < brick.length; row++) {
                if (brick[row][col] != 0) return col;
            }
        }
        return 0;
    }

    private int getMaxCol(int[][] brick) {
        for (int col = brick[0].length - 1; col >= 0; col--) {
            for (int row = 0; row < brick.length; row++) {
                if (brick[row][col] != 0) return col;
            }
        }
        return brick[0].length - 1;
    }
}
