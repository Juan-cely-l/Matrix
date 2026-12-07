package org.escuelaing.edu.co.matrix;

import org.escuelaing.edu.co.matrix.entity.Agent;
import org.escuelaing.edu.co.matrix.entity.Entity;
import org.escuelaing.edu.co.matrix.entity.Neo;
import org.escuelaing.edu.co.matrix.intent.Intent;
import org.escuelaing.edu.co.matrix.intent.IntentBus;
import org.escuelaing.edu.co.matrix.pathfinding.BfsPathFinder;
import org.escuelaing.edu.co.matrix.pathfinding.PathFinder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Phaser;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Clase principal del juego Matrix.
 * Coordina el ciclo de juego, la sincronización entre entidades y el manejo del estado.
 */
public class Game {
    private final String mapString;
    private final GameState gameState;
    private final long seed;
    private final int tickDelayMs;
    private final int maxTicks;
    private final List<Entity> entities = new ArrayList<>();
    private final List<Thread> entityThreads = new ArrayList<>();
    private final IntentBus intentBus = new IntentBus();
    private final Phaser phaser = new Phaser(1); // El juego es el coordinador
    private volatile boolean gameOver = false;
    private volatile String gameResult = null;

    /**
     * Constructor para el juego.
     *
     * @param mapString Representación del mapa como String
     * @param seed Semilla para aleatorios
     * @param tickDelayMs Retraso entre ticks en milisegundos
     * @param maxTicks Número máximo de ticks
     */
    public Game(String mapString, long seed, int tickDelayMs, int maxTicks) {
        this.mapString = mapString;
        this.gameState = MapParser.parse(mapString);
        this.seed = seed;
        this.tickDelayMs = tickDelayMs;
        this.maxTicks = maxTicks;
    }

    /**
     * Inicializa las entidades y comienza el juego.
     */
    public void initialize() {
        PathFinder pathFinder = new BfsPathFinder();

        // Inicializar Neo
        int neoId = 1;  // ID más bajo para Neo (para desempates)
        Neo neo = new Neo(neoId, seed, pathFinder, intentBus, phaser);
        entities.add(neo);

        // Buscar explícitamente la posición de Neo y el teléfono
        Position neoPosition = null;
        Position phonePosition = null;

        // Escanear el tablero completo
        for (int row = 0; row < gameState.getBoardSize(); row++) {
            for (int col = 0; col < gameState.getBoardSize(); col++) {
                Position pos = new Position(row, col);
                CellType cell = gameState.getBoard()[row][col]; // Acceso directo a la matriz

                if (cell == CellType.NEO) {
                    neoPosition = pos;
                    // Importante: Establecer manualmente la posición de Neo
                    neo.setPosition(pos);
                    System.out.println("Neo encontrado en: " + pos);
                } else if (cell == CellType.PHONE) {
                    phonePosition = pos;
                }
            }
        }

        // Verificar que se encontraron Neo y el teléfono
        if (neoPosition == null) {
            throw new IllegalStateException("¡No se encontró a Neo en el mapa inicial!");
        }

        if (phonePosition == null) {
            throw new IllegalStateException("¡No se encontró el teléfono en el mapa inicial!");
        }

        // Colocar a Neo explícitamente
        gameState.placeEntity(neo, neoPosition);

        // Inicializar Agentes
        int nextId = 2;  // IDs incrementales para agentes
        for (int row = 0; row < gameState.getBoardSize(); row++) {
            for (int col = 0; col < gameState.getBoardSize(); col++) {
                Position pos = new Position(row, col);
                if (gameState.getBoard()[row][col] == CellType.AGENT) {
                    Agent agent = new Agent(nextId++, seed, pathFinder, intentBus, phaser);
                    agent.setPosition(pos);
                    entities.add(agent);
                    gameState.placeEntity(agent, pos);
                }
            }
        }

        // Registrar cada entidad en la barrera
        phaser.bulkRegister(entities.size());
    }

    /**
     * Ejecuta el juego hasta que termine o se alcance el límite de ticks.
     */
    public void run() {
        System.out.println("Iniciando simulación Matrix con semilla: " + seed);
        System.out.println("Estado inicial:");
        System.out.println(gameState.toAsciiArt());

        // Crear y arrancar hilos para cada entidad
        for (Entity entity : entities) {
            Thread thread = new Thread(entity);
            entityThreads.add(thread);
            thread.start();
        }

        for (int tick = 1; tick <= maxTicks && !gameOver; tick++) {
            try {
                runTick(tick);

                // Pequeño retraso entre ticks para visualización
                if (tickDelayMs > 0) {
                    Thread.sleep(tickDelayMs);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("La simulación fue interrumpida.");
                break;
            }
        }

        // Finalizar la simulación
        endGame();
    }

    /**
     * Ejecuta un solo tick del juego.
     *
     * @param tick Número de tick
     * @throws InterruptedException si el hilo es interrumpido
     */
    private void runTick(int tick) throws InterruptedException {
        System.out.println("\n=== Tick " + tick + " ===");

        // Fase de Decisión: Crear snapshots y enviarlos a las entidades
        GameStateSnapshot snapshot = gameState.createSnapshot();

        System.out.println("Fase de Decisión: Las entidades calculan sus movimientos...");

        // Limpiar el bus de intenciones para este tick
        intentBus.clear();

        // Enviar snapshots a todas las entidades
        for (Entity entity : entities) {
            entity.updateSnapshot(snapshot);
        }

        try {
            // Esperar a que todas las entidades lleguen a la barrera o tiempo de espera agotado
            int phase = phaser.getPhase();
            phaser.awaitAdvanceInterruptibly(phase, 5, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            System.err.println("¡Timeout! Algunas entidades no llegaron a la barrera en tiempo.");
            // Intentar recuperarse
            if (!phaser.isTerminated()) {
                phaser.forceTermination();
            }
            endGame();
            return;
        }

        // Fase de Aplicación: Aplicar los movimientos e intenciones
        System.out.println("Fase de Aplicación: Resolviendo conflictos y actualizando posiciones...");

        // Recoger todas las intenciones de este tick
        List<Intent> intents = intentBus.collectIntents();

        // Aplicar las intenciones y actualizar el estado del juego
        for (Intent intent : intents) {
            // Buscar la entidad correspondiente a esta intención
            Entity entity = findEntityById(intent.getEntityId());

            if (entity != null) {
                Position from = intent.getFrom();
                Position to = intent.getTo();

                // Verificar si el movimiento es válido
                if (isValidMove(entity, to)) {
                    // Mover la entidad a la nueva posición
                    gameState.moveEntity(entity, from, to);

                    // Imprimir el movimiento
                    System.out.println(entity.getName() + " se mueve de " + from + " a " + to);

                    // Verificar condiciones de fin de juego
                    checkGameOverConditions(entity, to);
                }
            }
        }
        // Verificar si el juego ha terminado
        if (gameOver) {
            return;
        }

        // Sincronizar para el siguiente tick
        try {
            int phase = phaser.getPhase();
            phaser.awaitAdvanceInterruptibly(phase, 5, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            System.err.println("¡Timeout en la sincronización para el siguiente tick!");
            if (!phaser.isTerminated()) {
                phaser.forceTermination();
            }
            endGame();
        }
    }

    /**
     * Encuentra una entidad por su ID.
     *
     * @param entityId ID de la entidad
     * @return La entidad si se encuentra, null en caso contrario
     */
    private Entity findEntityById(int entityId) {
        for (Entity entity : entities) {
            if (entity.getId() == entityId) {
                return entity;
            }
        }
        return null;
    }

    /**
     * Verifica si un movimiento es válido.
     *
     * @param entity Entidad que se mueve
     * @param to Posición destino
     * @return true si el movimiento es válido, false en caso contrario
     */
    private boolean isValidMove(Entity entity, Position to) {
        // Verificar límites del tablero
        if (to.row() < 0 || to.row() >= gameState.getBoardSize() ||
                to.col() < 0 || to.col() >= gameState.getBoardSize()) {
            return false;
        }

        // Verificar si hay un muro
        if (gameState.getCellAt(to) == CellType.WALL) {
            return false;
        }

        return true;
    }

    /**
     * Verifica las condiciones de fin de juego.
     *
     * @param entity Entidad que se movió
     * @param position Nueva posición de la entidad
     */
    private void checkGameOverConditions(Entity entity, Position position) {
        // Neo llega al teléfono
        if (entity.getType() == CellType.NEO && position.equals(gameState.getPhonePosition())) {
            gameOver = true;
            gameResult = "¡Victoria! Neo ha llegado al teléfono y ha escapado de la Matrix.";
            return;
        }

        // Un agente alcanza a Neo
        if (entity.getType() == CellType.AGENT) {
            for (Entity otherEntity : entities) {
                if (otherEntity.getType() == CellType.NEO && position.equals(otherEntity.getPosition())) {
                    gameOver = true;
                    gameResult = "¡Derrota! Un agente ha capturado a Neo.";
                    return;
                }
            }
        }
    }

    /**
     * Finaliza el juego y libera recursos.
     */
    private void endGame() {
        // Detener todas las entidades
        for (Entity entity : entities) {
            entity.stop();
        }

        // Terminar la barrera phaser
        if (!phaser.isTerminated()) {
            phaser.forceTermination();
        }

        // Interrumpir todos los hilos de entidades
        for (Thread thread : entityThreads) {
            thread.interrupt();
        }

        // Esperar a que todos los hilos terminen (con timeout)
        for (Thread thread : entityThreads) {
            try {
                thread.join(500); // Esperar 500ms máximo por hilo
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // Mostrar resultado final
        if (gameResult != null) {
            System.out.println("\n" + gameResult);
        } else {
            System.out.println("\nSimulación finalizada después de alcanzar el máximo de ticks (" + maxTicks + ").");
        }

        System.out.println("Estado final:");
        System.out.println(gameState.toAsciiArt());
    }
}