package org.escuelaing.edu.co.matrix;

import org.escuelaing.edu.co.matrix.entity.Entity;

import java.util.HashMap;
import java.util.Map;

/**
 * Representa el estado actual del juego.
 */
public class GameState {
    private static final int BOARD_SIZE = 10;
    private final CellType[][] board;
    private Position phonePosition;
    private Entity[][] entityBoard;

    /**
     * Constructor que inicializa un tablero vacío.
     */
    public GameState() {
        board = new CellType[BOARD_SIZE][BOARD_SIZE];
        entityBoard = new Entity[BOARD_SIZE][BOARD_SIZE];

        // Inicializar todas las celdas como EMPTY
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                board[i][j] = CellType.EMPTY;
            }
        }
    }

    /**
     * Obtiene el tamaño del tablero.
     *
     * @return Tamaño del tablero
     */
    public int getBoardSize() {
        return BOARD_SIZE;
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
     * Coloca un muro en una posición.
     *
     * @param position Posición donde colocar el muro
     */
    public void placeWall(Position position) {
        board[position.row()][position.col()] = CellType.WALL;
    }

    /**
     * Establece la posición del teléfono.
     *
     * @param position Posición del teléfono
     */
    public void setPhonePosition(Position position) {
        phonePosition = position;
        board[position.row()][position.col()] = CellType.PHONE;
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
     * Coloca una entidad en una posición.
     *
     * @param entity Entidad a colocar
     * @param position Posición donde colocar la entidad
     */
    public void placeEntity(Entity entity, Position position) {
        entityBoard[position.row()][position.col()] = entity;
        board[position.row()][position.col()] = entity.getType();
    }

    /**
     * Mueve una entidad de una posición a otra.
     *
     * @param entity Entidad a mover
     * @param from Posición origen
     * @param to Posición destino
     */
    public void moveEntity(Entity entity, Position from, Position to) {
        // Liberar posición actual
        if (entityBoard[from.row()][from.col()] == entity) {
            entityBoard[from.row()][from.col()] = null;
            board[from.row()][from.col()] = CellType.EMPTY;
        }

        // Establecer nueva posición
        entityBoard[to.row()][to.col()] = entity;
        board[to.row()][to.col()] = entity.getType();

        // Actualizar posición en la entidad
        entity.setPosition(to);
    }

    /**
     * Crea una instantánea del estado actual del juego.
     *
     * @return Instantánea del estado del juego
     */
    public GameStateSnapshot createSnapshot() {
        CellType[][] boardCopy = new CellType[BOARD_SIZE][BOARD_SIZE];
        Map<Integer, Entity> entitiesMap = new HashMap<>();

        // Copiar el tablero
        for (int i = 0; i < BOARD_SIZE; i++) {
            System.arraycopy(board[i], 0, boardCopy[i], 0, BOARD_SIZE);
        }

        // Recopilar todas las entidades
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                Entity entity = entityBoard[i][j];
                if (entity != null) {
                    entitiesMap.put(entity.getId(), entity);
                }
            }
        }

        return new GameStateSnapshot(boardCopy, entitiesMap, phonePosition);
    }
    /**
     * Obtiene la matriz del tablero.
     *
     * @return Matriz del tablero
     */
    public CellType[][] getBoard() {
        return board;
    }

    /**
     * Convierte el estado del juego a una representación ASCII art.
     *
     * @return Representación en ASCII art del estado del juego
     */
    public String toAsciiArt() {
        StringBuilder sb = new StringBuilder();

        // Borde superior
        sb.append("+");
        for (int j = 0; j < BOARD_SIZE; j++) {
            sb.append("-----");
        }
        sb.append("+\n");

        // Filas del tablero
        for (int i = 0; i < BOARD_SIZE; i++) {
            sb.append("| ");
            for (int j = 0; j < BOARD_SIZE; j++) {
                char symbol;
                switch (board[i][j]) {
                    case WALL:
                        symbol = '#';
                        break;
                    case EMPTY:
                        symbol = '.';
                        break;
                    case NEO:
                        symbol = 'N';
                        break;
                    case AGENT:
                        symbol = 'A';
                        break;
                    case PHONE:
                        symbol = 'T';
                        break;
                    default:
                        symbol = '?';
                }
                sb.append(symbol).append("  ");
            }
            sb.append("|\n");
        }

        // Borde inferior
        sb.append("+");
        for (int j = 0; j < BOARD_SIZE; j++) {
            sb.append("-----");
        }
        sb.append("+");

        return sb.toString();
    }
}