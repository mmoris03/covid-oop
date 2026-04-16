# covid-oop

Simulador epidemiologico orientado a objetos en Java sobre una rejilla 2D discreta. El modelo implementado es **SIRD** (Susceptible, Infected, Recovered, Dead) con configuracion externa por JSON.

## 1. Como funciona la simulacion

### 1.1 Modelo espacial

- El espacio se representa en un `Board` rectangular.
- Las personas activas viven en `World`.
- La posicion **no** esta dentro de `Person`; se mantiene en `World` como mapeo `Person -> CellPosition`.
- La cercania para contagio y movimiento usa vecindad de Moore (8 celdas adyacentes: ortogonal + diagonal).

### 1.2 Modelo epidemiologico (SIRD)

Estados de `Person.State`:

- `SUSCEPTIBLE`
- `INFECTED`
- `RECOVERED`
- `DEAD`

Transiciones:

- `SUSCEPTIBLE -> INFECTED` por contacto con infectado cercano y probabilidad de contagio.
- `INFECTED -> RECOVERED` o `INFECTED -> DEAD` al resolver la infeccion.
- Al fallecer, la persona sale de la poblacion activa; `World` mantiene el conteo acumulado de fallecidos.

### 1.3 Orden de ejecucion por tick

En cada tick, `Simulation` aplica siempre el mismo pipeline:

1. `MovementPhase.apply(world)`
2. `InfectionPhase.apply(world)`
3. `DiseaseProgressionPhase.apply(world)`

Este orden asegura causalidad: primero cambia la distribucion espacial, luego se evalua contacto y finalmente evoluciona la enfermedad.

### 1.4 Como se mueve una persona y como elige destino

- `MovementPhase` mezcla el orden de personas en cada tick para evitar sesgos sistematicos.
- Mantiene un conjunto `occupied` con celdas ocupadas para impedir colisiones.
- Para cada persona viva, libera su celda actual temporalmente y delega el destino en `MovementPolicy`.
- `Board` construye las posiciones disponibles: celda actual (si libre) + vecinas libres de Moore (8 direcciones).
- Si no hay candidatas, la persona permanece en su posicion.
- Si hay candidatas, selecciona una al azar uniforme y `World` actualiza la posicion.

### 1.5 Como funciona cada fase del simulador

La simulacion aplica tres transformaciones secuenciales sobre el mismo `World` en cada tick.

Flujo conceptual por tick:

```text
estado_t --> MovementPhase --> InfectionPhase --> DiseaseProgressionPhase --> estado_t+1
```

#### Fase 1: `MovementPhase.apply(world)`

Objetivo: recalcular posiciones sin romper la restriccion de una persona por celda.

Entradas relevantes:

- Poblacion activa (`world.getPeople()`).
- Ocupacion espacial inicial (`world.getOccupiedPositions()`).
- Estrategia de movimiento (`MovementPolicy`).

Algoritmo:

1. Copia y baraja la poblacion para evitar sesgos por orden fijo.
2. Inicializa `occupied` con las celdas ocupadas al inicio del tick.
3. Para cada persona viva, ejecuta ciclo atomico local: liberar celda actual -> elegir destino -> mover -> reservar destino.

Eleccion de destino en `RandomMovementPolicy`:

1. Obtiene posicion actual de la persona.
2. Pide a `Board` las posiciones disponibles a partir de la ocupacion actual.
3. Si no hay candidatas, mantiene la posicion actual.
4. Si hay candidatas, selecciona una de forma uniforme.

Efecto de fase: nueva distribucion espacial consistente, lista para evaluar contagios.

#### Fase 2: `InfectionPhase.apply(world)`

Objetivo: modelar contagio local estocastico en funcion de proximidad.

Entradas relevantes:

- Posiciones de infectados al comenzar la fase.
- Probabilidad `infectionProbability`.

Algoritmo:

1. Construye el conjunto de posiciones con personas infectadas.
2. Recorre personas susceptibles y comprueba vecindad infectada.
3. Si hay contacto infectado, aplica experimento Bernoulli (`random < infectionProbability`).
4. Guarda candidatos en `toInfect` y aplica cambios al final.

Efecto de fase: conjunto de nuevos infectados calculado sin cascadas artificiales durante el mismo barrido.

#### Fase 3: `DiseaseProgressionPhase.apply(world)`

Objetivo: resolver el desenlace clinico de las infecciones activas.

Entradas relevantes:

- `recoveryTicks`: tiempo minimo para resolver infeccion.
- `mortalityProbability`: probabilidad de fallecimiento al resolver.

Algoritmo:

1. Recorre infectados y aumenta su contador de tiempo de infeccion.
2. Si una persona no alcanza `recoveryTicks`, permanece infectada.
3. Si alcanza umbral, aplica Bernoulli de mortalidad.
4. Si fallece, pasa a `DEAD` y se elimina de la poblacion activa; si no, pasa a `RECOVERED`.

Efecto de fase: cierre epidemiologico del tick con estados actualizados y mortalidad acumulada coherente.

#### Garantias del pipeline completo

- **Consistencia espacial**: no hay colisiones por control de `occupied`.
- **Consistencia epidemiologica**: el contagio no depende del orden de iteracion intrafase.
- **Causalidad temporal**: primero cambia el contacto potencial (movimiento), despues ocurre contagio y al final la progresion clinica.

### 1.6 Secuencia de interacciones en un tick

```mermaid
sequenceDiagram
    participant S as Simulation
    participant M as MovementPhase
    participant P as MovementPolicy
    participant I as InfectionPhase
    participant D as DiseaseProgressionPhase
    participant W as World

    S->>M: apply(W)
    M->>W: getPeople(), getOccupiedPositions(), getPosition(...)
    loop por persona viva (orden aleatorio)
        M->>P: chooseNextPosition(person, W, occupied)
        P-->>M: nextPosition
        M->>W: movePerson(person, nextPosition)
    end

    S->>I: apply(W)
    I->>W: getPeople(), getPosition(...), hasInfectedNeighbor(...)
    I->>W: infect() sobre candidatos

    S->>D: apply(W)
    D->>W: getPeople()
    alt resuelve infeccion y fallece
        D->>W: removePerson(person)
    else resuelve infeccion y sobrevive
        D->>W: recover()
    end
```

Lectura del diagrama:

- `Simulation` no implementa reglas epidemiologicas; solo orquesta fases.
- Cada fase concentra su responsabilidad y delega detalles donde corresponde (por ejemplo, movimiento en `MovementPolicy`).
- `World` actua como fuente de verdad del estado dinamico (personas, posiciones, altas/bajas activas).

## 2. Arquitectura del proyecto

- `src/sim/world`
  - `Board`: geometria del tablero y vecindad.
  - `World`: estado dinamico (personas, posiciones, fallecidos).
  - `Person`: estado epidemiologico y transiciones.
  - `CellPosition`: objeto valor de coordenadas.
- `src/sim/simulation`
  - `Simulation`: orquestador del ciclo temporal.
  - `Main`: punto de entrada.
- `src/sim/simulation/policy`
  - `MovementPolicy`: contrato de movimiento.
  - `RandomMovementPolicy`: estrategia aleatoria.
- `src/sim/simulation/phases`
  - `MovementPhase`, `InfectionPhase`, `DiseaseProgressionPhase`.
- `src/sim/render`
  - `AbstractBoardRenderer`: implementacion comun de formato visual.
  - `Renderer`: contrato de salida.
  - `BoardRenderer`: render de terminal (con colores ANSI por defecto).
  - `FileBoardRenderer`: render a fichero de texto.
- `src/sim/config`
  - `JsonConfigLoader` (parseo con Jackson), `ProjectConfig`, `WorldConfig`, `SimulationConfig`, `RenderConfig`, `DiseaseConfig`.

## 3. Configuracion

La configuracion se define en `config.json` (raiz del proyecto). Ejemplo:

```json
{
  "disease": {
    "name": "COVID-19",
    "infectionProbability": 0.30,
    "recoveryTicks": 50,
    "mortalityProbability": 0.80
  },
  "world": {
    "boardWidth": 20,
    "boardHeight": 20,
    "population": 90,
    "initialInfectedCount": 1
  },
  "simulation": {
    "totalTicks": 60,
    "randomSeed": 42
  },
  "render": {
    "type": "TERMINAL",
    "outputPath": "salida_simulacion.txt"
  }
}
```

`render.type` soporta:

- `TERMINAL`: salida en consola con colores.
- `FILE`: salida textual al fichero definido en `outputPath`.

Nota: `render.outputPath` solo es obligatorio cuando `render.type` es `FILE`.

La ruta del archivo JSON se pasa como primer argumento (`args[0]`).

## 4. Como levantar el proyecto

### 4.1 Requisitos

- Tener `javac` y `java` disponibles en tu entorno (`PATH`).
- Tener disponibles las dependencias de Jackson en `lib/`:
  - `lib/jackson-annotations-2.18.2.jar`
  - `lib/jackson-core-2.18.2.jar`
  - `lib/jackson-databind-2.18.2.jar`

### 4.2 Ejecutar desde terminal (PowerShell, desde la raiz del proyecto)

```powershell
if (Test-Path out) { Remove-Item -Recurse -Force out }
New-Item -ItemType Directory -Path out | Out-Null
javac -cp "lib/*" -d out (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "out;lib/*" sim.simulation.Main config.json
```

### 4.3 Ejecutar con Maven (si `mvn` esta instalado)

```powershell
mvn -q -DskipTests compile
mvn -q exec:java -Dexec.mainClass="sim.simulation.Main" -Dexec.args="config.json"
```

### 4.4 Ejecutar con un JSON de configuracion alternativo

```powershell
java -cp "out;lib/*" sim.simulation.Main mi-config.json
```

### 4.5 Elegir renderer en `config.json`

- Terminal con colores:

```json
"render": {
  "type": "TERMINAL",
  "outputPath": "salida_simulacion.txt"
}
```

- Fichero:

```json
"render": {
  "type": "FILE",
  "outputPath": "salida_simulacion.txt"
}
```

### 4.6 Nota de visualizacion en Windows

Si usas PowerShell clasico (5.x), algunos glifos Unicode y colores ANSI pueden verse como `?`.
Para mejorar la visualizacion en consola:

```powershell
chcp 65001
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new()
```

## 5. Decisiones de diseño destacadas

- Separacion `Board` (geometria) / `World` (estado vivo).
- Posicion fuera de `Person` para preparar evolucion a enfoque ECS.
- Aleatoriedad controlada desde configuracion (`randomSeed`) para reproducibilidad.
- Fases especializadas por tick (movimiento, contagio, progresion).
