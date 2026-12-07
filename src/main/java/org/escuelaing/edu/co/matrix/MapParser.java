package org.escuelaing.edu.co.matrix;

import org.escuelaing.edu.co.matrix.entity.Agent;
import org.escuelaing.edu.co.matrix.entity.Neo;

/**
 * Clase para parsear un mapa ASCII a un estado inicial de juego.
 */
public class MapParser {
    private static final int EXPECTED_SIZE = 10;

    /**
     * Parsea un mapa ASCII a un estado de juego.
     *
     * @param mapString Representación ASCII del mapa
     * @return Estado inicial del juego
     * @throws IllegalArgumentException si el mapa no cumple con las restricciones
     */
    public static GameState parse(String mapString) {
        String[] lines = mapString.trim().split("\n");

        // Validar dimensiones
        validateDimensions(lines);

        GameState gameState = new GameState();
        boolean foundNeo = false;
        boolean foundPhone = false;
        int agentCount = 0;
        Position neoPosition = null;

        // Procesar cada carácter del mapa
        for (int row = 0; row < EXPECTED_SIZE; row++) {
            String line = lines[row].trim();
            for (int col = 0; col < EXPECTED_SIZE; col++) {
                char symbol = line.charAt(col);
                Position position = new Position(row, col);

                switch (symbol) {
                    case '#':
                        gameState.placeWall(position);
                        break;
                    case 'T':
                        gameState.setPhonePosition(position);
                        foundPhone = true;
                        break;
                    case 'N':
                        // Registramos la posición de Neo pero NO lo colocamos todavía
                        neoPosition = position;
                        foundNeo = true;
                        // Marcar esta posición para Neo en el tablero
                        gameState.getBoard()[row][col] = CellType.NEO;
                        break;
                    case 'A':
                        // Marcar esta posición para Agente en el tablero
                        gameState.getBoard()[row][col] = CellType.AGENT;
                        agentCount++;
                        break;
                    case '.':
                        // Celda vacía, no hacer nada
                        break;
                    default:
                        throw new IllegalArgumentException("Símbolo no válido en el mapa: " + symbol);
                }
            }
        }

        // Validar requisitos
        if (!foundNeo) {
            throw new IllegalArgumentException("El mapa debe contener exactamente un Neo (N)");
        }

        if (!foundPhone) {
            throw new IllegalArgumentException("El mapa debe contener exactamente un teléfono (T)");
        }

        if (agentCount < 1) {
            throw new IllegalArgumentException("El mapa debe contener al menos un Agente (A)");
        }

        return gameState;
    }

    /**
     * Valida que el mapa tenga las dimensiones esperadas.
     *
     * @param lines Líneas del mapa
     * @throws IllegalArgumentException si las dimensiones no son válidas
     */
    private static void validateDimensions(String[] lines) {
        if (lines.length != EXPECTED_SIZE) {
            throw new IllegalArgumentException(
                    String.format("El mapa debe tener exactamente %d filas, pero tiene %d",
                            EXPECTED_SIZE, lines.length));
        }

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.length() != EXPECTED_SIZE) {
                throw new IllegalArgumentException(
                        String.format("La fila %d debe tener exactamente %d columnas, pero tiene %d",
                                i, EXPECTED_SIZE, line.length()));
            }
        }
    }
}