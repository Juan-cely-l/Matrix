package org.escuelaing.edu.co.matrix;

/**
 * Enumeración que representa los posibles tipos de celdas en el tablero.
 */
public enum CellType {
    EMPTY('.'),
    WALL('#'),
    PHONE('T'),
    NEO('N'),
    AGENT('A');

    private final char symbol;

    CellType(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }

    /**
     * Convierte un carácter en un tipo de celda correspondiente.
     *
     * @param c Carácter a convertir
     * @return Tipo de celda correspondiente
     * @throws IllegalArgumentException si el carácter no corresponde a ningún tipo de celda
     */
    public static CellType fromChar(char c) {
        for (CellType type : values()) {
            if (type.symbol == c) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid cell type character: " + c);
    }

    /**
     * Verifica si este tipo de celda es una entidad móvil (Neo o Agente).
     *
     * @return true si es Neo o Agente, false en caso contrario
     */
    public boolean isEntity() {
        return this == NEO || this == AGENT;
    }

    /**
     * Verifica si una entidad puede moverse a este tipo de celda.
     *
     * @return true si la celda es accesible, false si no
     */
    public boolean isAccessible() {
        return this != WALL;
    }
}