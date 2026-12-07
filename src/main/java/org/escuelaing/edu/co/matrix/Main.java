package org.escuelaing.edu.co.matrix;

import org.escuelaing.edu.co.matrix.util.RandomMapGenerator;

import java.util.Random;

/**
 * Clase principal para iniciar la simulación Matrix.
 */
public class Main {
    // Mapa predeterminado para la simulación
    private static final String DEFAULT_MAP =
            "##########\n" +
                    "#........#\n" +
                    "#.##.##..#\n" +
                    "#.#....#.#\n" +
                    "#.#.##.#.#\n" +
                    "#N#....#T#\n" +
                    "#.######.#\n" +
                    "#.A......#\n" +
                    "#....A...#\n" +
                    "##########";

    // Configuración predeterminada (modificada para mayor velocidad)
    private static final long DEFAULT_SEED = 42L;
    private static final int DEFAULT_TICK_DELAY_MS = 50;  // Reducido de 500ms a 50ms (10x más rápido)
    private static final int DEFAULT_MAX_TICKS = 100;

    public static void main(String[] args) {
        // Mostrar información del usuario y fecha/hora de ejecución
        System.out.println("=================================================");
        System.out.println("MATRIX SIMULATION");
        System.out.println("Current Date and Time (UTC): 2025-08-23 06:15:15");
        System.out.println("User's Login: Juan-cely-l");
        System.out.println("=================================================");

        // Parsear argumentos de línea de comandos o usar valores predeterminados
        boolean useRandomMap = false;
        long seed = DEFAULT_SEED;
        int tickDelayMs = DEFAULT_TICK_DELAY_MS;
        int maxTicks = DEFAULT_MAX_TICKS;

        // Procesar argumentos
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--random") || args[i].equals("-r")) {
                useRandomMap = true;
                continue;
            }

            if (args[i].equals("--fast") || args[i].equals("-f")) {
                tickDelayMs = 10;  // Modo ultra-rápido: 10ms por tick
                continue;
            }

            if (args[i].equals("--instant") || args[i].equals("-i")) {
                tickDelayMs = 0;  // Sin retraso entre ticks (máxima velocidad)
                continue;
            }

            // Procesar otros argumentos como antes
            if (i == 0 && !args[i].startsWith("-")) {
                try {
                    seed = Long.parseLong(args[i]);
                } catch (NumberFormatException e) {
                    System.err.println("Semilla inválida, usando predeterminada: " + DEFAULT_SEED);
                }
            } else if (i == 1 && !args[i].startsWith("-")) {
                try {
                    tickDelayMs = Integer.parseInt(args[i]);
                } catch (NumberFormatException e) {
                    System.err.println("Retraso de tick inválido, usando predeterminado: " + DEFAULT_TICK_DELAY_MS);
                }
            } else if (i == 2 && !args[i].startsWith("-")) {
                try {
                    maxTicks = Integer.parseInt(args[i]);
                } catch (NumberFormatException e) {
                    System.err.println("Máximo de ticks inválido, usando predeterminado: " + DEFAULT_MAX_TICKS);
                }
            }
        }

        // Informar sobre la velocidad de la simulación
        System.out.println("Simulación configurada con " + tickDelayMs + "ms por tick");
        if (useRandomMap) {
            System.out.println("Usando mapa aleatorio con semilla: " + seed);
        } else {
            System.out.println("Usando mapa predeterminado");
        }

        // Determinar qué mapa usar
        String mapString;
        if (useRandomMap) {
            System.out.println("Generando mapa aleatorio con semilla: " + seed);
            Random random = new Random(seed);
            mapString = RandomMapGenerator.generate(random);
        } else {
            mapString = DEFAULT_MAP;
        }

        // Mostrar mapa inicial
        System.out.println("Mapa inicial:");
        System.out.println(mapString);
        System.out.println();

        // Inicializar el juego
        Game game = new Game(mapString, seed, tickDelayMs, maxTicks);

        // Inicializar entidades
        game.initialize();

        // Ejecutar el juego
        game.run();
    }
}