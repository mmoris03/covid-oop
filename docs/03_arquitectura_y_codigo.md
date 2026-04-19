# 03. Arquitectura y explicación del código

## Diagramas relacionados

- [UML 01. Paquetes y componentes](uml/01_paquetes_y_componentes.md)
- [UML 02. Diagrama de clases principal](uml/02_diagrama_de_clases.md)

## 1. Organización por paquetes

La implementación se estructura en seis paquetes principales:

| Paquete | Responsabilidad principal |
| --- | --- |
| `sim` | Punto de entrada |
| `sim.config` | Configuración tipada y carga desde propiedades |
| `sim.simulation` | Orquestación global del ciclo temporal |
| `sim.simulation.phases` | Reglas de negocio por fase |
| `sim.render` | Formateo y salida textual |
| `sim.world` | Estado del mundo y modelo espacial |
| `sim.world.board`, `sim.world.person`, `sim.world.policy` | Subdominios especializados |
| `sim.util` | Validación de argumentos |

Esta separación es coherente con una arquitectura simple orientada al dominio: primero se carga la configuración, después se compone la simulación y finalmente se ejecuta el dominio sobre el mundo.

## 2. Punto de entrada y composición

### 2.1 `sim.Main`

`Main` es deliberadamente pequeño. Su responsabilidad consiste en:

1. leer `args[0]` como ruta al fichero de configuración;
2. cargar `SimulationConfig`;
3. crear `Simulation`;
4. invocar `run()`.

No hay validación explícita de argumentos de línea de comandos. Si no se pasa una ruta, la JVM lanzará una excepción por acceso a `args[0]`.

### 2.2 `sim.simulation.Simulation`

`Simulation` actúa como raíz de composición del sistema:

- recibe `SimulationConfig`;
- crea el generador aleatorio compartido;
- instancia `World`;
- construye la política de movimiento y las tres fases;
- selecciona el renderer;
- ejecuta el bucle temporal.

Desde el punto de vista arquitectónico, `Simulation` concentra el ensamblaje de dependencias, mientras que las reglas concretas quedan encapsuladas en otros tipos.

## 3. Capa de configuración

### 3.1 `PropertiesConfigLoader`

`PropertiesConfigLoader` es un cargador estático con dos funciones:

- leer el fichero de propiedades;
- transformar texto en una configuración tipada y validada.

La clase ofrece métodos auxiliares `requireText`, `requireInt`, `requireDouble` y `requireLong`, lo que reduce duplicación y hace visibles los contratos de entrada.

### 3.2 `SimulationConfig`

`SimulationConfig` es un `record`, por lo que su identidad es puramente de datos. Agrupa:

- `totalTicks`
- `randomSeed`
- `movementPolicy`
- `DiseaseConfig`
- `WorldConfig`

En su constructor canónico valida invariantes y normaliza `movementPolicy` a minúsculas.

### 3.3 `DiseaseConfig`

Encapsula los parámetros epidemiológicos:

- nombre de la enfermedad;
- probabilidad base de contagio;
- ticks de recuperación;
- probabilidad de mortalidad.

Su constructor valida rangos y evita valores no significativos.

### 3.4 `WorldConfig`

Modela la configuración espacial y demográfica:

- forma del tablero (`SQUARE` o `RECTANGLE`);
- argumentos geométricos;
- tamaño de población;
- número inicial de infectados.

Esta clase contiene además el parser del pequeño DSL `world.boardDimensions`, por ejemplo `square[10]` o `rectangle[20, 15]`.

## 4. Núcleo del dominio

### 4.1 `World`

`World` es la clase más importante del dominio. Mantiene:

- el tablero (`Board`);
- el tamaño total de la población;
- la colección de personas.

Sus responsabilidades son:

- inicializar el escenario;
- exponer consultas sobre población y estados;
- calcular ocupación y vecindad infectada;
- delegar el movimiento de agentes.

`World` no crea nuevas personas durante la ejecución. El universo de agentes queda fijado al inicio.

### 4.2 `Person`

`Person` es una entidad mutable que conserva tres piezas de estado:

- `PersonState state`
- `CellPosition position`
- `int infectionTime`

La clase encapsula las transiciones válidas:

- `infect()`
- `advanceInfectionTime()`
- `recover()`
- `die()`
- `moveTo(...)`

El hecho de que `Person` almacene su posición simplifica el modelo actual y hace directa la operación de movimiento. A cambio, la entidad combina estado espacial y estado epidemiológico.

### 4.3 `PersonState`

`PersonState` es un `enum` con información de presentación además de estado lógico:

- símbolo;
- texto visible;
- color ANSI.

Esto permite que el renderer reutilice un mismo origen de verdad para símbolos y colores.

### 4.4 `CellPosition`

`CellPosition` es un objeto valor definido por `row` y `col`. Sobrescribe `equals` y `hashCode`, lo que permite usarlo de forma segura en:

- `Set<CellPosition>`
- `Map<CellPosition, String>`

### 4.5 `Board` y `RectangularBoard`

`Board` es una abstracción espacial. Define operaciones para:

- describir el tablero;
- calcular su capacidad;
- obtener todas las celdas;
- calcular adyacencias;
- obtener posiciones disponibles para movimiento;
- imprimir el tablero.

`RectangularBoard` implementa esa abstracción para una rejilla rectangular. Su lógica espacial incluye:

- generación de celdas;
- comprobación de límites;
- vecindad de Moore;
- recorrido fila a fila para imprimir.

## 5. Fases de simulación

Las fases constituyen el núcleo del comportamiento dinámico.

### 5.1 `MovementPhase`

Depende de:

- `MovementPolicy`
- `Random`

Su única responsabilidad es recorrer a la población viva en orden aleatorio y solicitar a `World` que mueva a cada persona.

### 5.2 `InfectionPhase`

Depende de:

- `DiseaseConfig`
- `Random`

Se limita a:

- consultar vecindad infectada;
- calcular probabilidad efectiva;
- mutar el estado de los susceptibles que resultan infectados.

### 5.3 `DiseaseProgressionPhase`

Depende de:

- `DiseaseConfig`
- `Random`

Su trabajo consiste en:

- incrementar temporizadores de infección;
- decidir si la infección continúa;
- resolver muerte o recuperación.

## 6. Políticas y variabilidad

### 6.1 `MovementPolicy`

`MovementPolicy` es una interfaz con un único método:

```java
CellPosition chooseNextPosition(Person person, World world);
```

La abstracción permite desacoplar la fase de movimiento de una estrategia concreta.

### 6.2 `RandomMovementPolicy`

Es la única implementación actual. Calcula un destino aleatorio uniforme entre las celdas vecinas libres. Si no existen candidatas, devuelve la posición actual.

La elección de política se realiza en `Simulation.createMovementPolicy(...)` mediante un `switch`. Por ahora solo existe el caso `random`.

## 7. Capa de renderizado

### 7.1 `Renderer`

`Renderer` define dos puntos de extensión:

- `renderHeader(...)`
- `render(...)`

### 7.2 `AbstractRenderer`

Centraliza casi todo el trabajo de formateo:

- cabecera descriptiva;
- leyenda;
- histograma SIRD;
- asignación de glifos a las celdas ocupadas.

La clase deja dos huecos abstractos:

- `writeLine(String line)`
- `useColors()`

### 7.3 `TtyRenderer` y `FileRenderer`

Ambas subclases heredan el formato común y solo alteran dos decisiones:

- si se usan colores ANSI;
- cómo se escribe cada línea.

En la implementación actual, las dos escriben en `System.out`. La diferencia práctica es que `TtyRenderer` activa color y `FileRenderer` lo desactiva.

## 8. Utilidades

`ArgumentChecks` concentra las guardas defensivas usadas a lo largo del proyecto. No contiene lógica del dominio, pero sí ayuda a expresar precondiciones de forma uniforme.

## 9. Invariantes y responsabilidades cruzadas

La arquitectura actual mantiene varias invariantes relevantes:

- `World` no admite población inicial mayor que la capacidad del tablero.
- `WorldConfig` impide que `initialInfectedCount` supere la población.
- `DiseaseConfig` restringe probabilidades al intervalo `[0, 1]`.
- `SimulationConfig` impide ticks negativos y políticas vacías.
- `RectangularBoard` solo admite dimensiones positivas.

También hay decisiones de reparto de responsabilidad importantes:

- la geometría del espacio vive en `Board`;
- el estado agregado de la simulación vive en `World`;
- las transiciones individuales viven en `Person`;
- la temporalidad vive en `Simulation` y sus fases;
- la presentación vive en `render`, aunque `Board.print(...)` participa en el renderizado final del tablero.
