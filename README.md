# covid-oop

Simulador SIR orientado a objetos en Java, con agentes que se desplazan en una rejilla 2D discreta. Este documento resume la logica de simulacion y evalua el diseno actual desde una perspectiva OO.

## 1. Logica de simulacion

### Modelo epidemiologico

Cada `Person` pertenece a uno de tres estados:

- `SUSCEPTIBLE`
- `INFECTED`
- `RECOVERED`

La proximidad se define como vecindad de Moore (8 celdas colindantes: ortogonal + diagonal).

### Flujo temporal

La clase `src/app/Simulation.java` ejecuta ticks discretos. En cada tick aplica este pipeline:

1. `MovementService.moveAll(board)`
2. `InfectionService.apply(board)`
3. `DiseaseProgressionService.apply(board)`

Este orden garantiza coherencia causal: primero cambia la posicion, despues se evalua contagio y finalmente progresa la enfermedad.

```mermaid
flowchart LR
  A[Simulation.tick] --> B[MovementService]
  B --> C[InfectionService]
  C --> D[DiseaseProgressionService]
```

## 2. Arquitectura actual

### Dominio

- `src/domain/Board.java`: agregado principal. Contiene dimensiones, poblacion e inicializacion de personas en celdas unicas.
- `src/domain/Person.java`: entidad con estado de salud, posicion y contador de infeccion.
- `src/domain/CellPosition.java`: objeto valor inmutable (`row`, `col`) con igualdad por valor.

### Servicios y politicas

- `src/policies/MovementPolicy.java`: contrato para seleccionar la siguiente celda.
- `src/policies/RandomMovementPolicy.java`: estrategia aleatoria sobre celdas libres (incluye permanencia).
- `src/services/MovementService.java`: aplica la politica a toda la poblacion y evita colisiones con un conjunto de ocupacion.
- `src/services/InfectionService.java`: calcula contagios por vecindad y probabilidad.
- `src/services/DiseaseProgressionService.java`: actualiza la evolucion temporal de personas infectadas.

### Aplicacion y presentacion

- `src/app/Simulation.java`: orquestador de dependencias y ciclo de ejecucion.
- `src/app/Simulation.java` (Builder): concentra la configuracion y crea `Board` + servicios.
- `src/app/Main.java`: punto de entrada minimo (configura con Builder y ejecuta).
- `src/ui/Renderer.java` y `src/ui/BoardRenderer.java`: abstraccion de salida y renderizado concreto en consola.

## 3. Decisiones de diseno

Esta seccion justifica las decisiones mas relevantes de la solucion, sin depender de documentacion externa.

### 3.1 Arquitectura y responsabilidades

- **Separacion por capas**: dominio (`domain`), logica de aplicacion (`services`, `policies`, `app`) y presentacion (`ui`).
- **Orquestacion explicita**: `Simulation` coordina el ciclo por ticks, evitando mezclar reglas de negocio con entrada/salida.
- **Agregado principal**: `Board` concentra el estado espacial y la poblacion, lo que simplifica invariantes de consistencia (limites, capacidad, celdas adyacentes).

### 3.2 Patrones de diseno aplicados

- **Builder** (`Simulation.Builder`): permite configuracion fluida con valores por defecto, validacion temprana y creacion coherente de dependencias en `build()`.
- **Strategy** (`MovementPolicy`): encapsula el algoritmo de movimiento y facilita incorporar nuevas politicas sin modificar `MovementService`.
- **Objeto valor** (`CellPosition`): modela coordenadas inmutables con igualdad por valor, mejorando claridad semantica y seguridad en colecciones.

### 3.3 Justificacion OO (SOLID)

- **SRP**: cada clase tiene una responsabilidad dominante (mover, contagiar, progresar enfermedad, renderizar).
- **OCP**: el sistema se extiende por nuevas politicas o renderizadores sin tocar la orquestacion principal.
- **DIP**: `Simulation` y `MovementService` dependen de abstracciones (`Renderer`, `MovementPolicy`).
- **ISP/LSP**: interfaces pequenas y sustitucion transparente de implementaciones concretas.


