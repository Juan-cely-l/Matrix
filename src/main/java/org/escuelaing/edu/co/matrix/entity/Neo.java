package org.escuelaing.edu.co.matrix.entity;

import org.escuelaing.edu.co.matrix.CellType;
import org.escuelaing.edu.co.matrix.Position;
import org.escuelaing.edu.co.matrix.intent.IntentBus;
import org.escuelaing.edu.co.matrix.pathfinding.PathFinder;

import java.util.Random;
import java.util.concurrent.Phaser;

/**
 * Representa a Neo, el protagonista que debe llegar al teléfono.
 */
public class Neo extends Entity {
    private final Random random;

    /**
     * Constructor para Neo.
     *
     * @param id ID único para Neo
     * @param seed Semilla para aleatorios
     * @param pathFinder Buscador de caminos
     * @param intentBus Bus de intenciones
     * @param phaser Barrera para sincronización
     */
    public Neo(int id, long seed, PathFinder pathFinder, IntentBus intentBus, Phaser phaser) {
        super(id, pathFinder, intentBus, phaser);
        this.random = new Random(seed + id); // Semilla única para Neo
    }

    @Override
    public CellType getType() {
        return CellType.NEO;
    }

    @Override
    public String getName() {
        return "Neo";
    }

    @Override
    protected Position calculateNextPosition() {
        // Si no hay estado del juego, no hacer nada
        if (snapshot == null || position == null) {
            return null;
        }

        // Buscar el camino hacia el teléfono
        Position phonePosition = snapshot.getPhonePosition();
        if (phonePosition != null) {
            return pathFinder.findNextStep(snapshot, position, phonePosition);
        }

        return null;
    }
}