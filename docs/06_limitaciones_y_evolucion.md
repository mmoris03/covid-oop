# 06. Limitaciones actuales y líneas de evolución

## 1. Limitaciones funcionales

La implementación actual cubre un núcleo SIRD básico, pero deja fuera muchas extensiones plausibles:

- no existe estado de incubación (`EXPOSED`);
- no hay pérdida de inmunidad;
- no hay heterogeneidad entre agentes;
- no se modelan paredes, habitaciones ni zonas;
- no existe exportación estructurada de métricas.

Estas carencias no invalidan el proyecto, pero sí delimitan claramente su alcance actual.

## 2. Limitaciones de la semántica temporal

### 2.1 Movimiento secuencial

El movimiento no es simultáneo. Cada persona se mueve sobre el estado actualizado por los movimientos previos del mismo tick.

Consecuencias:

- el orden importa;
- no son posibles ciertos intercambios simétricos de posición;
- el comportamiento espacial depende de la permutación aleatoria de la población viva.

### 2.2 Contagio secuencial dentro de la fase

La infección se aplica inmediatamente, de modo que un contagio producido al principio del barrido puede influir sobre los agentes evaluados después.

Consecuencias:

- el modelo no es una actualización masiva síncrona;
- pueden aparecer cascadas intratick;
- el resultado depende del orden interno de iteración.

### 2.3 Resolución clínica con condición estricta

La progresión clínica se resuelve cuando `infectionTime > recoveryTicks`, no cuando `infectionTime >= recoveryTicks`.

Consecuencia:

- existe un desfase de un tick respecto a una lectura ingenua del parámetro `recoveryTicks`.

## 3. Limitaciones de diseño e infraestructura

### 3.1 `FileRenderer` no escribe realmente a fichero

Aunque su nombre sugiera persistencia, `FileRenderer` imprime en `System.out`. Además, `RectangularBoard.print(...)` también escribe directamente en salida estándar.

Consecuencia:

- la capa de renderizado no controla completamente el destino final del texto;
- para soportar salida a fichero habría que rediseñar el flujo de escritura.

### 3.2 Ausencia de tests automáticos

El repositorio no contiene una suite de pruebas automatizadas.

Consecuencia:

- la validación del comportamiento depende en gran medida de la inspección manual de la salida;
- resulta más difícil fijar una semántica observable para futuras refactorizaciones.

### 3.3 Selección de variantes todavía cerrada

Las variantes disponibles son mínimas:

- una sola política de movimiento;
- una sola implementación de tablero;
- dos renderers muy próximos entre sí.

Consecuencia:

- la arquitectura está preparada para crecer, pero todavía no explota plenamente esa extensibilidad.

### 3.4 Rendimiento no optimizado

El contagio consulta vecinos infectados recorriendo listas y conjuntos de forma sencilla.

Consecuencia:

- el código es fácil de entender;
- la eficiencia puede degradarse si la población crece mucho.

## 4. Riesgo de confusión documental

El repositorio incluye documentación histórica y artefactos compilados correspondientes a versiones anteriores del diseño.

Consecuencia:

- si no se distingue con cuidado entre código activo y material legado, es fácil describir una arquitectura que ya no coincide con `src/`.

Por eso esta nueva documentación toma como referencia exclusiva la implementación fuente actual.

## 5. Líneas razonables de evolución

Las extensiones más coherentes con la arquitectura existente son las siguientes:

### 5.1 Nuevas políticas de movimiento

La interfaz `MovementPolicy` permite introducir variantes como:

- movimiento sesgado hacia zonas libres;
- inmovilidad probabilística;
- confinamiento selectivo.

### 5.2 Nuevos tableros o restricciones espaciales

La interfaz `Board` permite explorar:

- obstáculos;
- celdas bloqueadas;
- topologías distintas de la rejilla rectangular actual.

### 5.3 Salida estructurada de métricas

Sería natural añadir un renderer o exportador que produzca:

- series temporales por tick;
- CSV o JSON para análisis posterior;
- resúmenes agregados de experimentos.

### 5.4 Semántica síncrona de fases

Si se quisiera un comportamiento más cercano a ciertos modelos de simulación científica, se podría:

- separar detección y aplicación de movimientos;
- separar detección y aplicación de contagios;
- introducir instantáneas del estado al inicio de cada fase.

### 5.5 Mejora del modelo epidemiológico

La arquitectura admite crecer hacia:

- SEIR o SEIRD;
- periodos de incubación;
- susceptibilidad heterogénea;
- intervenciones no farmacológicas.

## 6. Relación con el documento de propuesta de rediseño

El archivo `docs/propuesta_redisenyo_tfg_simulador_epidemiologico_v2.md` puede entenderse como una hoja de ruta de evolución. La documentación actual, en cambio, describe el sistema realmente implementado.

Esa distinción es importante en un TFG: la memoria debe separar con claridad la solución existente de las ampliaciones propuestas.
