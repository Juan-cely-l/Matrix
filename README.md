

#  Matrix Simulation Project


---

## Descripción

Este proyecto implementa una **simulación concurrente inspirada en *The Matrix***, donde **Neo** (el protagonista) debe llegar a un teléfono (**T**) para escapar, mientras es perseguido por múltiples **Agentes** (**A**) dentro de un tablero de **10×10**.

La simulación se ejecuta en **ticks** (turnos), en los que cada entidad calcula sus movimientos **en paralelo** y un **árbitro central** resuelve conflictos y actualiza el estado del juego.

---

## Características Principales

- **Concurrencia real:** Cada entidad (Neo y Agentes) corre en su propio `Thread`.
- **Sincronización garantizada:** Uso de `Phaser` para coordinar las fases y evitar *race conditions*.
- **Arquitectura Árbitro-Entidad:** Un hilo principal aplica las decisiones y actualiza el tablero.
- **IA integrada:** Pathfinding BFS para que Neo busque el teléfono y los Agentes persigan a Neo.
- **Ejecución determinista:** Uso de semilla fija para reproducir las mismas partidas.
- **Renderizado ASCII:** Visualización clara del tablero en consola.
- **Configuración flexible:** Control de mapa, semilla, velocidad y número de agentes.

---

## Estructura del Proyecto

```
org.escuelaing.edu.co.matrix/
├── Main.java                    # Punto de entrada
├── Game.java                    # Árbitro central y bucle principal
├── GameState.java               # Estado mutable del juego
├── GameStateSnapshot.java       # Snapshot inmutable para lectura concurrente
├── Position.java                # Coordenadas (fila, columna)
├── CellType.java                # Tipos de celda
├── MapParser.java               # Convierte mapas ASCII en GameState
│
├── entity/
│   ├── Entity.java              # Clase base abstracta
│   ├── Neo.java                 # Protagonista
│   └── Agent.java               # Enemigos
│
├── intent/
│   ├── Intent.java              # Movimiento intencionado
│   └── IntentBus.java           # Cola de intenciones
│
├── pathfinding/
│   ├── PathFinder.java          # Interfaz de pathfinding
│   └── BfsPathFinder.java       # BFS determinista
│
└── util/
    └── RandomMapGenerator.java  # Generador de mapas
```

---

## Requisitos Previos

- **Java JDK 11+**
- **Maven 3.6+**
- **IntelliJ IDEA / Eclipse** (opcional para desarrollo)

---

## Compilación y Ejecución

### Usando Maven
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="org.escuelaing.edu.co.matrix.Main"
```

### Desde IntelliJ IDEA
1. Abrir el proyecto.
2. Botón derecho en `Main.java`.
3. Seleccionar **Run 'Main.main()'**.

### Usando JAR ejecutable
```bash
mvn clean package
java -jar target/matrix-simulation-1.0.jar
```

---

## Opciones de Configuración

Ejemplo de ejecución:
```bash
java -cp target/classes org.escuelaing.edu.co.matrix.Main [SEMILLA] [TICK_DELAY_MS] [MAX_TICKS] [OPCIONES]
```

**Argumentos posicionales:**
- `SEMILLA` → Entero para semilla del generador aleatorio (default: `42`)
- `TICK_DELAY_MS` → Tiempo en ms entre ticks (default: `50`)
- `MAX_TICKS` → Máximo de ticks antes de finalizar (default: `100`)

**Opciones:**
- `--random` / `-r` → Generar mapa aleatorio
- `--fast` / `-f` → 10ms por tick
- `--instant` / `-i` → Sin delay (velocidad máxima)

**Ejemplos:**
```bash
# Mapa predeterminado
java -cp target/classes org.escuelaing.edu.co.matrix.Main

# Mapa aleatorio con semilla fija
java -cp target/classes org.escuelaing.edu.co.matrix.Main 123 --random

# Modo instantáneo
java -cp target/classes org.escuelaing.edu.co.matrix.Main --instant
```

---

## Ejemplo de Uso y Salida

```bash
java -cp target/classes org.escuelaing.edu.co.matrix.Main --instant --random
```

**Salida parcial:**
```
MATRIX SIMULATION
Usando mapa aleatorio con semilla: 42

Mapa inicial:
##########
#........#
#....T...#
#........#
...
¡Victoria! Neo ha llegado al teléfono y ha escapado de la Matrix.
```

---

## Cómo Contribuir

1. **Fork** del repositorio.
2. Crear rama de feature:  
   `git checkout -b feature/nueva-funcionalidad`
3. Hacer commit:  
   `git commit -m 'Añadida nueva funcionalidad'`
4. Subir cambios:  
   `git push origin feature/nueva-funcionalidad`
5. Abrir un **Pull Request**.

---

##  Posibles Mejoras

- UI gráfica con JavaFX / Swing.
- Más tipos de entidades y mecánicas.
- Obstáculos dinámicos.
- IA avanzada (A*, Minimax).
- Sistema de niveles y dificultad creciente.
- Modo multijugador.

---



---

Si quieres, puedo ayudarte a **agregar un diagrama visual de arquitectura** y un **GIF de ejemplo de ejecución** para que tu README sea todavía más atractivo en GitHub. ¿Quieres que lo prepare?
