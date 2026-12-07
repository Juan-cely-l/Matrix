package org.escuelaing.edu.co.matrix.util;

import org.escuelaing.edu.co.matrix.CellType;
import org.escuelaing.edu.co.matrix.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Generador de mapas aleatorios para el juego Matrix.
 */
public class RandomMapGenerator {
    private static final int SIZE = 10;
    private static final int MIN_AGENTS = 1;
    private static final int MAX_AGENTS = 3;
    private static final int WALL_PERCENTAGE = 20;  // Porcentaje de muros en el mapa

    /**
     * Genera un mapa aleatorio para el juego.
     *
     * @param random Generador de números aleatorios
     * @return Representación en String del mapa generado
     */
    public static String generate(Random random) {
        // Inicializar el mapa con celdas vacías
        char[][] map = new char[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                map[i][j] = '.';
            }
        }

        // Crear bordes del mapa con muros
        for (int i = 0; i < SIZE; i++) {
            map[0][i] = '#';
            map[SIZE-1][i] = '#';
            map[i][0] = '#';
            map[i][SIZE-1] = '#';
        }

        // Generar muros internos
        generateWalls(map, random);

        // Lista de posiciones disponibles (sin muros)
        List<Position> availablePositions = getAvailablePositions(map);

        // Colocar a Neo
        Position neoPosition = selectRandomPosition(availablePositions, random);
        map[neoPosition.row()][neoPosition.col()] = 'N';

        // Colocar el teléfono (asegurando que haya un camino)
        Position phonePosition = placePhone(map, neoPosition, availablePositions, random);
        map[phonePosition.row()][phonePosition.col()] = 'T';

        // Colocar agentes
        int numAgents = random.nextInt(MAX_AGENTS - MIN_AGENTS + 1) + MIN_AGENTS;
        for (int i = 0; i < numAgents && !availablePositions.isEmpty(); i++) {
            Position agentPosition = selectRandomPosition(availablePositions, random);
            map[agentPosition.row()][agentPosition.col()] = 'A';
        }

        // Convertir el mapa a String
        StringBuilder mapString = new StringBuilder();
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                mapString.append(map[i][j]);
            }
            if (i < SIZE - 1) {
                mapString.append('\n');
            }
        }

        return mapString.toString();
    }

    /**
     * Genera muros internos aleatorios.
     *
     * @param map Mapa
     * @param random Generador de números aleatorios
     */
    private static void generateWalls(char[][] map, Random random) {
        int totalCells = SIZE * SIZE;
        int numWalls = totalCells * WALL_PERCENTAGE / 100;
        int wallsPlaced = 0;

        // Ya tenemos muros en los bordes, ajustar el contador
        wallsPlaced = 4 * SIZE - 4; // Perímetro

        // Colocar muros internos aleatorios
        while (wallsPlaced < numWalls) {
            int row = random.nextInt(SIZE - 2) + 1;  // Evitar bordes
            int col = random.nextInt(SIZE - 2) + 1;  // Evitar bordes

            if (map[row][col] != '#') {
                map[row][col] = '#';
                wallsPlaced++;
            }
        }
    }

    /**
     * Obtiene una lista de posiciones disponibles (sin muros).
     *
     * @param map Mapa
     * @return Lista de posiciones disponibles
     */
    private static List<Position> getAvailablePositions(char[][] map) {
        List<Position> availablePositions = new ArrayList<>();
        for (int i = 1; i < SIZE - 1; i++) {  // Evitar bordes
            for (int j = 1; j < SIZE - 1; j++) {  // Evitar bordes
                if (map[i][j] == '.') {
                    availablePositions.add(new Position(i, j));
                }
            }
        }
        return availablePositions;
    }

    /**
     * Selecciona y elimina una posición aleatoria de la lista.
     *
     * @param positions Lista de posiciones
     * @param random Generador de números aleatorios
     * @return Posición seleccionada
     */
    private static Position selectRandomPosition(List<Position> positions, Random random) {
        int index = random.nextInt(positions.size());
        Position selected = positions.get(index);
        positions.remove(index);
        return selected;
    }

    /**
     * Coloca el teléfono en una posición que asegure que hay un camino desde Neo.
     * Usa un algoritmo simplificado para garantizar la conectividad.
     *
     * @param map Mapa
     * @param neoPosition Posición de Neo
     * @param availablePositions Posiciones disponibles
     * @param random Generador de números aleatorios
     * @return Posición del teléfono
     */
    private static Position placePhone(char[][] map, Position neoPosition,
                                       List<Position> availablePositions, Random random) {
        // Crear copia de trabajo del mapa para simular caminos
        char[][] workMap = new char[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            System.arraycopy(map[i], 0, workMap[i], 0, SIZE);
        }

        // Colocar potenciales teléfonos y verificar camino
        for (int attempts = 0; attempts < 20; attempts++) { // Limitar intentos
            if (availablePositions.isEmpty()) break;

            // Seleccionar posición candidata
            Position candidate = selectRandomPosition(availablePositions, random);

            // Verificar si hay camino (simple flood fill desde Neo)
            if (hasPath(workMap, neoPosition, candidate)) {
                return candidate;
            }

            // Si no hay camino, intentar con otra posición
        }

        // Fallback: si no se encuentra una posición adecuada, crear un camino directo
        Position phonePosition = createPathAndPlacePhone(map, neoPosition, random);

        // Eliminar esta posición de las disponibles
        availablePositions.removeIf(p -> p.row() == phonePosition.row() && p.col() == phonePosition.col());

        return phonePosition;
    }

    /**
     * Verifica si existe un camino entre dos posiciones usando flood fill.
     *
     * @param map Mapa
     * @param start Posición inicial
     * @param end Posición final
     * @return true si existe un camino, false en caso contrario
     */
    private static boolean hasPath(char[][] map, Position start, Position end) {
        boolean[][] visited = new boolean[SIZE][SIZE];
        return floodFill(map, visited, start.row(), start.col(), end);
    }

    /**
     * Algoritmo de flood fill recursivo para verificar conectividad.
     *
     * @param map Mapa
     * @param visited Matriz de celdas visitadas
     * @param row Fila actual
     * @param col Columna actual
     * @param target Posición objetivo
     * @return true si se llega al objetivo, false en caso contrario
     */
    private static boolean floodFill(char[][] map, boolean[][] visited, int row, int col, Position target) {
        // Fuera de límites o es un muro o ya visitada
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE ||
                map[row][col] == '#' || visited[row][col]) {
            return false;
        }

        // Llegamos al objetivo
        if (row == target.row() && col == target.col()) {
            return true;
        }

        visited[row][col] = true;

        // Explorar en las cuatro direcciones
        return floodFill(map, visited, row - 1, col, target) ||  // Arriba
                floodFill(map, visited, row + 1, col, target) ||  // Abajo
                floodFill(map, visited, row, col - 1, target) ||  // Izquierda
                floodFill(map, visited, row, col + 1, target);    // Derecha
    }

    /**
     * Crea un camino entre Neo y una posición para el teléfono.
     *
     * @param map Mapa
     * @param neoPosition Posición de Neo
     * @param random Generador de números aleatorios
     * @return Posición del teléfono
     */
    private static Position createPathAndPlacePhone(char[][] map, Position neoPosition, Random random) {
        // Elegir una posición alejada para el teléfono
        int targetRow = SIZE - 2;
        int targetCol = SIZE - 2;

        if (neoPosition.row() > SIZE / 2) {
            targetRow = 1;
        }
        if (neoPosition.col() > SIZE / 2) {
            targetCol = 1;
        }

        // Crear camino (simplificado)
        int row = neoPosition.row();
        int col = neoPosition.col();

        // Primero moverse en horizontal
        while (col != targetCol) {
            col += (col < targetCol) ? 1 : -1;
            map[row][col] = '.';  // Asegurar que es un espacio libre
        }

        // Luego moverse en vertical
        while (row != targetRow) {
            row += (row < targetRow) ? 1 : -1;
            map[row][col] = '.';  // Asegurar que es un espacio libre
        }

        return new Position(targetRow, targetCol);
    }
}