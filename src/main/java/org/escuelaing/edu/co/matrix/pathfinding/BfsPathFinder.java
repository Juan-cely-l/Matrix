package org.escuelaing.edu.co.matrix.pathfinding;

import org.escuelaing.edu.co.matrix.CellType;
import org.escuelaing.edu.co.matrix.GameStateSnapshot;
import org.escuelaing.edu.co.matrix.Position;

import java.util.*;

/**
 * Implementación de búsqueda en anchura (BFS) para encontrar caminos en el tablero.
 * BFS garantiza encontrar el camino más corto en un grafo no ponderado.
 */
public class BfsPathFinder implements PathFinder {

    private static final int[][] DIRECTIONS = {
            {-1, 0},  // Arriba
            {1, 0},   // Abajo
            {0, -1},  // Izquierda
            {0, 1}    // Derecha
    };

    /**
     * Encuentra el siguiente paso en el camino más corto hacia el destino usando BFS.
     *
     * @param snapshot Estado actual del juego
     * @param from Posición inicial
     * @param to Posición destino
     * @return El siguiente paso en el camino, o null si no hay camino posible
     */
    @Override
    public Position findNextStep(GameStateSnapshot snapshot, Position from, Position to) {
        // Si ya estamos en el destino, devolver la posición actual
        if (from.equals(to)) {
            return from;
        }

        int size = snapshot.getBoardSize();
        boolean[][] visited = new boolean[size][size];
        Map<Position, Position> parent = new HashMap<>();
        Queue<Position> queue = new LinkedList<>();

        // Iniciar BFS desde la posición actual
        queue.add(from);
        visited[from.row()][from.col()] = true;

        while (!queue.isEmpty()) {
            Position current = queue.poll();

            // Si llegamos al destino, reconstruir el camino
            if (current.equals(to)) {
                return reconstructPath(parent, from, to);
            }

            // Explorar en las cuatro direcciones
            for (int[] dir : DIRECTIONS) {
                int newRow = current.row() + dir[0];
                int newCol = current.col() + dir[1];
                Position next = new Position(newRow, newCol);

                // Verificar que la posición sea válida y no visitada
                if (isValidPosition(snapshot, next, visited)) {
                    queue.add(next);
                    visited[newRow][newCol] = true;
                    parent.put(next, current);
                }
            }
        }

        // Si no se encuentra un camino, devolver null
        return null;
    }

    @Override
    public boolean existsPath(GameStateSnapshot snapshot, Position start, Position goal) {
        return false;
    }

    /**
     * Verifica si una posición es válida para moverse.
     *
     * @param snapshot Estado actual del juego
     * @param pos Posición a verificar
     * @param visited Matriz de celdas visitadas
     * @return true si es una posición válida, false en caso contrario
     */
    private boolean isValidPosition(GameStateSnapshot snapshot, Position pos, boolean[][] visited) {
        int row = pos.row();
        int col = pos.col();
        int size = snapshot.getBoardSize();

        // Verificar límites del tablero
        if (row < 0 || row >= size || col < 0 || col >= size) {
            return false;
        }

        // Verificar si ya se visitó
        if (visited[row][col]) {
            return false;
        }

        // Verificar si hay un muro
        CellType cellType = snapshot.getCellAt(pos);
        return cellType != CellType.WALL;
    }

    /**
     * Reconstruye el camino desde el origen hasta el destino.
     *
     * @param parent Mapa de posiciones padre
     * @param from Posición inicial
     * @param to Posición destino
     * @return El siguiente paso en el camino
     */
    private Position reconstructPath(Map<Position, Position> parent, Position from, Position to) {
        Position current = to;
        Position next = null;

        // Reconstruir el camino desde el destino hacia el origen
        while (parent.containsKey(current)) {
            next = current;
            current = parent.get(current);

            // Si el siguiente paso es desde la posición actual, devolver ese paso
            if (current.equals(from)) {
                return next;
            }
        }

        return null;
    }
}