classDiagram
direction BT
class Board {
  + getHeight() int
  + getPeople() List~Person~
  - setPopulationSize(int) void
  - initializePeople() void
  - setWidth(int) void
  - setInitialInfectedCount(int) void
  + getAdjacentPositions(CellPosition) List~CellPosition~
  - setHeight(int) void
  + isInside(CellPosition) boolean
  + getWidth() int
}
class BoardRenderer {
  - mergeSymbol(char, char) char
  - stateToSymbol(State) char
  - printColumnHeader(int) void
  - printHorizontalBorder(int) void
  + render(Board, int) void
}
class CellPosition {
  + getCol() int
  + equals(Object) boolean
  + getRow() int
  + hashCode() int
}
class DiseaseProgressionService {
  + apply(Board) void
}
class InfectionService {
  + apply(Board) void
  - hasInfectedNeighbor(CellPosition, Board, Set~CellPosition~) boolean
}
class Main {
  + main(String[]) void
}
class MovementPolicy {
<<Interface>>
  + chooseNextPosition(Person, Board, Set~CellPosition~) CellPosition
}
class MovementService {
  + moveAll(Board) void
}
class Person {
  + isSusceptible() boolean
  + infect() void
  + getState() State
  + getPosition() CellPosition
  + isInfected() boolean
  + moveTo(CellPosition) void
  + progressDisease(int) void
}
class RandomMovementPolicy {
  + chooseNextPosition(Person, Board, Set~CellPosition~) CellPosition
}
class Renderer {
<<Interface>>
  + render(Board, int) void
}
class Simulation {
  ~ run() void
  - tick() void
  + builder() Builder
}

Board "1" *--> "people *" Person 
BoardRenderer  ..>  Renderer 
MovementService "1" *--> "movementPolicy 1" MovementPolicy 
Person "1" *--> "position 1" CellPosition 
RandomMovementPolicy  ..>  MovementPolicy 
Simulation "1" *--> "board 1" Board 
Simulation "1" *--> "diseaseProgressionService 1" DiseaseProgressionService 
Simulation "1" *--> "infectionService 1" InfectionService 
Simulation "1" *--> "movementService 1" MovementService 
Simulation "1" *--> "renderer 1" Renderer 
