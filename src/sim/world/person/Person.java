package sim.world.person;

import sim.util.ArgumentChecks;

public class Person {
    private PersonState state;
    private CellPosition position;
    private int infectionTime;

    public Person(PersonState state, CellPosition position) {
        ArgumentChecks.isNotNull(state, "state cannot be null");
        ArgumentChecks.isNotNull(position, "position cannot be null");
        this.state = state;
        this.position = position;
        this.infectionTime = 0;
    }


    public void infect() {
        if (state == PersonState.SUSCEPTIBLE) {
            state = PersonState.INFECTED;
            infectionTime = 0;
        }
    }

    public void advanceInfectionTime() {
        if (state == PersonState.INFECTED) {
            infectionTime++;
        }
    }

    public boolean hasReachedInfectionOutcomeTime(int recoveryTicks) {
        return state == PersonState.INFECTED && infectionTime > recoveryTicks;
    }

    public void recover() {
        if (state == PersonState.INFECTED) {
            state = PersonState.RECOVERED;
        }
    }

    public void die() {
        if (state == PersonState.INFECTED) {
            state = PersonState.DEAD;
            position = null;
        }
    }

    public CellPosition getPosition() {
        return position;
    }

    public void moveTo(CellPosition newPosition) {
        ArgumentChecks.isNotNull(newPosition, "newPosition cannot be null");
        this.position = newPosition;
    }

    public PersonState getState() { return state; }
}
