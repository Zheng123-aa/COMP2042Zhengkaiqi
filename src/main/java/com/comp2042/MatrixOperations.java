package com.comp2042;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;

public final class MatrixOperations {

    private MatrixOperations() {}

    public static boolean intersect(final int[][] matrix, final int[][] brick, int x, int y) {
        if (matrix == null || brick == null) return false;

        int rows = matrix.length;
        int cols = matrix[0].length;

        for (int i = 0; i < brick.length; i++) {
            for (int j = 0; j < brick[i].length; j++) {
                if (brick[i][j] == 0) continue;

                int targetX = x + j;
                int targetY = y + i;

                if (targetX < 0 || targetY < 0 || targetX >= cols || targetY >= rows) {
                    return true;
                }
                if (matrix[targetY][targetX] != 0) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean checkOutOfBound(int[][] matrix, int targetX, int targetY) {
        if (matrix == null || matrix.length == 0 || matrix[0].length == 0) {
            return true;
        }
        return targetX < 0 || targetY < 0 || targetX >= matrix[0].length || targetY >= matrix.length;
    }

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

    public static ClearRow checkRemoving(final int[][] matrix) {
        if (matrix == null || matrix.length == 0) {
            return new ClearRow(0, matrix, 0);
        }

        int rows = matrix.length;
        int cols = matrix[0].length;

        int[][] tmp = new int[rows][cols];
        Deque<int[]> newRows = new ArrayDeque<>();
        List<Integer> clearedRows = new ArrayList<>();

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

        for (int i = rows - 1; i >= 0; i--) {
            int[] row = newRows.pollLast();
            if (row != null) {
                tmp[i] = row;
            } else {
                tmp[i] = new int[cols];
            }
        }

        int lines = clearedRows.size();
        int scoreBonus = 50 * lines * lines;
        return new ClearRow(lines, tmp, scoreBonus);
    }

    public static List<int[][]> deepCopyList(List<int[][]> list) {
        return list.stream().map(MatrixOperations::copy).collect(Collectors.toList());
    }
}
