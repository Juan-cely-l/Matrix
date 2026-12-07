package org.escuelaing.edu.co.matrix.entity;

import org.escuelaing.edu.co.matrix.CellType;
import org.escuelaing.edu.co.matrix.GameStateSnapshot;
import org.escuelaing.edu.co.matrix.Position;
import org.escuelaing.edu.co.matrix.intent.Intent;
import org.escuelaing.edu.co.matrix.intent.IntentBus;
import org.escuelaing.edu.co.matrix.pathfinding.PathFinder;

import java.util.concurrent.Phaser;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Clase base para todas las entidades del juego.
 * Implementa Runnable para permitir que las entidades se ejecuten en hilos separados.
 */
public abstract class Entity implements Runnable {
    protected final int id;
    protected final PathFinder pathFinder;
    protected final IntentBus intentBus;
    protected final Phaser phaser;
    protected Position position;
    protected GameStateSnapshot snapshot;
    protected final AtomicBoolean running = new AtomicBoolean(true);

    /**
     * Constructor para una entidad.
     *
     * @param id ID único de la entidad
     * @param pathFinder Buscador de caminos para la entidad
     * @param intentBus Bus para publicar intenciones
     * @param phaser Barrera para sincronización
     */
    protected Entity(int id, PathFinder pathFinder, IntentBus intentBus, Phaser phaser) {
        this.id = id;
        this.pathFinder = pathFinder;
        this.intentBus = intentBus;
        this.phaser = phaser;
    }

    /**
     * Obtiene el ID de la entidad.
     *
     * @return ID de la entidad
     */
    public int getId() {
        return id;
    }

    /**
     * Obtiene el tipo de entidad.
     *
     * @return Tipo de celda correspondiente a esta entidad
     */
    public abstract CellType getType();

    /**
     * Obtiene el nombre descriptivo de la entidad.
     *
     * @return Nombre de la entidad
     */
    public abstract String getName();

    /**
     * Obtiene la posición actual de la entidad.
     *
     * @return Posición actual
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Establece la posición de la entidad.
     *
     * @param position Nueva posición
     */
    public void setPosition(Position position) {
        this.position = position;
    }

    /**
     * Actualiza la instantánea del estado del juego para esta entidad.
     *
     * @param snapshot Nueva instantánea
     */
    public void updateSnapshot(GameStateSnapshot snapshot) {
        this.snapshot = snapshot;
    }

    /**
     * Detiene la ejecución de la entidad.
     */
    public void stop() {
        running.set(false);
        // Interrumpir el hilo para asegurar que se despierte si está esperando
        Thread.currentThread().interrupt();
    }

    /**
     * Método principal que se ejecuta en un hilo separado.
     * Implementa el ciclo de vida de la entidad.
     */
    @Override
    public void run() {
        try {
            // Bucle principal de la entidad
            while (running.get() && !Thread.currentThread().isInterrupted()) {
                // Fase de decisión: calcular el siguiente movimiento
                Position nextPosition = calculateNextPosition();

                // Si tenemos una posición válida, publicar la intención de movimiento
                if (nextPosition != null && !nextPosition.equals(position)) {
                    Intent intent = new Intent(id, position, nextPosition, getType());
                    intentBus.publish(intent);
                }

                // Esperar a la fase de aplicación
                phaser.arriveAndAwaitAdvance();

                // Esperar a que todos terminen la fase de aplicación antes del próximo tick
                phaser.arriveAndAwaitAdvance();
            }
        } catch (Exception e) {
            System.err.println("Error en la entidad " + getName() + ": " + e.getMessage());
        } finally {
            // Asegurar que la entidad se desregistra de la barrera
            if (!phaser.isTerminated()) {
                phaser.arrive();
            }
        }
    }

    /**
     * Calcula la siguiente posición a la que la entidad quiere moverse.
     * Debe ser implementado por las subclases.
     *
     * @return La siguiente posición, o null si la entidad no quiere moverse
     */
    protected abstract Position calculateNextPosition();
}