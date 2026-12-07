package org.escuelaing.edu.co.matrix.entity;

import org.escuelaing.edu.co.matrix.CellType;
import org.escuelaing.edu.co.matrix.Position;
import org.escuelaing.edu.co.matrix.intent.IntentBus;
import org.escuelaing.edu.co.matrix.pathfinding.PathFinder;

import java.util.Random;
import java.util.concurrent.Phaser;

/**
 * Representa un Agente que persigue a Neo.
 */
public class Agent extends Entity {
    private final Random random;
    private final int id;

    /**
     * Constructor para un Agente.
     *
     * @param id ID único para el Agente
     * @param seed Semilla para aleatorios
     * @param pathFinder Buscador de caminos
     * @param intentBus Bus de intenciones
     * @param phaser Barrera para sincronización
     */
    public Agent(int id, long seed, PathFinder pathFinder, IntentBus intentBus, Phaser phaser) {
        super(id, pathFinder, intentBus, phaser);
        this.random = new Random(seed + id); // Semilla única para cada agente
        this.id = id;
    }

    @Override
    public CellType getType() {
        return CellType.AGENT;
    }

    @Override
    public String getName() {
        return "Agent-" + id;
    }

    @Override
    protected Position calculateNextPosition() {
        // Si no hay estado del juego, no hacer nada
        if (snapshot == null || position == null) {
            return null;
        }

        // Buscar la posición de Neo
        Position neoPosition = snapshot.getNeoPosition();
        if (neoPosition != null) {
            // Calcular el siguiente paso hacia Neo
            return pathFinder.findNextStep(snapshot, position, neoPosition);
        }

        return null;
    }
}