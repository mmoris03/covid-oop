# UML 04. Máquina de estados epidemiológica

Este diagrama resume el ciclo de vida clínico de un agente.

SVG renderizado: [04_maquina_de_estados_persona.svg](svg/04_maquina_de_estados_persona.svg)

![UML 04. Máquina de estados epidemiológica](svg/04_maquina_de_estados_persona.svg)

```mermaid
stateDiagram-v2
    [*] --> Inicializacion
    Inicializacion --> SUSCEPTIBLE: agente inicialmente sano
    Inicializacion --> INFECTED: agente inicialmente infectado

    SUSCEPTIBLE --> INFECTED: contagio por vecinos infectados
    INFECTED --> INFECTED: mientras infectionTime <= recoveryTicks
    INFECTED --> RECOVERED: resolución clínica sin mortalidad
    INFECTED --> DEAD: resolución clínica con mortalidad

    RECOVERED --> [*]
    DEAD --> [*]
```

Interpretación:

- `SUSCEPTIBLE` e `INFECTED` son estados de entrada posibles al inicio de la simulación.
- `RECOVERED` y `DEAD` son estados terminales en la implementación actual.
- No existe transición desde `RECOVERED` a `SUSCEPTIBLE` ni desde `DEAD` a ningún otro estado.
