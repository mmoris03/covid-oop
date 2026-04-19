# 02. Funcionamiento detallado del simulador

## Diagramas relacionados

- [UML 03. Secuencia de un tick](uml/03_secuencia_de_tick.md)
- [UML 04. Máquina de estados epidemiológica](uml/04_maquina_de_estados_persona.md)

## 1. Fase de inicialización

La simulación empieza antes del primer tick visible. En el constructor de `Simulation` se realizan cuatro operaciones fundamentales:

1. Se extraen `WorldConfig` y `DiseaseConfig` desde `SimulationConfig`.
2. Se crea un único objeto `Random` a partir de `simulation.randomSeed`.
3. Se instancia `World`, que a su vez crea el tablero y coloca a la población.
4. Se construyen las fases (`MovementPhase`, `InfectionPhase`, `DiseaseProgressionPhase`) y el renderer.

### 1.1 Construcción del tablero

`World` delega en `createBoard(...)` la construcción del espacio:

- `square[n]` se implementa internamente como `RectangularBoard(n, n)`;
- `rectangle[w, h]` se implementa como `RectangularBoard(w, h)`.

No existe una clase `SquareBoard`; el cuadrado es un caso particular del tablero rectangular.

### 1.2 Distribución inicial de la población

La inicialización espacial sigue estos pasos:

1. Se obtienen todas las celdas del tablero.
2. Se barajan con el mismo generador aleatorio global.
3. Se toma una celda distinta para cada persona.
4. Las primeras `initialInfectedCount` personas se crean como `INFECTED`; el resto, como `SUSCEPTIBLE`.

Esto garantiza dos propiedades:

- no hay colisiones en el estado inicial;
- la infección inicial queda distribuida aleatoriamente en el espacio.

## 2. Estructura temporal de la simulación

La simulación imprime primero el estado inicial y solo después entra en el bucle principal:

1. `renderer.renderHeader(...)`
2. `renderer.render(world, 0)`
3. Repetición para `tick = 1 .. totalTicks`:
   - `movementPhase.apply(world)`
   - `infectionPhase.apply(world)`
   - `diseaseProgressionPhase.apply(world)`
   - `renderer.render(world, tick)`

Dos consecuencias importantes de este diseño son:

- `Tick 0` representa el estado previo a cualquier transformación dinámica.
- El movimiento siempre afecta al contagio del mismo tick, porque la fase de infección observa las posiciones ya actualizadas.

## 3. Fase de movimiento

### 3.1 Objetivo

La fase de movimiento recalcula la posición de cada agente vivo.

### 3.2 Algoritmo real implementado

`MovementPhase.apply(world)` ejecuta el siguiente procedimiento:

1. Obtiene `world.getPeopleOnBoard()`, es decir, la lista de personas no fallecidas.
2. Baraja el orden de esa lista con `Collections.shuffle(...)`.
3. Recorre secuencialmente la lista resultante.
4. Para cada persona, llama a `world.move(person, movementPolicy)`.

`world.move(...)` delega en la política de movimiento y, a continuación, actualiza la posición del agente.

### 3.3 Cómo se eligen las celdas candidatas

La política activa es `RandomMovementPolicy`. Para cada agente:

1. Pide al mundo las posiciones disponibles con `world.getAvailablePositions(person)`.
2. `World` calcula el conjunto de celdas ocupadas en ese instante.
3. `Board.getAvailablePositions(...)` devuelve las celdas vecinas libres en la vecindad de Moore.
4. Si no hay ninguna candidata, la política devuelve la posición actual.
5. Si existe al menos una candidata, selecciona una de forma uniforme.

### 3.4 Semántica espacial derivada

La implementación actual tiene varias implicaciones importantes:

- el movimiento es secuencial, no simultáneo;
- el resultado depende del orden aleatorio de iteración de cada tick;
- un agente no puede intercambiar su celda con otro en el mismo tick, porque las celdas ya ocupadas se consideran bloqueadas;
- si existe al menos una celda vecina libre, el agente se desplazará a una de ellas;
- permanecer inmóvil solo es posible cuando todas las celdas adyacentes están ocupadas o fuera del tablero.

En otras palabras, el movimiento actual modela una población que intenta desplazarse siempre que dispone de una salida local.

## 4. Fase de infección

### 4.1 Objetivo

La fase de infección decide qué agentes susceptibles pasan a estado `INFECTED`.

### 4.2 Cálculo de la presión de contagio

Para cada persona susceptible:

1. Se cuenta cuántos vecinos infectados tiene en su vecindad de Moore.
2. Si el número de vecinos infectados es cero, no se realiza ningún ensayo probabilístico.
3. Si existen `k` vecinos infectados, se usa la aproximación de exposiciones independientes:

```text
p_efectiva = 1 - (1 - p_base)^k
```

donde `p_base` es `disease.infectionProbability`.

Este planteamiento incrementa la probabilidad de contagio a medida que aumenta el número de fuentes infecciosas cercanas.

### 4.3 Semántica temporal exacta

La implementación aplica la infección de forma inmediata:

- cuando un susceptible se contagia, `person.infect()` se ejecuta en ese mismo instante;
- el siguiente susceptible evaluado ya puede considerar a ese nuevo infectado como vecino contagioso;
- por tanto, la fase no es síncrona, sino secuencial e in-place.

Esta es una propiedad importante del código actual. Significa que dentro de un mismo tick pueden producirse cascadas de contagio dependientes del orden de iteración de la lista de susceptibles.

### 4.4 Consecuencia experimental

El comportamiento epidemiológico queda determinado por dos fuentes de orden:

- la disposición espacial producida por el movimiento;
- el orden interno de la lista de personas en `World`, que afecta a la propagación durante la propia fase de infección.

La simulación sigue siendo reproducible con una semilla fija, pero su semántica no equivale a una actualización totalmente simultánea.

## 5. Fase de progresión clínica

### 5.1 Objetivo

La fase de progresión clínica decide si una infección continúa, termina en recuperación o termina en muerte.

### 5.2 Algoritmo

Para cada persona infectada:

1. Se incrementa `infectionTime`.
2. Se comprueba si el tiempo ha superado `recoveryTicks`.
3. Si todavía no lo ha superado, la persona continúa infectada.
4. Si lo ha superado, se realiza un ensayo Bernoulli con `mortalityProbability`.
5. Si el ensayo tiene éxito, la persona muere; en caso contrario, se recupera.

### 5.3 Detalle temporal relevante

El criterio de resolución no es `infectionTime >= recoveryTicks`, sino:

```text
infectionTime > recoveryTicks
```

Esto implica que:

- una persona recién infectada empieza a contar tiempo en la misma iteración en que se contagia, porque la progresión ocurre después del contagio;
- con `recoveryTicks = 50`, el desenlace clínico aparece a partir del tick 51 desde la infección, no en el tick 50;
- si `recoveryTicks = 0`, una infección podría resolverse en el mismo tick en que se produjo.

### 5.4 Efecto de la muerte en el mundo

Cuando una persona muere:

- su estado pasa a `DEAD`;
- su posición se establece a `null`;
- desaparece del tablero y deja de bloquear celdas;
- sigue contando en el histograma global, porque `World` conserva todas las personas creadas.

## 6. Renderizado y salida observable

La salida se genera en dos niveles:

- `AbstractRenderer` construye la cabecera, la leyenda y el histograma SIRD;
- `Board.print(...)` recorre la rejilla e imprime cada fila.

Cada tick muestra:

1. número de tick;
2. leyenda de estados;
3. histograma SIRD;
4. representación del tablero.

Las celdas vacías se muestran con `.`. Las ocupadas se representan con el símbolo asociado al estado del agente:

- `S`
- `I`
- `R`
- `D`

`TtyRenderer` añade secuencias ANSI para colorear la salida cuando `System.console() != null`. `FileRenderer` desactiva los colores, pero actualmente también escribe en salida estándar.

## 7. Reproducibilidad

La reproducibilidad descansa en un único generador aleatorio compartido. Ese generador interviene en:

- la colocación inicial de la población;
- el orden de movimiento de cada tick;
- la elección de destinos;
- los ensayos de contagio;
- los ensayos de mortalidad.

Por ello, dos ejecuciones con la misma semilla y el mismo código fuente producen la misma secuencia de eventos observables.
