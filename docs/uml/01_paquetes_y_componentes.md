# UML 01. Paquetes y componentes

El siguiente diagrama resume la organización general del sistema y el flujo principal de dependencias.

SVG renderizado: [01_paquetes_y_componentes.svg](svg/01_paquetes_y_componentes.svg)

![UML 01. Paquetes y componentes](svg/01_paquetes_y_componentes.svg)

```mermaid
classDiagram
direction LR

namespace sim {
  class Main
}

namespace sim_config {
  class PropertiesConfigLoader
  class SimulationConfig
  class DiseaseConfig
  class WorldConfig
}

namespace sim_simulation {
  class Simulation
}

namespace sim_simulation_phases {
  class MovementPhase
  class InfectionPhase
  class DiseaseProgressionPhase
}

namespace sim_render {
  class Renderer
  class AbstractRenderer
  class TtyRenderer
  class FileRenderer
}

namespace sim_world {
  class World
}

namespace sim_world_board {
  class Board
  class RectangularBoard
}

namespace sim_world_person {
  class Person
  class PersonState
  class CellPosition
}

namespace sim_world_policy {
  class MovementPolicy
  class RandomMovementPolicy
}

Main --> PropertiesConfigLoader : loadFromPath()
Main --> Simulation : run()

PropertiesConfigLoader --> SimulationConfig
PropertiesConfigLoader --> DiseaseConfig
PropertiesConfigLoader --> WorldConfig

Simulation --> SimulationConfig
Simulation --> World
Simulation --> MovementPhase
Simulation --> InfectionPhase
Simulation --> DiseaseProgressionPhase
Simulation --> Renderer
Simulation --> MovementPolicy

World --> Board
World --> Person

MovementPhase --> MovementPolicy
MovementPhase --> World
InfectionPhase --> World
DiseaseProgressionPhase --> World

RandomMovementPolicy ..|> MovementPolicy
RectangularBoard ..|> Board

AbstractRenderer ..|> Renderer
TtyRenderer --|> AbstractRenderer
FileRenderer --|> AbstractRenderer

Person --> PersonState
Person --> CellPosition
```

Lectura del diagrama:

- `Main` solo arranca la simulación.
- `Simulation` compone el sistema y ejecuta el ciclo temporal.
- `World` es el centro del estado mutable del dominio.
- `Board`, `MovementPolicy` y `Renderer` son puntos claros de variación.
- Los nombres `sim_config`, `sim_simulation`, `sim_render` y análogos representan paquetes del código fuente.
