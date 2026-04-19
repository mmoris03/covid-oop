# UML 03. Secuencia de un tick

El siguiente diagrama representa el comportamiento de un tick estándar, excluyendo la construcción inicial.

SVG renderizado: [03_secuencia_de_tick.svg](svg/03_secuencia_de_tick.svg)

![UML 03. Secuencia de un tick](svg/03_secuencia_de_tick.svg)

```mermaid
sequenceDiagram
    participant S as Simulation
    participant M as MovementPhase
    participant P as MovementPolicy
    participant I as InfectionPhase
    participant D as DiseaseProgressionPhase
    participant W as World
    participant R as Renderer

    S->>M: apply(W)
    loop por cada persona viva en orden aleatorio
        M->>W: move(person, movementPolicy)
        W->>P: chooseNextPosition(person, W)
        P-->>W: nextPosition
        W-->>M: persona movida
    end

    S->>I: apply(W)
    loop por cada persona susceptible
        I->>W: countInfectedNeighbors(person)
        alt hay vecinos infectados y el ensayo aleatorio tiene éxito
            I->>W: person.infect()
        else no hay contagio
            I-->>I: continuar
        end
    end

    S->>D: apply(W)
    loop por cada persona infectada
        D->>W: person.advanceInfectionTime()
        alt infectionTime > recoveryTicks
            alt muere
                D->>W: person.die()
            else se recupera
                D->>W: person.recover()
            end
        else sigue infectada
            D-->>D: continuar
        end
    end

    S->>R: render(W, tick)
```

Aspectos que conviene destacar:

- el movimiento ocurre antes del contagio;
- el contagio ocurre antes de la progresión clínica;
- la progresión usa el estado ya modificado por la infección del mismo tick;
- el renderer observa siempre el estado final del tick.
