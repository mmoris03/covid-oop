# 01. Visión general del proyecto

## 1. Propósito

El objetivo de `covid-oop` es simular la evolución de una enfermedad infecciosa en una población de agentes autónomos situados sobre una rejilla bidimensional. El proyecto adopta un enfoque basado en agentes porque cada individuo se modela de forma explícita, con estado epidemiológico propio y capacidad de interactuar localmente con sus vecinos.

Desde el punto de vista académico, el interés del proyecto no reside solo en el resultado visual, sino en cómo se estructura la simulación: existe una configuración externa, un modelo espacial, un conjunto de reglas temporales bien delimitadas y una salida observable por tick.

## 2. Modelo conceptual

El simulador se apoya en cinco conceptos principales:

| Concepto | Papel en el modelo | Representación principal en código |
| --- | --- | --- |
| Agente | Individuo de la población sometido a movimiento y enfermedad | `sim.world.person.Person` |
| Estado epidemiológico | Situación clínica del agente | `sim.world.person.PersonState` |
| Espacio | Rejilla discreta donde viven los agentes | `sim.world.board.Board` y `RectangularBoard` |
| Mundo | Estado completo de ejecución | `sim.world.World` |
| Simulación | Orquestación temporal por ticks | `sim.simulation.Simulation` |

La enfermedad se representa mediante un modelo SIRD:

- `SUSCEPTIBLE`: agente sano, pero vulnerable al contagio.
- `INFECTED`: agente infectado y potencialmente contagioso.
- `RECOVERED`: agente que ha superado la infección.
- `DEAD`: agente fallecido, eliminado del tablero pero no del recuento total.

## 3. Qué significa "basado en agentes" en este proyecto

El sistema es basado en agentes porque:

- la población no se modela como proporciones agregadas, sino como instancias individuales de `Person`;
- cada agente tiene posición propia dentro del tablero;
- la infección depende de la vecindad local, no de una mezcla homogénea global;
- la evolución emergente del sistema depende de decisiones locales de movimiento y contacto.

En consecuencia, dos ejecuciones con la misma configuración pero distinta semilla pueden producir trayectorias epidemiológicas diferentes.

## 4. Ciclo de vida de una ejecución

La ejecución completa puede resumirse del siguiente modo:

1. `sim.Main` recibe la ruta del fichero de propiedades como primer argumento.
2. `PropertiesConfigLoader` lee y valida la configuración.
3. `Simulation` crea un único generador pseudoaleatorio a partir de `simulation.randomSeed`.
4. `World` construye el tablero e inicializa la población en celdas aleatorias sin solapamientos.
5. El renderer imprime el estado inicial en `Tick 0`.
6. Para cada tick de `1` a `totalTicks`, la simulación ejecuta movimiento, contagio y progresión clínica.
7. Tras cada tick, el renderer imprime el nuevo estado del sistema.

Este esquema hace visible tanto la evolución espacial como la epidemiológica.

## 5. Alcance funcional actual

La implementación activa cubre los siguientes aspectos:

- tablero cuadrado o rectangular;
- una única persona por celda;
- vecindad de Moore, es decir, ocho celdas adyacentes incluyendo diagonales;
- una única política de movimiento disponible: `random`;
- probabilidad de contagio dependiente del número de vecinos infectados;
- resolución de la infección en recuperación o muerte;
- salida textual por consola estándar.

## 6. Supuestos simplificadores

El modelo actual es deliberadamente simple. Asume, entre otras cosas, que:

- no hay nacimientos, inmigración ni reposición de población;
- no existe periodo de incubación separado del estado infeccioso;
- la mortalidad y el contagio son homogéneos para todos los agentes;
- no existen paredes, habitaciones, aforos ni heterogeneidad social;
- la inmunidad no se pierde una vez alcanzado el estado `RECOVERED`.

Estas simplificaciones son coherentes con un prototipo de simulación orientado a claridad arquitectónica y extensibilidad incremental.

## 7. Relación entre población total, población activa y fallecidos

Una distinción importante del código es la siguiente:

- la población total del mundo se fija al inicio y no cambia;
- los agentes muertos permanecen almacenados en `World`, por lo que siguen contando en las estadísticas agregadas;
- los agentes muertos dejan de ocupar una posición en el tablero porque `Person.die()` establece su posición a `null`.

Por tanto, el tablero refleja únicamente la población activa, mientras que el histograma refleja la población total repartida entre los cuatro estados SIRD.

## 8. Valor académico del proyecto

Como objeto de estudio para un TFG, el simulador resulta especialmente útil porque combina:

- un dominio fácil de explicar;
- un flujo de ejecución bien definido;
- decisiones de diseño defendibles con terminología de ingeniería del software;
- una base razonable para futuras comparaciones entre paradigmas o estilos de modelado.
