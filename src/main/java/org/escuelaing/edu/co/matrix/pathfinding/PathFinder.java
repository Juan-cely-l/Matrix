package org.escuelaing.edu.co.matrix.pathfinding;

import org.escuelaing.edu.co.matrix.GameStateSnapshot;
import org.escuelaing.edu.co.matrix.Position;

/**
 * Interfaz para algoritmos de búsqueda de caminos.
 * Define métodos que deben implementar los algoritmos como BFS o A*.
 */
public interface PathFinder {

    /**
     * Encuentra el siguiente paso en el camino desde una posición a un objetivo.
     *
     * @param snapshot Estado actual del juego
     * @param start Posición de inicio
     * @param goal Posición objetivo
     * @return Siguiente posición a la que moverse, o null si no hay camino
     */
    Position findNextStep(GameStateSnapshot snapshot, Position start, Position goal);

    /**
     * Verifica si existe un camino desde una posición a un objetivo.
     *
     * @param snapshot Estado actual del juego
     * @param start Posición de inicio
     * @param goal Posición objetivo
     * @return true si existe un camino, false en caso contrario
     */
    boolean existsPath(GameStateSnapshot snapshot, Position start, Position goal);
}