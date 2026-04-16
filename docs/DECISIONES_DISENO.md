# Decisiones de diseno del proyecto `covid-oop`

## 1. Alcance

Este documento describe la solucion Java actual del simulador epidemiologico tras el rediseño incremental.

Cambios estructurales clave aplicados:

- Estructura por dominio: `world`, `simulation`, `render`, `config`.
- Modelo SIRD con estado `DEAD`.
- Configuracion externa unificada en `config.json`.
- Posicion fuera de `Person` para preparar evolucion hacia ECS/FP.

## 2. Logica de simulacion

El ciclo por tick se mantiene en tres fases:

1. `MovementPhase.apply(world)`
2. `InfectionPhase.apply(world)`
3. `DiseaseProgressionPhase.apply(world)`

El orden mantiene causalidad: primero distribucion espacial, luego contacto, luego progresion clinica.

### 2.1 Logica de movimiento (`MovementPhase`)

`MovementPhase.apply(world)` realiza el movimiento en tres pasos:

1. Crea una copia de la poblacion activa y la baraja con `Random` para evitar sesgos por orden fijo.
2. Construye un conjunto `occupied` con las posiciones ocupadas al inicio del tick.
3. Itera persona a persona:
   - si la persona esta fallecida, no se mueve,
   - libera temporalmente su celda actual de `occupied`,
   - delega en `MovementPolicy` la eleccion de destino,
   - actualiza posicion en `World` y vuelve a marcar la celda como ocupada.

Este protocolo evita colisiones (dos personas en la misma celda) dentro del mismo tick y mantiene `Simulation` libre de reglas de bajo nivel.

### 2.2 Eleccion de siguiente posicion (`RandomMovementPolicy`)

La politica actual implementa la seleccion aleatoria del destino sobre candidatas ya calculadas por `Board`:

1. Obtiene la posicion actual de la persona.
2. Solicita a `Board.getAvailablePositions(current, occupied)` la lista de candidatas.
3. Si no hay candidatas, devuelve la posicion actual.
4. Si hay candidatas, selecciona una de forma uniforme con `random.nextInt(...)`.

La vecindad usada es de Moore (8 direcciones: ortogonal + diagonal) y `Board` centraliza la logica espacial (limites + ocupacion).

### 2.3 Logica de contagio (`InfectionPhase`)

`InfectionPhase.apply(world)` separa deteccion y aplicacion para evitar efectos en cascada dentro del mismo barrido:

1. Recorre la poblacion activa y construye `infectedPositions` con las posiciones ocupadas por infectados.
2. Recorre solo las personas susceptibles.
3. Para cada susceptible, consulta `world.hasInfectedNeighbor(...)` (vecindad de Moore) y, si hay contacto, aplica Bernoulli `random.nextDouble() < infectionProbability`.
4. Acumula candidatos en `toInfect` y realiza `person.infect()` al final.

Este enfoque mantiene consistencia epidemiologica: una infeccion nueva en este tick no contagia instantaneamente durante el mismo recorrido.

### 2.4 Logica de progresion clinica (`DiseaseProgressionPhase`)

`DiseaseProgressionPhase.apply(world)` resuelve infecciones activas segun tiempo y mortalidad:

1. Itera sobre una copia de la poblacion activa para permitir bajas sin romper la iteracion.
2. Si la persona esta infectada, incrementa su contador (`advanceInfectionTime()`).
3. Si no alcanza `recoveryTicks`, continua infectada.
4. Si alcanza umbral, aplica Bernoulli con `mortalityProbability`:
   - si fallece: `person.die()` y `world.removePerson(person)`,
   - si sobrevive: `person.recover()`.

El resultado de fase cierra el tick con estados SIRD coherentes y conteo acumulado de fallecidos en `World`.

## 3. Arquitectura y responsabilidades

### 3.1 `src/sim/world`

- `Board`: geometria del tablero, limites y vecindad.
- `World`: estado activo de simulacion (personas, posiciones, conteo de fallecidos).
- `Person`: estado epidemiologico y transiciones de enfermedad.
- `CellPosition`: objeto valor inmutable para coordenadas.

### 3.2 `src/sim/simulation`

- `Simulation`: orquestacion del pipeline por tick.
- `policy/*`: estrategia de movimiento (`MovementPolicy`, `RandomMovementPolicy`).
- `phases/*`: reglas de negocio por fase (`MovementPhase`, `InfectionPhase`, `DiseaseProgressionPhase`).

### 3.3 `src/sim/render`

- `Renderer`: contrato de salida.
- `AbstractBoardRenderer`: logica comun de formateo (tablero, leyenda e histograma SIRD).
- `BoardRenderer`: salida por terminal con colores ANSI.
- `FileBoardRenderer`: salida textual a fichero sin colores.

### 3.4 `src/sim/config`

- `DiseaseConfig`, `WorldConfig`, `SimulationConfig`, `RenderConfig`: configuracion tipada por modulo.
- `ProjectConfig`: agregado de configuracion de proyecto.
- `JsonConfigLoader`: carga y validacion estructural de `config.json` usando Jackson.

## 4. Decisiones de diseño relevantes

### 4.1 Separacion `Board` / `World`

Se elimina la sobrecarga de `Board`. La geometria queda en `Board`; el estado dinamico de ejecucion queda en `World`.

Beneficios:

- menor acoplamiento entre espacio y estado epidemiologico,
- mayor cohesion por clase,
- mejor punto de entrada para extensiones del entorno.

### 4.2 Posicion fuera de `Person` (preparacion ECS)

`Person` ya no guarda coordenadas ni movimiento. La localizacion vive en `World` mediante mapeo `Person -> CellPosition`.

Beneficios:

- separa identidad/estado del agente de su componente espacial,
- reduce responsabilidades de la entidad,
- facilita migracion futura a modelos orientados a datos (ECS/FP).

### 4.3 Aleatoriedad controlada y reproducible

La semilla y parametros de simulacion se definen en `config.json`; `Simulation` propaga un `Random` controlado al resto de componentes.

Beneficio: ejecuciones repetibles para comparacion OO/FP y experimentacion.

## 5. Principios OO aplicados

- **SRP**: fases por tick con responsabilidad unica; `Simulation` solo coordina.
- **OCP**: nuevas politicas de movimiento o renderizadores sin tocar la orquestacion.
- **DIP**: dependencia de abstracciones (`MovementPolicy`, `Renderer`).
- **Value Object**: `CellPosition` con identidad por valor.

## 6. Estado actual del rediseño

El diseño actual corrige los problemas principales detectados en 2.2 (A-F):

- documentacion y codigo alineados,
- estructura de paquetes expresiva por dominio,
- responsabilidades de `Board` acotadas,
- encapsulamiento reforzado via `World`,
- aleatoriedad controlada desde configuracion,
- `Person` desacoplada de posicion para preparar ECS.
