# Decisiones de diseno del proyecto `covid-oop`

## 1. Objetivo y criterio de profundidad

Este documento adopta un enfoque mixto **academico + tecnico-pragmatico**:

- Academico: fundamenta decisiones con principios de ingenieria del software (SOLID, cohesion, acoplamiento, patrones, invariantes).
- Tecnico-pragmatico: conecta cada principio con clases concretas, trade-offs y efectos observables en el codigo.

El objetivo es justificar **por que** la arquitectura actual es razonable para un TFG, sin sobredisenar ni perder rigor.

## 2. Contexto funcional y restricciones del problema

El sistema implementa una simulacion SIR discreta:

- cada `Person` ocupa una celda de un `Board`,
- en cada tick se ejecuta: `movimiento -> contagio -> progresion`,
- la cercania epidemiologica se define por vecindad de Moore (8 celdas colindantes),
- la salida es una vista 2D en terminal (`BoardRenderer`).

Restricciones relevantes:

- mundo finito de dimensiones fijas,
- estocasticidad (uso de `Random`),
- necesidad de observar evolucion temporal de forma legible,
- prioridad en mantenibilidad y extensibilidad sobre optimizacion prematura.

## 3. Vista arquitectonica por paquetes

La reorganizacion en paquetes refleja fronteras de responsabilidad:

- `src/domain`: modelo del problema (estado + invariantes)
- `src/services`: reglas de negocio por fase del tick
- `src/policies`: algoritmos intercambiables (estrategias)
- `src/app`: composicion y orquestacion
- `src/ui`: presentacion

### Diagrama de dependencias entre paquetes

```mermaid
flowchart LR
    app[app] --> services[services]
    app --> domain[domain]
    app --> policies[policies]
    app --> ui[ui]
    services --> domain
    services --> policies
    ui --> domain
    policies --> domain
```

Lectura de diseno:

- `domain` no depende de capas superiores: reduce acoplamiento ascendente.
- `ui` depende de `domain` para lectura de estado, pero no altera reglas epidemiologicas.
- `app` queda como capa de ensamblado (composition root), no como capa de logica de negocio.

## 4. Diagrama de clases detallado

```mermaid
classDiagram
    class Main {
      +main(String[] args) void
      -createPopulation(Board board, int population, Random random) List~Person~
    }

    class Simulation {
      -world: World
      -movementService: MovementService
      -infectionService: InfectionService
      -diseaseProgressionService: DiseaseProgressionService
      +tick() void
      +getWorld() World
    }

    class World {
      -board: Board
      -people: List~Person~
      +getBoard() Board
      +getPeople() List~Person~
    }

    class Board {
      -width: int
      -height: int
      +getWidth() int
      +getHeight() int
      +isInside(CellPosition position) boolean
      +getAdjacentPositions(CellPosition position) List~CellPosition~
    }

    class CellPosition {
      -row: int
      -col: int
      +getRow() int
      +getCol() int
      +equals(Object o) boolean
      +hashCode() int
    }

    class Person {
      <<entity>>
      -id: int
      -position: CellPosition
      -state: State
      -infectionTime: int
      +moveTo(CellPosition newPosition) void
      +isSusceptible() boolean
      +isInfected() boolean
      +infect() void
      +progressDisease(int recoveryTicks) void
      +getPosition() CellPosition
      +getState() State
      +getId() int
    }

    class MovementService {
      <<service>>
      -movementPolicy: MovementPolicy
      -random: Random
      +moveAll(World world) void
    }

    class InfectionService {
      <<service>>
      -infectionProbability: double
      -random: Random
      +apply(World world) void
      -hasInfectedNeighbor(CellPosition position, Board board, Set~CellPosition~ infectedPositions) boolean
    }

    class DiseaseProgressionService {
      <<service>>
      -recoveryTicks: int
      +apply(World world) void
    }

    class MovementPolicy {
      <<interface>>
      +chooseNextPosition(Person person, World world, Set~CellPosition~ occupiedPositions) CellPosition
    }

    class RandomMovementPolicy {
      <<strategy>>
      -random: Random
      +chooseNextPosition(Person person, World world, Set~CellPosition~ occupiedPositions) CellPosition
    }

    class BoardRenderer {
      <<ui>>
      +render(World world, int tick) void
      -stateToSymbol(Person.State state) char
      -mergeSymbol(char current, char incoming) char
      -printHorizontalBorder(int width) void
    }

    Main --> Simulation : crea
    Main --> BoardRenderer : crea
    Main --> World : compone
    Simulation --> MovementService
    Simulation --> InfectionService
    Simulation --> DiseaseProgressionService
    World --> Board
    World --> Person
    Person --> CellPosition
    MovementService --> MovementPolicy
    RandomMovementPolicy ..|> MovementPolicy
    MovementService --> World
    InfectionService --> World
    DiseaseProgressionService --> World
    BoardRenderer --> World
```

## 5. Relacion entre diseno, patrones y principios

## 5.1 Pattern mapping

1. **Strategy**
   - `MovementPolicy` + `RandomMovementPolicy`
   - Motivo: separar variabilidad algoritmica (movimiento) del servicio que coordina la fase.

2. **Service Layer**
   - `MovementService`, `InfectionService`, `DiseaseProgressionService`
   - Motivo: aislar reglas de aplicacion por caso de uso temporal (tick).

3. **Value Object**
   - `CellPosition`
   - Motivo: semantica por valor para operar en conjuntos/mapas sin ambiguedad referencial.

4. **Pipeline (orquestacion por etapas)**
   - `Simulation.tick()`
   - Motivo: explicitar orden causal del modelo epidemiologico.

## 5.2 SOLID aplicado al codigo

### S - Single Responsibility Principle

- `Board`: geometria y vecindad.
- `Person`: estado individual y transiciones internas.
- `InfectionService`: contagio.
- `BoardRenderer`: representacion de estado.

Efecto: cambios funcionales se localizan en una clase/servicio principal.

### O - Open/Closed Principle

- Extension natural via nuevas politicas de movimiento sin tocar `MovementService`.
- Posibilidad de agregar nuevas fases en `Simulation` sin reescribir dominio.

### L - Liskov Substitution Principle

- Cualquier implementacion de `MovementPolicy` debe ser sustituible, siempre que respete el contrato de retornar posiciones validas y coherentes con el contexto de ocupacion.

### I - Interface Segregation Principle

- `MovementPolicy` es una interfaz pequena y orientada a un unico comportamiento.

### D - Dependency Inversion Principle

- `MovementService` depende de la abstraccion `MovementPolicy` en lugar de una estrategia concreta.
- `Main` actua como composition root e inyecta dependencias.

## 6. Secuencia temporal y consistencia de estado

### Diagrama de secuencia de un tick

```mermaid
sequenceDiagram
    participant Sim as Simulation
    participant Mov as MovementService
    participant Pol as MovementPolicy
    participant Inf as InfectionService
    participant Dis as DiseaseProgressionService
    participant Wor as World
    participant Per as Person

    Sim->>Mov: moveAll(world)
    Mov->>Wor: getPeople()
    loop por persona (orden aleatorizado)
        Mov->>Pol: chooseNextPosition(person, world, occupied)
        Pol-->>Mov: nextPosition
        Mov->>Per: moveTo(nextPosition)
    end

    Sim->>Inf: apply(world)
    Inf->>Wor: getPeople()
    Note over Inf: snapshot infectedPositions
    loop por susceptibles
        Inf->>Wor: getBoard().getAdjacentPositions(pos)
        Inf->>Per: infect() (solo batch final)
    end

    Sim->>Dis: apply(world)
    Dis->>Wor: getPeople()
    loop por persona
        Dis->>Per: progressDisease(recoveryTicks)
    end
```

### Decisiones temporales justificadas

- **Snapshot de infectados**: evita cascadas de contagio dentro de la misma fase y mejora determinismo semantico.
- **Batch de infecciones**: separa lectura y escritura de estado en contagio.
- **Orden aleatorio de movimiento**: reduce sesgo por orden fijo de lista.

## 7. Modelo de estados epidemiologicos

```mermaid
stateDiagram-v2
    [*] --> SUSCEPTIBLE
    SUSCEPTIBLE --> INFECTED: infect()
    INFECTED --> RECOVERED: infectionTime > recoveryTicks
    RECOVERED --> RECOVERED: estado absorbente
```

Notas:

- `infect()` protege la transicion para evitar infecciones redundantes.
- `RECOVERED` se trata como estado terminal en el modelo actual.

## 8. Acoplamiento, cohesion y encapsulamiento

## 8.1 Acoplamiento

- **Bajo acoplamiento inter-capas**: `domain` no conoce `ui` ni `app`.
- **Acoplamiento controlado por contexto**: `services` operan sobre `World` para evitar listas de parametros extensas.
- **Acoplamiento por abstraccion**: `MovementService` no depende de `RandomMovementPolicy` directamente.

## 8.2 Cohesion

- **Alta cohesion funcional** en servicios (cada uno modela una fase).
- **Alta cohesion estructural** en dominio (`Board`, `CellPosition`, `Person`).
- **Cohesion de coordinacion** en `Simulation`.

## 8.3 Encapsulamiento y visibilidad

- estado interno privado en clases clave,
- mutaciones expresadas mediante metodos de dominio con semantica (`infect`, `progressDisease`, `moveTo`),
- menor probabilidad de estados inconsistentes frente a setters genericos.

## 9. Trade-offs y decisiones alternativas (estilo ADR resumido)

| Decision | Alternativa descartada | Motivo de descarte | Justificacion final |
|---|---|---|---|
| Tablero discreto | Coordenadas continuas + distancia euclidea | Mayor coste para vecindad y menos interpretabilidad visual | Modelo discreto coherente con contagio por celdas adyacentes |
| Servicios por fase | Logica centralizada en `Person` | Riesgo de clase monolitica y bajo SRP | Mejor separacion de responsabilidades |
| `MovementPolicy` (Strategy) | Movimiento hardcoded | Cierra extension y aumenta deuda tecnica | OCP/DIP con coste bajo |
| Orquestacion en `Simulation` | Flujo distribuido en varias clases | Menor trazabilidad temporal | Pipeline explicito y auditable |
| Render separado (`ui`) | `System.out` en servicios | Mezcla negocio-presentacion | Facilita evolucion a otras salidas |

## 10. Riesgos tecnicos actuales y mitigaciones

1. **Riesgo de crecimiento de `World`**
   - Mitigacion: mantenerlo como contenedor y mover reglas a servicios.

2. **Ausencia de pruebas automatizadas**
   - Mitigacion prioritaria: tests de vecindad, contagio y progresion.

3. **Parametros en `Main`**
   - Mitigacion: centralizar defaults y setters/getters opcionales en `Simulation`.

4. **Reproducibilidad limitada**
   - Mitigacion: exponer `seed` por CLI.

## 11. Recomendaciones para el TFG (proxima iteracion)

## 11.1 Fortalecer evidencia empirica

- incluir pruebas unitarias por principio (SRP/OCP),
- medir complejidad ciclomatica y acoplamiento (herramientas estaticas),
- registrar metricas SIR por tick para comparar escenarios.

## 11.2 Endurecer contrato de dominio

- devolver vistas inmutables en `World` cuando sea posible,
- documentar invariantes formales (`Board` y `CellPosition`),
- evaluar validaciones defensivas adicionales (posiciones fuera de rango en `moveTo`).

## 11.3 Extensiones compatibles con arquitectura actual

- nuevas estrategias (`AvoidInfectedMovementPolicy`, `ClusterMovementPolicy`),
- nuevos estados epidemiologicos (SEIR),
- nuevos adaptadores de salida (CSV/JSON/UI grafica).

## 12. Conclusiones

La arquitectura actual logra un equilibrio adecuado entre rigor academico y viabilidad de implementacion:

- respeta principios SOLID en puntos criticos,
- aplica patrones con sentido practico (sin sobreingenieria),
- mantiene bajo acoplamiento y alta cohesion,
- deja rutas de evolucion claras para ampliar el alcance del TFG.

En terminos de ingenieria del software, el valor principal no es solo que el simulador funcione, sino que su estructura permita **cambiarlo con coste controlado y con riesgo tecnico acotado**.


