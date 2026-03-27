# covid-oop

Simulador SIR en Java basado en agentes que se mueven en una grilla 2D discreta.
El objetivo de este README es explicar con claridad la logica de simulacion y la arquitectura del sistema.

## 1. Modelo del problema

El sistema representa una poblacion de personas (`Person`) dentro de un mundo (`World`) que contiene un tablero (`Board`).

Cada persona tiene un estado epidemiologico:

- `SUSCEPTIBLE`: puede infectarse.
- `INFECTED`: puede contagiar y evoluciona temporalmente.
- `RECOVERED`: no vuelve a contagiarse en el modelo actual.

La proximidad se define por vecindad de celdas colindantes (8 direcciones: ortogonal + diagonal), equivalente a distancia de Chebyshev 1.

## 2. Dinamica temporal de la simulacion

El motor ejecuta ticks discretos. En cada tick, `src/app/Simulation.java` aplica un pipeline con orden fijo:

1. `MovementService.moveAll(world)`
2. `InfectionService.apply(world)`
3. `DiseaseProgressionService.apply(world)`

Este orden es relevante semantica y matematicamente:

- el contagio se evalua con posiciones ya actualizadas tras el movimiento;
- la progresion temporal se aplica despues de resolver contagios del tick;
- el sistema evita acoplar visualizacion con reglas de negocio.

### Diagrama de flujo del tick

```mermaid
flowchart LR
	A[Simulation.tick] --> B[MovementService.moveAll]
	B --> C[InfectionService.apply]
	C --> D[DiseaseProgressionService.apply]
```

## 3. Arquitectura por capas

### 3.1 Dominio

- `src/domain/CellPosition.java`: objeto valor inmutable para coordenadas `(row, col)`.
- `src/domain/Board.java`: geometria de la grilla (limites y calculo de vecinos adyacentes).
- `src/domain/Person.java`: entidad con identidad, estado de salud, posicion e historial de infeccion.
- `src/domain/World.java`: agregado que encapsula el estado global (`Board` + poblacion).

### 3.2 Politicas y servicios

- `src/policies/MovementPolicy.java`: contrato de estrategia para decidir la siguiente posicion.
- `src/policies/RandomMovementPolicy.java`: estrategia concreta de movimiento aleatorio.
- `src/services/MovementService.java`: aplica la politica de movimiento sobre toda la poblacion.
- `src/services/InfectionService.java`: regla de contagio local por vecindad.
- `src/services/DiseaseProgressionService.java`: transiciones temporales de enfermedad (infectado a recuperado).

### 3.3 Aplicacion y UI

- `src/app/Main.java`: composicion de dependencias, parametros iniciales y bucle principal.
- `src/app/Simulation.java`: orquestacion del tick (sin logica de presentacion).
- `src/ui/BoardRenderer.java`: representacion del tablero y metricas en consola.

## 4. Diagrama de clases (vista de diseno)

```mermaid
classDiagram
	class Main {
	  +main(String[] args)
	}

	class Simulation {
	  -movementService: MovementService
	  -infectionService: InfectionService
	  -diseaseProgressionService: DiseaseProgressionService
	  +tick(World world)
	}

	class World {
	  -board: Board
	  -people: List~Person~
	}

	class Board {
	  -rows: int
	  -cols: int
	  +isInside(CellPosition): boolean
	  +getAdjacentPositions(CellPosition): List~CellPosition~
	}

	class Person {
	  -id: int
	  -state: HealthState
	  -position: CellPosition
	  -infectionTime: int
	}

	class CellPosition {
	  -row: int
	  -col: int
	}

	class MovementPolicy {
	  <<interface>>
	  +chooseNextPosition(Person, World): CellPosition
	}

	class RandomMovementPolicy {
	  -random: Random
	  +chooseNextPosition(Person, World): CellPosition
	}

	class MovementService {
	  -movementPolicy: MovementPolicy
	  +moveAll(World)
	}

	class InfectionService {
	  +apply(World)
	}

	class DiseaseProgressionService {
	  -recoveryTicks: int
	  +apply(World)
	}

	class BoardRenderer {
	  +render(World)
	}

	Main --> Simulation
	Main --> World
	Main --> BoardRenderer

	Simulation --> MovementService
	Simulation --> InfectionService
	Simulation --> DiseaseProgressionService

	MovementService --> MovementPolicy
	RandomMovementPolicy ..|> MovementPolicy

	World --> Board
	World --> Person
	Person --> CellPosition
	Board --> CellPosition
	BoardRenderer --> World
```

