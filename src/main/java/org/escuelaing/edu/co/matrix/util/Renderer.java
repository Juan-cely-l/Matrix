package org.escuelaing.edu.co.matrix.util;

import org.escuelaing.edu.co.matrix.CellType;
import org.escuelaing.edu.co.matrix.GameState;

/**
 * Utilidad para renderizar el estado del juego en ASCII.
 */
public class Renderer {

    /**
     * Renderiza el tablero en ASCII.
     *
     * @param gameState Estado del juego
     * @return Representación ASCII del tablero
     */
    public static String render(GameState gameState) {
        CellType[][] board = gameState.getBoard();
        int boardSize = gameState.getBoardSize();
        StringBuilder builder = new StringBuilder();

        // Borde superior
        appendHorizontalBorder(builder, boardSize);
        builder.append('\n');

        // Filas del tablero
        for (int row = 0; row < boardSize; row++) {
            builder.append('|');
            for (int col = 0; col < boardSize; col++) {
                builder.append(' ').append(board[row][col].getSymbol()).append(' ');
            }
            builder.append('|').append('\n');
        }

        // Borde inferior
        appendHorizontalBorder(builder, boardSize);

        return builder.toString();
    }

    /**
     * Añade un borde horizontal al tablero.
     *
     * @param builder StringBuilder al que añadir el borde
     * @param boardSize Tamaño del tablero
     */
    private static void appendHorizontalBorder(StringBuilder builder, int boardSize) {
        builder.append('+');
        for (int i = 0; i < boardSize; i++) {
            builder.append("---");
        }
        builder.append('+');
    }
}