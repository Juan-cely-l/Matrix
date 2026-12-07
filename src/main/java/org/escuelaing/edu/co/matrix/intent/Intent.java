package org.escuelaing.edu.co.matrix.intent;

import org.escuelaing.edu.co.matrix.CellType;
import org.escuelaing.edu.co.matrix.Position;

/**
 * Representa la intención de movimiento de una entidad.
 */
public class Intent {
    private final int entityId;
    private final Position from;
    private final Position to;
    private final CellType entityType;

    /**
     * Constructor.
     *
     * @param entityId ID de la entidad
     * @param from Posición origen
     * @param to Posición destino
     * @param entityType Tipo de entidad
     */
    public Intent(int entityId, Position from, Position to, CellType entityType) {
        this.entityId = entityId;
        this.from = from;
        this.to = to;
        this.entityType = entityType;
    }

    /**
     * Obtiene el ID de la entidad.
     *
     * @return ID de la entidad
     */
    public int getEntityId() {
        return entityId;
    }

    /**
     * Obtiene la posición origen.
     *
     * @return Posición origen
     */
    public Position getFrom() {
        return from;
    }

    /**
     * Obtiene la posición destino.
     *
     * @return Posición destino
     */
    public Position getTo() {
        return to;
    }

    /**
     * Obtiene el tipo de entidad.
     *
     * @return Tipo de entidad
     */
    public CellType getEntityType() {
        return entityType;
    }
}