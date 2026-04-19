# Índice de diagramas UML

Esta carpeta reúne los diagramas UML del simulador en formato Mermaid. Su objetivo es complementar la documentación textual con una representación visual de la arquitectura, el flujo temporal y la evolución de los agentes.

## Diagramas disponibles

- [UML 01. Paquetes y componentes](01_paquetes_y_componentes.md) y [SVG](svg/01_paquetes_y_componentes.svg): visión estructural de alto nivel y dependencias entre módulos.
- [UML 02. Diagrama de clases principal](02_diagrama_de_clases.md) y [SVG](svg/02_diagrama_de_clases.svg): clases centrales, interfaces y relaciones principales del modelo.
- [UML 03. Secuencia de un tick](03_secuencia_de_tick.md) y [SVG](svg/03_secuencia_de_tick.svg): interacción temporal entre `Simulation`, fases, mundo y renderer.
- [UML 04. Máquina de estados epidemiológica](04_maquina_de_estados_persona.md) y [SVG](svg/04_maquina_de_estados_persona.svg): transiciones clínicas posibles de un agente.

## Orden de lectura recomendado

1. Empezar por [UML 01. Paquetes y componentes](01_paquetes_y_componentes.md) para situar la arquitectura global.
2. Continuar con [UML 02. Diagrama de clases principal](02_diagrama_de_clases.md) para bajar al nivel de tipos y relaciones.
3. Revisar [UML 03. Secuencia de un tick](03_secuencia_de_tick.md) para entender la dinámica temporal.
4. Cerrar con [UML 04. Máquina de estados epidemiológica](04_maquina_de_estados_persona.md) para visualizar el ciclo de vida de cada agente.
