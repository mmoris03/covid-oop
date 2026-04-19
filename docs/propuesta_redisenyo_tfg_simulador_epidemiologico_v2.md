# Propuesta de rediseño y ampliación para el TFG: simulador epidemiológico basado en agentes


## 1. Objetivo del documento

Este documento propone una hoja de ruta para reconducir y ampliar el proyecto `covid-oop` de forma que:

1. el diseño quede más limpio y defendible en la memoria,
2. la comparación entre implementación OO e implementación FP sea rigurosa,
3. las ampliaciones elegidas no sean “cosas por meter”, sino decisiones con valor arquitectónico, valor explicativo y valor visual para una presentación oral de unos 30 minutos.

La idea central no es hacer un simulador cerrado y ad hoc de COVID, sino construir una base suficientemente general para un **motor de simulación epidemiológica basada en agentes**, donde COVID sea una configuración concreta.

---

## 2. Análisis actual del proyecto

### 2.1. Lo que ya está bien

El proyecto actual tiene varias cosas positivas:

- El tick principal está claro:
  1. movimiento,
  2. contagio,
  3. progresión de la enfermedad.

- La lógica está razonablemente separada y no está toda metida en `Main`.

- `MovementPolicy` introduce un punto claro de variación.

- El `Builder` de `Simulation` evita que la configuración quede desperdigada.

- `CellPosition` apunta en la buena dirección como objeto valor.

En conjunto, el proyecto es una base razonable para un TFG, pero todavía está más cerca de un prototipo ordenado que de una arquitectura madura.

### 2.2. Problemas principales detectados

#### A. La documentación no coincide con el código real

Este es el problema más importante.

La documentación larga describe clases, relaciones y decisiones que no se corresponden exactamente con la implementación actual. Eso debilita la credibilidad técnica del trabajo, porque da la impresión de que el proyecto documenta un diseño ideal o una versión antigua, no el sistema real.

Para un TFG, esto hay que corregirlo cuanto antes: la memoria debe describir lo que de verdad existe.

#### B. La separación por carpetas actual no es especialmente convincente

La separación `domain`, `services`, `policies`, `app`, `ui` funciona, pero recuerda mucho a una estructura de aplicación empresarial o de webapp por capas. No es necesariamente incorrecta, pero tampoco parece la más natural para este tipo de simulación.

Para este dominio, una estructura más expresiva podría ser algo del estilo:

- `world`: todo lo que representa el mundo de la simulación,
- `simulation`: todo lo relativo a ticks, reglas, configuración y orquestación,
- `render` o `ui`: salida y visualización.

Eso hace que la organización del código hable más del problema real y menos de una clasificación genérica por “capas”.

#### C. `Board` concentra demasiadas responsabilidades

Ahora mismo `Board` hace demasiadas cosas a la vez:

- representa el tablero,
- contiene personas,
- valida capacidad,
- inicializa el estado inicial.

Eso mezcla al menos tres conceptos distintos:

1. la geometría o materialización del mundo en un tablero,
2. el contenido del mundo,
3. la construcción del estado inicial.

Una propuesta mejor sería separar:

- **`Board`**: la materialización del mundo en una rejilla/tablero,
- **`World` o `Environment`**: el entorno completo, con personas, muros y otros elementos,
- **un inicializador/factory**: la lógica que crea el estado inicial.

Esto además prepara mejor el salto posterior a FP/ECS.

#### D. Encapsulamiento débil

`Board.getPeople()` expone la lista mutable interna. Eso significa que el dominio no protege bien sus invariantes y confía demasiado en que otros módulos no rompan nada.

En un TFG conviene poder decir algo más fuerte: que el sistema no solo está “ordenado”, sino que está diseñado para evitar estados inconsistentes.

#### E. La aleatoriedad está mal ubicada

Este es uno de los problemas más importantes de cara a la comparación OO vs FP.

Ahora mismo el azar nace en lo más profundo del sistema, dentro de clases como `InfectionService` y `RandomMovementPolicy`. Eso trae varios problemas:

- no se puede fijar una semilla desde fuera,
- no se puede repetir exactamente una ejecución,
- no se pueden comparar de forma justa dos implementaciones distintas,
- y se complica muchísimo hacer tests de regresión fiables.

En una simulación que se quiere comparar entre paradigmas, la regla debe ser esta:

> toda fuente de aleatoriedad debe estar controlada desde arriba y ser reproducible.

#### F. `Person` quizá está cargando con más de lo que debería

Ahora mismo `Person` no solo representa a un individuo, sino que también incorpora posición y movimiento mediante `moveTo`.

Eso merece revisarse. Conceptualmente, hay dos opciones razonables:

- **opción 1**: la posición forma parte natural de la persona y `Person` la mantiene;
- **opción 2**: la persona representa solo el agente y la localización vive fuera, en el estado del mundo.

Para una futura traducción a FP/ECS, la segunda opción es muy atractiva: separar el “quién es” del “dónde está”. No es obligatorio hacerlo ya en OO, pero sí merece pensarse porque afecta mucho al diseño final.

#### G. Falta infraestructura de calidad experimental

No se ve una base clara de:

- tests automáticos,
- salida de métricas reproducibles,
- semillas registradas,
- experimentos repetibles.

Eso no invalida el proyecto, pero sí limita mucho su valor como TFG comparativo.

### 2.3. Diagnóstico resumido

La situación actual puede resumirse así:

- **Código**: suficiente como base de partida.
- **Diseño**: razonable, pero todavía simple.
- **Documentación**: escrita con intención, pero desalineada con la implementación.
- **Preparación para comparación OO vs FP**: todavía insuficiente.

---

## 3. Cambios que conviene hacer antes de añadir más funcionalidad

Antes de ampliar el sistema, conviene sanear la base.

### 3.1. Alinear documentación y código

Esto va primero.

Acciones recomendadas:

- rehacer la documentación larga,
- hacer que diagramas y memoria describan exactamente el sistema real,
- eliminar conceptos que ya no existan,
- evitar “vender” un diseño más sofisticado del que realmente hay.

### 3.2. Reorganizar el modelo del mundo

La propuesta aquí es separar con más claridad los conceptos.

Una organización razonable sería:

- **`world`**
  - `World` / `Environment`
  - `Board`
  - `Wall`
  - `Person`
  - otros elementos del entorno

- **`simulation`**
  - `Simulation`
  - `SimulationConfig`
  - `DiseaseConfig`
  - políticas y reglas de tick
  - generador aleatorio controlado

- **`ui` / `render`**
  - renderizado de consola
  - exportación de métricas
  - posibles salidas futuras

La idea importante es esta:

- `Board` no debería ser “el mundo entero”,
- `Board` debería ser la representación tabular/espacial,
- el mundo real de la simulación puede contener más cosas que una simple rejilla de personas.

### 3.3. Sacar la inicialización fuera de `Board`

`Board` no debería fabricar personas.

Eso debería vivir en una pieza separada, por ejemplo:

- `WorldFactory`,
- `SimulationInitializer`,
- `InitialPlacementStrategy`.

Beneficios:

- `Board` queda más limpio,
- el arranque se vuelve sustituible,
- se facilita testear y cambiar escenarios,
- el modelo se acerca más a algo trasladable a FP/ECS.

### 3.4. Separar claramente configuración y estado

Conviene distinguir tres cosas:

#### A. Configuración de simulación

Por ejemplo:

- ancho,
- alto,
- número de ticks,
- semilla aleatoria,
- mapa,
- número inicial de agentes,
- reglas generales del escenario.

#### B. Configuración de enfermedad

Por ejemplo:

- probabilidad de contagio,
- letalidad,
- ticks de recuperación,
- tipo de transmisión,
- duración de incubación,
- duración de inmunidad,
- etc.

#### C. Estado de ejecución

Por ejemplo:

- agentes actuales,
- posiciones,
- estado epidemiológico,
- temporizadores,
- contaminación ambiental,
- métricas acumuladas.

Esto mejora mucho la claridad del sistema y además prepara el salto a la versión funcional.

### 3.5. Centralizar y exponer la semilla aleatoria

La simulación debe aceptar una semilla desde fuera y registrarla.

Regla práctica:

- no hacer `new Random()` dentro de servicios profundos,
- no esconder el azar en las políticas,
- no depender de fuentes aleatorias implícitas.

Todo lo aleatorio debe depender de una semilla conocida.

### 3.6. Endurecer el encapsulamiento

Conviene dejar de exponer estructuras internas mutables si no es imprescindible.

Eso significa:

- devolver vistas inmutables,
- encapsular mejor las colecciones,
- expresar las mutaciones mediante operaciones de dominio o reglas controladas.

### 3.7. Mejorar la salida de métricas por tick

Antes de crecer, conviene tener una salida estructurada clara.

Métricas mínimas:

- susceptibles,
- infectados,
- recuperados,
- muertos, si se añade ese estado,
- nuevas infecciones por tick,
- y cualquier otra métrica que luego interese comparar.

Esto ayudará tanto en la memoria como en la defensa.

### 3.8. Hacer cram tests antes de implementar la versión FP

Este paso debe ir **antes** de la implementación funcional.

El motivo es muy importante: si primero haces la versión FP sin fijar claramente el comportamiento observable de la versión OO, luego no sabrás si una diferencia viene de un bug, de un cambio de diseño o de que simplemente las ejecuciones no son equivalentes.

Los **cram tests** sirven para fijar ejemplos de ejecución completos y observables desde fuera, típicamente a nivel de línea de comandos y salida textual.

En este proyecto pueden servir para comprobar cosas como:

- que una semilla concreta produce siempre el mismo comportamiento,
- que la salida de métricas por tick tiene el formato esperado,
- que ciertos escenarios mínimos se comportan como se espera,
- que una implementación futura en FP reproduce exactamente la misma semántica observable.

La secuencia correcta de trabajo sería:

1. arreglar el diseño base,
2. introducir reproducibilidad,
3. fijar comportamiento mediante cram tests,
4. solo entonces construir la versión FP.

---

## 4. Cómo explicar e implementar ECS en Clojure de forma muy simple

Este apartado debe servir para un alumno que no sabe nada de ECS.

### 4.1. Idea intuitiva

Piensa en un videojuego o en una simulación con muchas “cosas”:

- personas,
- muros,
- zonas,
- focos de infección,
- etc.

La forma tradicional orientada a objetos sería pensar:

- “tengo una clase `Person`”,
- “tengo una clase `Wall`”,
- “cada objeto guarda sus datos y tiene sus métodos”.

ECS propone otra forma de pensar mucho más simple:

- una **entidad** es solo un identificador,
- un **componente** es una colección de datos,
- un **sistema** es una regla que mira ciertos datos y actualiza el mundo.

### 4.2. Intuición de ECS

Una forma clásica de modelar una simulación es pensar en términos de objetos “grandes”:

* una `Person` que tiene posición, estado de salud, temporizadores, reglas de movimiento, etc.;
* un `Wall`;
* una `Room`;
* y así sucesivamente.

ECS propone descomponer ese diseño en tres piezas mucho más simples y uniformes:

* **entidades**: identificadores de cosas que existen en el mundo;
* **componentes**: datos asociados a esas entidades;
* **sistemas**: reglas que recorren el mundo y procesan entidades que tienen ciertos componentes.

La idea importante es que una entidad, por sí sola, **no es un objeto rico ni una clase con comportamiento**. Es solo una identidad dentro del mundo.
Lo que determina qué “es” esa entidad en la práctica son los componentes que tiene asociados.

Por ejemplo:

* una entidad que tenga `Position` y `Health` puede representar a una persona;
* una entidad que tenga `Position` y `Wall` puede representar un muro;
* una entidad que tenga `Room` y `Ventilation` puede representar una zona del mapa.

El comportamiento no vive dentro de esas entidades, sino en los sistemas. Por ejemplo:

* el sistema de movimiento procesa entidades que tienen posición y capacidad de movimiento;
* el sistema de contagio procesa entidades que tienen posición y estado epidemiológico;
* el sistema de progresión clínica procesa entidades que tienen estado de salud y temporizadores.

La ventaja de este enfoque es que separa con claridad:

* **qué cosas existen** en la simulación,
* **qué datos tiene cada una**,
* y **qué reglas se aplican sobre esos datos**.

En otras palabras, en vez de modelar el mundo como una colección de objetos complejos con mucha lógica interna, ECS lo modela como:

1. un conjunto de identidades,
2. un conjunto de datos asociados a ellas,
3. y una tubería de sistemas que transforman ese estado paso a paso.

Para una simulación como esta, eso encaja especialmente bien porque el propio dominio ya está organizado como una secuencia de fases:

1. mover,
2. contagiar,
3. progresar la enfermedad.

ECS simplemente lleva esa idea hasta sus últimas consecuencias y la convierte en una arquitectura uniforme y muy adecuada para simulación.

### 4.3. Traducido al simulador epidemiológico

Llevado a este proyecto, la idea sería dejar de pensar en términos de “objetos que saben hacer cosas” y pasar a pensar en términos de **estado del mundo + reglas de transformación**.

En la versión OO es natural imaginar algo como esto:

- una `Person` con posición, estado epidemiológico y temporizadores;
- un `Board` que representa el espacio;
- varios servicios que implementan movimiento, contagio y progresión.

En una versión ECS, en cambio, conviene descomponer esa misma información de forma más uniforme.

#### Entidades

Las entidades serían las “cosas” que existen dentro de la simulación y que tienen identidad propia. Por ejemplo:

- personas,
- muros,
- zonas del mapa,
- focos de contaminación ambiental, si se añaden más adelante.

Una entidad no necesita ser una clase rica. Basta con que tenga un identificador único dentro del mundo.

#### Componentes

Los componentes serían los datos asociados a esas entidades. Por ejemplo:

- `Position`: fila y columna en el mapa,
- `Health`: estado epidemiológico (`SUSCEPTIBLE`, `INFECTED`, `RECOVERED`, `DEAD`, etc.),
- `InfectionTimer`: cuántos ticks lleva infectado,
- `Mobility`: qué reglas de movimiento se le aplican,
- `Wall`: marca que una entidad representa un obstáculo,
- `VentilationZone`: información sobre ventilación de una zona,
- `MortalityRisk`: riesgo de morir, si se introduce heterogeneidad.

Lo importante aquí es que los componentes son **datos**, no comportamiento.

#### Sistemas

Los sistemas serían las reglas del tick. Cada sistema recorre el estado del mundo y procesa solo las entidades que tengan los componentes necesarios.

Por ejemplo:

- el **sistema de movimiento** procesa entidades con `Position` y `Mobility`,
- el **sistema de contagio** procesa entidades con `Position` y `Health`,
- el **sistema de progresión clínica** procesa entidades con `Health` e `InfectionTimer`,
- el **sistema de métricas** recorre las entidades con estado epidemiológico y resume resultados.

#### Qué cambia con respecto a OO

La diferencia clave es esta:

- en OO, parte de la lógica suele estar repartida entre objetos y servicios;
- en ECS, el mundo se modela como datos explícitos y las reglas viven en sistemas separados.

Eso hace que la simulación se parezca más a una tubería de transformaciones sobre un estado global bien definido.

#### Aplicado al tick de esta simulación

El tick, que en el proyecto actual ya tiene una estructura bastante clara, en ECS se expresaría de forma muy natural como una secuencia de sistemas:

1. mover entidades que pueden moverse,
2. calcular exposición o contagio,
3. actualizar progresión de la enfermedad,
4. registrar métricas,
5. avanzar al siguiente tick.

La idea no es cambiar la semántica del simulador, sino cambiar la manera de representarla.

#### Por qué esta traducción es especialmente buena para este TFG

Porque permite que las dos versiones, OO y FP, se comparen sobre la misma base conceptual:

- mismo mapa,
- misma configuración,
- misma semilla,
- mismo orden de fases,
- mismas reglas epidemiológicas,
- mismas métricas de salida.

Así, lo que cambia entre implementaciones no es “qué hace el simulador”, sino **cómo está modelado internamente**.

### 4.4. Qué sería cada cosa en este TFG

#### Entidades

Cosas con identidad dentro del mundo:

- personas,
- muros,
- zonas,
- focos ambientales, si hace falta.

#### Componentes

Datos asociados a esas entidades:

- posición,
- salud,
- temporizador de infección,
- capacidad de movimiento,
- riesgo de muerte,
- emisión aérea,
- pertenencia a una sala,
- etc.

#### Sistemas

Reglas del tick:

- sistema de movimiento,
- sistema de exposición,
- sistema de contagio,
- sistema de progresión clínica,
- sistema de métricas.

### 4.5. Por qué ECS encaja tan bien aquí

Porque este proyecto ya funciona como una secuencia de fases:

1. mover,
2. contagiar,
3. progresar enfermedad.

Eso casa perfectamente con ECS, donde cada fase es un sistema que procesa datos del mundo.

### 4.6. Qué pinta tiene eso en Clojure

En Clojure no hace falta montar una jerarquía de clases grande. Lo natural es tener un mapa con el estado del mundo.

Por ejemplo, algo conceptualmente así:

```clojure
{:tick 0
 :config {...}
 :rng-state ...
 :entities #{1 2 3 4}
 :components
 {:position {1 {:row 1 :col 2}
             2 {:row 1 :col 3}
             3 {:row 5 :col 5}}
  :health   {1 {:state :susceptible}
             2 {:state :infected :infection-time 3}}
  :wall     {3 true}
  :mobility {1 {:kind :random}
             2 {:kind :random}}}}
```

La idea no es memorizar esa sintaxis exacta, sino entender la estructura:

- un mapa grande representa el mundo,
- cada bloque de datos es un tipo de componente,
- cada sistema transforma ese mapa.

### 4.7. Cómo funciona un tick

Un tick no sería “cada objeto ejecuta sus métodos”, sino algo así:

1. aplicar sistema de movimiento,
2. aplicar sistema de contagio,
3. aplicar sistema de progresión,
4. registrar métricas,
5. incrementar tick.

Conceptualmente:

```clojure
(defn tick [world]
  (-> world
      movement-system
      infection-system
      disease-progression-system
      metrics-system
      advance-tick))
```

Cada sistema:

- recibe el mundo,
- devuelve un nuevo mundo.

Esto es muy fácil de testear y muy bueno para comparar dos implementaciones distintas.

### 4.8. Dónde va el azar en ECS

La respuesta correcta es: **en el estado del mundo o en la configuración**, no escondido dentro de sistemas opacos.

Si un sistema necesita aleatoriedad:

- usa el generador del mundo,
- produce un nuevo generador,
- y devuelve el mundo actualizado.

Así todo queda controlado por la semilla.

### 4.9. Relación entre el diseño OO arreglado y la versión ECS

La traducción no debería ser “copiar las clases”.

La traducción debería preservar estas ideas:

- existe una configuración,
- existe un estado del mundo,
- existe un pipeline de fases,
- existe una semántica observable fijada por cram tests,
- existe una semilla que controla el azar.

Lo que cambia es la forma de representarlo:

- en OO: clases + objetos + servicios,
- en FP/ECS: datos + transformaciones + sistemas.

---

## 5. Ampliaciones potenciales, priorizadas por interés, lucimiento y valor de presentación

### Criterio general

Las ampliaciones no deben elegirse por “meter más cosas”, sino por tres razones:

1. que aporten algo arquitectónicamente interesante,
2. que sean fáciles de explicar durante la presentación,
3. que resulten vistosas o intuitivas de ver en una demo de 30 minutos.

---

## 5.1. Ampliación 1: extraer COVID a una configuración y quitar hardcodeado

### Idea

El motor de simulación no debería ser “el simulador de COVID”, sino un simulador configurable donde COVID sea una instancia concreta.

### Qué aporta

- mejora mucho la arquitectura,
- separa motor y parámetros,
- da un discurso muy bueno en la memoria,
- permite explicar que el diseño busca generalidad real y no un caso ad hoc.

### Qué meter en `DiseaseConfig`

Por ejemplo:

- nombre de la enfermedad,
- tasa de contagio,
- letalidad,
- duración de la infección,
- duración de incubación, si existe,
- transmisión aérea sí/no,
- transmisión por superficies sí/no,
- pérdida o no de inmunidad.

### Por qué esta debe ir la primera

Porque es una ampliación pequeña comparada con su valor conceptual. Hace que el proyecto suba de nivel sin disparar la complejidad.

---

## 5.2. Ampliación 2: añadir MUERTE

### Idea

Pasar de interpretar `R` solo como “recuperado” a distinguir explícitamente entre:

- `RECOVERED`
- `DEAD`

### Qué aporta

- hace el modelo más expresivo,
- mejora mucho la visualización y las métricas,
- da pie a explicar la diferencia entre SIR y SIRD,
- y es una ampliación bastante barata.

### Por qué queda bien en la presentación

Porque visualmente se entiende muy rápido y produce resultados fáciles de interpretar.

---

## 5.3. Ampliación 3: mapas con paredes

### Idea

Pasar de una rejilla vacía a escenarios con:

- muros,
- celdas bloqueadas,
- pasillos,
- zonas separadas.

### Qué aporta

- hace la simulación mucho más vistosa,
- obliga a diseñar mejor el mundo,
- permite escenarios muy explicables en la presentación,
- y abre la puerta a muchas ampliaciones posteriores.

### Por qué es tan buena para la defensa

Porque se puede enseñar visualmente en segundos: “mismo número de personas, distinta geometría, comportamiento distinto”.

---

## 5.4. Ampliación 4: ventilación por zonas y transmisión aérea simplificada

### Idea

Modelar la transmisión aérea de forma simplificada:

- infectados emiten carga al ambiente,
- ciertas zonas ventilan mejor o peor,
- la exposición depende de dónde está cada agente.

### Qué aporta

- para COVID tiene mucho sentido,
- enriquece mucho el modelo,
- queda muy vistoso si se presentan salas o zonas con distinto riesgo.

### Riesgo

No intentar física detallada. Debe ser un modelo simple, defendible y fácil de explicar.

---

## 5.5. Ampliación 5: introducir fase `EXPOSED`

### Idea

Pasar de SIR/SIRD a SEIR/SEIRD añadiendo una fase latente entre susceptible e infectado.

### Qué aporta

- el modelo se vuelve epidemiológicamente más rico,
- mejora la progresión clínica,
- permite explicar mejor las transiciones temporales.

### Inconveniente

Ya añade algo más de complejidad y conviene hacerlo cuando la base esté limpia.

---

## 5.6. Ampliación 6: intervenciones configurables

### Idea

Permitir experimentar con medidas como:

- mascarillas,
- reducción de aforo,
- aislamiento,
- limpieza,
- mejora de ventilación.

### Qué aporta

- muy buen valor de presentación,
- muy fácil de vender en la memoria como experimentación,
- resultados comparables entre escenarios.

---

## 5.7. Ampliación 7: transmisión por superficies

### Idea

Permitir que ciertos elementos del entorno acumulen contaminación superficial.

### Qué aporta

- arquitectónicamente puede ser interesante,
- añade otro canal de transmisión.

### Prioridad real

Media. No debería ir antes que enfermedad configurable, muerte o mapas con paredes.

---

## 5.8. Ampliación 8: heterogeneidad de agentes

### Idea

Que no todos los agentes sean iguales:

- distinta susceptibilidad,
- distinta movilidad,
- distinto riesgo de muerte,
- distinto cumplimiento de medidas.

### Qué aporta

- muy interesante arquitectónicamente,
- encaja muy bien con ECS.

### Riesgo

Puede dispersar el foco si se introduce demasiado pronto.

---

## 6. Orden recomendado de trabajo

### Fase 0: sanear la base

1. Alinear documentación y código.
2. Reorganizar mejor el modelo del mundo.
3. Separar `Board` de `World` / `Environment`.
4. Sacar la inicialización fuera de `Board`.
5. Separar configuración de simulación, enfermedad y estado.
6. Introducir semilla reproducible.
7. Mejorar encapsulamiento.
8. Registrar métricas por tick.

### Fase 1: fijar comportamiento observable

9. Crear cram tests sobre la versión OO ya corregida.
10. Asegurar que la semántica observable queda fijada antes del port a FP.

### Fase 2: preparar la explicación de ECS e implementar FP

11. Explicar ECS en modo sencillo.
12. Diseñar la correspondencia OO -> ECS.
13. Implementar la versión funcional en Clojure.

### Fase 3: ampliar con criterio

14. Extraer COVID a configuración.
15. Añadir muerte.
16. Añadir mapas con paredes.
17. Añadir ventilación/transmisión aérea.
18. Añadir `EXPOSED`.
19. Añadir intervenciones.
20. Valorar superficies y heterogeneidad si queda tiempo.

---

## 7. Recomendación final de enfoque

La recomendación de fondo es esta:

> El criterio de diseño no debe ser “meter muchas funcionalidades”, sino elegir ampliaciones que mejoren el diseño, sean fáciles de explicar y luzcan bien en una presentación corta.

Eso empuja a priorizar:

- enfermedad configurable,
- muerte,
- mapas con paredes,
- ventilación,
- progresión clínica más rica.

Ese conjunto da mucho valor con un coste razonable y además encaja muy bien con una futura traducción a ECS.

---

## 8. Conclusión ejecutiva

Si hubiera que resumir todo esto en muy pocas ideas para el alumno, serían estas:

1. **Primero arregla el diseño y hazlo reproducible.**
2. **Después fija el comportamiento con cram tests.**
3. **Luego implementa la versión FP explicando ECS de forma simple.**
4. **Y solo después amplía, priorizando aquello que mejore el diseño y quede bien en la presentación.**
