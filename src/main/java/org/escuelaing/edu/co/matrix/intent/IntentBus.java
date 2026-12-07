package org.escuelaing.edu.co.matrix.intent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Bus de intenciones para la comunicación entre entidades y el juego.
 * Recolecta las intenciones de movimiento de todas las entidades.
 */
public class IntentBus {
    private final List<Intent> intents = new CopyOnWriteArrayList<>();

    /**
     * Publica una intención en el bus.
     *
     * @param intent Intención a publicar
     */
    public void publish(Intent intent) {
        intents.add(intent);
    }

    /**
     * Recolecta todas las intenciones de este tick y limpia el bus.
     *
     * @return Lista de intenciones recolectadas
     */
    public List<Intent> collectIntents() {
        List<Intent> collected = new ArrayList<>(intents);

        // Ordenar por ID de entidad (Neo primero para resolver conflictos)
        Collections.sort(collected, (a, b) -> Integer.compare(a.getEntityId(), b.getEntityId()));

        return collected;
    }

    /**
     * Limpia el bus de intenciones.
     */
    public void clear() {
        intents.clear();
    }
}