package com.comp2042;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for common matrix operations used in the game.
 * Includes collision checks, merging bricks, clearing rows, and deep copies.
 */
public final class MatrixOperations {

    /** Private constructor to prevent instantiation. */
    private MatrixOperations() {}

    /**
     * Checks if the given brick overlaps with the matrix at position (x, y).
     *
     * @param matrix the game board matrix
     * @param brick the brick matrix
     * @param x target x-position
     * @param y target y-position
     * @return true if the brick collides with borders or existing blocks
     */
    public static boolean intersect(final int[][] matrix, final int[][] brick, int x, int y) {
        if (matrix == null || brick == null) return false;

        int rows = matrix.length;
        int cols = matrix[0].length;

        for (int i = 0; i < brick.length; i++) {
            for (int j = 0; j < brick[i].length; j++) {

                if (brick[i][j] == 0) continue;

                int targetX = x + j;
                int targetY = y + i;

                // Outside game board
                if (targetX < 0 || targetY < 0 || targetX >= cols || targetY >= rows) {
                    return true;
                }
                // Collides with existing block
                if (matrix[targetY][targetX] != 0) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks whether a target position is outside matrix boundaries.
     *
     * @param matrix the board matrix
     * @param targetX x-position to check
     * @param targetY y-position to check
     * @return true if out of bounds
     */
    private static boolean checkOutOfBound(int[][] matrix, int targetX, int targetY) {
        if (matrix == null || matrix.length == 0 || matrix[0].length == 0) {
            return true;
        }
        return targetX < 0 || targetY < 0 || targetX >= matrix[0].length || targetY >= matrix.length;
    }

    /**
     * Creates a deep copy of a 2D matrix.
     *
     * @param original the original matrix
     * @return a copied matrix, or null if original is null
     */
    public static int[][] copy(int[][] original) {
        if (original == null) {
            return null;
        }
        int[][] copy = new int[original.length][];
        for (int i = 0; i < original.length; i++) {
            copy[i] = Arrays.copyOf(original[i], original[i].length);
        }
        return copy;
    }

    /**
     * Merges a brick into the board matrix at (x, y).
     *
     * @param filledFields current board matrix
     * @param brick the brick matrix
     * @param x column position
     * @param y row position
     * @return a new matrix with the brick merged in
     */
    public static int[][] merge(int[][] filledFields, int[][] brick, int x, int y) {
        int[][] copy = copy(filledFields);
        if (copy == null || brick == null) return copy;

        int rows = copy.length;
        int cols = copy[0].length;

        for (int i = 0; i < brick.length; i++) {
            for (int j = 0; j < brick[i].length; j++) {

                if (brick[i][j] == 0) continue;

                int targetX = x + j;
                int targetY = y + i;

                if (targetX >= 0 && targetY >= 0 && targetY < rows && targetX < cols) {
                    copy[targetY][targetX] = brick[i][j];
                }
            }
        }
        return copy;
    }

    /**
     * Checks the matrix for full rows and clears them.
     *
     * @param matrix the current game board
     * @return a ClearRow object with lines removed, new matrix, and score bonus
     */
    public static ClearRow checkRemoving(final int[][] matrix) {
        if (matrix == null || matrix.length == 0) {
            return new ClearRow(0, matrix, 0);
        }

        int rows = matrix.length;
        int cols = matrix[0].length;

        int[][] tmp = new int[rows][cols];
        Deque<int[]> newRows = new ArrayDeque<>();
        List<Integer> clearedRows = new ArrayList<>();

        // Find rows to clear
        for (int i = 0; i < rows; i++) {
            boolean rowToClear = true;
            for (int j = 0; j < cols; j++) {
                if (matrix[i][j] == 0) {
                    rowToClear = false;
                    break;
                }
            }
            if (rowToClear) {
                clearedRows.add(i);
            } else {
                newRows.add(Arrays.copyOf(matrix[i], cols));
            }
        }

        // Refill matrix from bottom
        for (int i = rows - 1; i >= 0; i--) {
            int[] row = newRows.pollLast();
            if (row != null) {
                tmp[i] = row;
            } else {
                tmp[i] = new int[cols];
            }
        }

        int lines = clearedRows.size();
        int scoreBonus = 50 * lines * lines; // Simple scoring formula

        return new ClearRow(lines, tmp, scoreBonus);
    }

    /**
     * Deep-copies a list of 2D matrices.
     *
     * @param list the list to copy
     * @return a new list with copied matrices
     */
    public static List<int[][]> deepCopyList(List<int[][]> list) {
        return list.stream().map(MatrixOperations::copy).collect(Collectors.toList());
    }
}
