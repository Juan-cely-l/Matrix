package org.escuelaing.edu.co.matrix;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase inmutable que representa una posición en el tablero.
 */
public record Position(int row, int col) {

    // Direcciones: arriba, abajo, izquierda, derecha (orden determinista)
    private static final int[][] DIRECTIONS = {
            {-1, 0},  // ARRIBA
            {1, 0},   // ABAJO
            {0, -1},  // IZQUIERDA
            {0, 1}    // DERECHA
    };

    /**
     * Retorna una lista de posiciones vecinas en orden determinista: arriba, abajo, izquierda, derecha.
     *
     * @param maxRows Número máximo de filas en el tablero
     * @param maxCols Número máximo de columnas en el tablero
     * @return Lista de posiciones vecinas válidas
     */
    public List<Position> getNeighbors(int maxRows, int maxCols) {
        List<Position> neighbors = new ArrayList<>(4);

        for (int[] dir : DIRECTIONS) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];

            if (isValid(newRow, newCol, maxRows, maxCols)) {
                neighbors.add(new Position(newRow, newCol));
            }
        }

        return neighbors;
    }

    /**
     * Verifica si una posición es válida dentro de los límites del tablero.
     *
     * @param row Fila a verificar
     * @param col Columna a verificar
     * @param maxRows Número máximo de filas
     * @param maxCols Número máximo de columnas
     * @return true si la posición es válida, false en caso contrario
     */
    private boolean isValid(int row, int col, int maxRows, int maxCols) {
        return row >= 0 && row < maxRows && col >= 0 && col < maxCols;
    }

    /**
     * Calcula la distancia Manhattan a otra posición.
     *
     * @param other Otra posición
     * @return La distancia Manhattan entre las posiciones
     */
    public int manhattanDistance(Position other) {
        return Math.abs(row - other.row) + Math.abs(col - other.col);
    }
}