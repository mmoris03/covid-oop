# 05. Decisiones de diseño y patrones utilizados

## Diagramas relacionados

- [UML 01. Paquetes y componentes](uml/01_paquetes_y_componentes.md)
- [UML 02. Diagrama de clases principal](uml/02_diagrama_de_clases.md)
- [UML 03. Secuencia de un tick](uml/03_secuencia_de_tick.md)

## 1. Criterio general de diseño

La implementación actual prioriza claridad estructural y facilidad de extensión sobre sofisticación algorítmica. El objetivo no es construir un motor epidemiológico exhaustivo, sino una base compacta, razonablemente modular y defendible en un contexto académico.

## 2. Decisiones de diseño relevantes

### 2.1 Separación entre configuración y ejecución

La configuración del sistema se representa con `SimulationConfig`, `DiseaseConfig` y `WorldConfig`, mientras que el estado mutable de la ejecución reside en `World` y `Person`.

Justificación:

- hace explícita la diferencia entre parámetros y estado dinámico;
- facilita repetir experimentos con los mismos valores;
- permite validar la entrada antes de comenzar la simulación.

### 2.2 `Simulation` como raíz de composición

`Simulation` concentra la creación de dependencias: genera el `Random`, instancia el mundo, selecciona la política de movimiento y decide el renderer.

Justificación:

- evita dispersar la construcción de objetos por todo el proyecto;
- mantiene controlada la creación de componentes intercambiables;
- hace visible el grafo de dependencias principal.

### 2.3 `World` como agregado del dominio

El mundo agrupa tablero, población y consultas globales sobre ocupación, vecinos y conteos por estado.

Justificación:

- ofrece un único punto de acceso al estado global de la simulación;
- simplifica la implementación de las fases;
- reduce la exposición directa de colecciones internas.

### 2.4 `Board` como abstracción espacial

El tablero se modela mediante una interfaz independiente del estado epidemiológico. La implementación actual es `RectangularBoard`.

Justificación:

- aísla la geometría del resto del dominio;
- deja preparada la introducción de otros tipos de tablero;
- concentra en una sola pieza la lógica de vecindad y límites.

### 2.5 `Person` como entidad mutable con transiciones explícitas

La persona mantiene posición, estado e historial temporal de infección. Las transiciones se expresan mediante métodos del dominio (`infect`, `recover`, `die`, `moveTo`).

Justificación:

- encapsula las reglas básicas del ciclo de vida del agente;
- evita que otras clases manipulen directamente atributos internos;
- mantiene un modelo sencillo y fácil de seguir para un primer diseño orientado a objetos.

### 2.6 Aleatoriedad centralizada por semilla

Todas las decisiones estocásticas derivan de un único `Random` sembrado desde configuración.

Justificación:

- garantiza reproducibilidad;
- facilita la comparación entre ejecuciones;
- evita generadores ocultos dispersos por el código.

### 2.7 Descomposición del tick en fases

La dinámica por tick se divide en tres clases independientes: `MovementPhase`, `InfectionPhase` y `DiseaseProgressionPhase`.

Justificación:

- mejora la cohesión;
- hace visible la semántica temporal del simulador;
- simplifica la documentación y el razonamiento sobre causalidad.

### 2.8 Renderizado desacoplado del núcleo de simulación

La mayor parte de la lógica de presentación vive en `sim.render` y depende de la interfaz `Renderer`, aunque `Board.print(...)` todavía participa en la impresión final del tablero.

Justificación:

- separa dominio y salida observable;
- permite distinguir entre formato común y variaciones de color;
- evita mezclar reglas epidemiológicas con detalles de visualización.

## 3. Patrones de diseño identificables

### 3.1 Strategy

Se utiliza en `MovementPolicy` y `RandomMovementPolicy`.

Aplicación:

- la fase de movimiento depende de una abstracción;
- la política concreta puede cambiar sin modificar `MovementPhase`.

Valor arquitectónico:

- mejora extensibilidad;
- reduce acoplamiento entre orquestación y decisión local.

### 3.2 Template Method

Se observa en `AbstractRenderer`.

Aplicación:

- el algoritmo general de renderizado se mantiene estable;
- las subclases redefinen únicamente `writeLine(...)` y `useColors()`.

Valor arquitectónico:

- evita duplicación;
- establece un formato homogéneo de salida.

### 3.3 Simple Factory / Factory Method local

Aparece en varios puntos:

- `Simulation.createMovementPolicy(...)`
- `Simulation.createRenderer()`
- `World.createBoard(...)`

Aplicación:

- la clase cliente delega la creación de variantes concretas en un método local de fábrica.

Valor arquitectónico:

- centraliza decisiones de instanciación;
- hace más clara la evolución futura de variantes.

### 3.4 Value Object

`CellPosition` funciona como objeto valor.

Aplicación:

- representa coordenadas por valor, no por identidad mutable;
- es apto para usarse como clave en colecciones.

Valor arquitectónico:

- mejora corrección semántica;
- facilita operaciones de vecindad y ocupación.

### 3.5 Pipeline de fases

Aunque no sea un patrón GoF clásico, el proyecto utiliza un pipeline secuencial de transformaciones del estado del mundo.

Aplicación:

- `Simulation.tick()` aplica siempre el mismo encadenamiento de fases.

Valor arquitectónico:

- hace el flujo temporal explícito;
- simplifica pruebas de comportamiento y documentación.

## 4. Decisiones con impacto metodológico

Algunas decisiones no solo afectan al diseño, sino también a la interpretación científica del simulador.

### 4.1 Reproducibilidad frente a realismo extremo

El uso de un único generador pseudoaleatorio controlado desde arriba favorece reproducibilidad experimental, aunque también introduce dependencia fuerte del orden de llamadas aleatorias.

### 4.2 Simplicidad semántica frente a sincronización estricta

La infección y el movimiento se aplican de forma secuencial sobre el estado vivo del sistema. Esto simplifica la implementación, pero implica que el modelo no es totalmente síncrono.

### 4.3 Cohesión del agente frente a preparación para ECS

Mantener la posición dentro de `Person` hace el modelo OO más directo. Sin embargo, una futura migración a un enfoque orientado a datos exigiría probablemente separar componente espacial y componente clínico.

## 5. Valor de estas decisiones para un TFG

Las decisiones anteriores permiten defender el proyecto con vocabulario técnico sólido:

- modularidad;
- cohesión y acoplamiento;
- encapsulación;
- extensibilidad controlada;
- reproducibilidad;
- separación entre configuración, dominio y presentación.

En un trabajo académico, esto es especialmente importante porque permite justificar no solo qué hace el simulador, sino por qué está organizado de esa manera.
