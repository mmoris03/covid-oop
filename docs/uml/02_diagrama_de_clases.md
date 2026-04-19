# UML 02. Diagrama de clases principal

Este diagrama se centra en las clases más relevantes y en sus relaciones operativas.

SVG renderizado: [02_diagrama_de_clases.svg](svg/02_diagrama_de_clases.svg)

![UML 02. Diagrama de clases principal](svg/02_diagrama_de_clases.svg)

```mermaid
classDiagram
direction TB

class Simulation {
  -String diseaseName
  -World world
  -int totalTicks
  -MovementPhase movementPhase
  -InfectionPhase infectionPhase
  -DiseaseProgressionPhase diseaseProgressionPhase
  -Renderer renderer
  +Simulation(SimulationConfig)
  +run()
}

class SimulationConfig {
  <<record>>
  +int totalTicks
  +long randomSeed
  +String movementPolicy
  +DiseaseConfig diseaseConfig
  +WorldConfig worldConfig
}

class DiseaseConfig {
  -String diseaseName
  -double infectionProbability
  -int recoveryTicks
  -double mortalityProbability
}

class WorldConfig {
  -BoardShape boardShape
  -List~Integer~ boardArguments
  -int population
  -int initialInfectedCount
}

class World {
  -Board board
  -int totalPopulation
  -List~Person~ people
  +getPeopleOnBoard() List~Person~
  +getSusceptiblePeople() List~Person~
  +getInfectedPeople() List~Person~
  +countInfectedNeighbors(Person) int
  +move(Person, MovementPolicy)
}

class Board {
  <<interface>>
  +getBoardInfo() String
  +getCapacity() int
  +getAllCells() List~CellPosition~
  +getAdjacentPositions(CellPosition) Set~CellPosition~
  +getAvailablePositions(CellPosition, Set~CellPosition~) List~CellPosition~
  +print(Map~CellPosition,String~)
}

class RectangularBoard {
  -int width
  -int height
}

class Person {
  -PersonState state
  -CellPosition position
  -int infectionTime
  +infect()
  +advanceInfectionTime()
  +hasReachedInfectionOutcomeTime(int) boolean
  +recover()
  +die()
  +moveTo(CellPosition)
}

class PersonState {
  <<enumeration>>
  SUSCEPTIBLE
  INFECTED
  RECOVERED
  DEAD
}

class CellPosition {
  -int row
  -int col
}

class MovementPolicy {
  <<interface>>
  +chooseNextPosition(Person, World) CellPosition
}

class RandomMovementPolicy

class MovementPhase {
  -MovementPolicy movementPolicy
  +apply(World)
}

class InfectionPhase {
  -double infectionProbability
  +apply(World)
}

class DiseaseProgressionPhase {
  -int recoveryTicks
  -double mortalityProbability
  +apply(World)
}

class Renderer {
  <<interface>>
  +renderHeader(String, World, int)
  +render(World, int)
}

class AbstractRenderer
class TtyRenderer
class FileRenderer

Simulation --> SimulationConfig
Simulation --> World
Simulation --> MovementPhase
Simulation --> InfectionPhase
Simulation --> DiseaseProgressionPhase
Simulation --> Renderer

SimulationConfig --> DiseaseConfig
SimulationConfig --> WorldConfig

World *-- Person
World *-- Board

RectangularBoard ..|> Board
RandomMovementPolicy ..|> MovementPolicy

MovementPhase --> MovementPolicy
MovementPhase --> World
InfectionPhase --> World
DiseaseProgressionPhase --> World

Person --> PersonState
Person --> CellPosition

AbstractRenderer ..|> Renderer
TtyRenderer --|> AbstractRenderer
FileRenderer --|> AbstractRenderer
```

Notas:

- `World` agrega a las personas, pero las personas siguen siendo objetos mutables independientes.
- `Person` conserva tanto estado epidemiológico como posición espacial.
- Las fases no se conocen entre sí; toda coordinación temporal la realiza `Simulation`.
