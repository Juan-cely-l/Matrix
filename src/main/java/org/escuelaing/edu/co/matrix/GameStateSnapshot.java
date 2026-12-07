package org.escuelaing.edu.co.matrix;

import org.escuelaing.edu.co.matrix.entity.Entity;
import java.util.Map;
import java.util.HashMap;

/**
 * Instantánea del estado del juego en un momento dado.
 * Es inmutable y se usa para que las entidades tomen decisiones.
 */
public class GameStateSnapshot {
    private final CellType[][] board;
    private final Map<Integer, Entity> entities;
    private final Position phonePosition;
    private final int boardSize;
    private Position neoPosition;  // Añadir posición de Neo

    /**
     * Constructor.
     *
     * @param board Copia del tablero
     * @param entities Mapa de entidades por ID
     * @param phonePosition Posición del teléfono
     */
    public GameStateSnapshot(CellType[][] board, Map<Integer, Entity> entities, Position phonePosition) {
        this.board = board;
        this.entities = entities;
        this.phonePosition = phonePosition;
        this.boardSize = board.length;

        // Buscar la posición de Neo
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                if (board[row][col] == CellType.NEO) {
                    neoPosition = new Position(row, col);
                    break;
                }
            }
            if (neoPosition != null) {
                break;
            }
        }
    }

    /**
     * Obtiene el tipo de celda en una posición.
     *
     * @param position Posición a consultar
     * @return Tipo de celda
     */
    public CellType getCellAt(Position position) {
        return board[position.row()][position.col()];
    }

    /**
     * Obtiene la posición del teléfono.
     *
     * @return Posición del teléfono
     */
    public Position getPhonePosition() {
        return phonePosition;
    }

    /**
     * Obtiene la posición de Neo.
     *
     * @return Posición de Neo
     */
    public Position getNeoPosition() {
        return neoPosition;
    }

    /**
     * Obtiene el tamaño del tablero.
     *
     * @return Tamaño del tablero
     */
    public int getBoardSize() {
        return boardSize;
    }

    /**
     * Obtiene una entidad por su ID.
     *
     * @param id ID de la entidad
     * @return La entidad, o null si no existe
     */
    public Entity getEntityById(int id) {
        return entities.get(id);
    }

    /**
     * Obtiene todas las entidades.
     *
     * @return Mapa de entidades por ID
     */
    public Map<Integer, Entity> getEntities() {
        return entities;
    }
}