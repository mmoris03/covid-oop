package domain;

public class Person {
    public enum State { SUSCEPTIBLE, INFECTED, RECOVERED }

    private final int id;
    private CellPosition position;
    private State state;
    private int infectionTime;

    public Person(int id, CellPosition position, State state) {
        this.id = id;
        this.position = position;
        this.state = state;
        this.infectionTime = 0;
    }

    public void moveTo(CellPosition newPosition) {
        this.position = newPosition;
    }

    public boolean isSusceptible() {
        return state == State.SUSCEPTIBLE;
    }

    public boolean isInfected() {
        return state == State.INFECTED;
    }

    public void infect() {
        if (state == State.SUSCEPTIBLE) {
            state = State.INFECTED;
            infectionTime = 0;
        }
    }

    public void progressDisease(int recoveryTicks) {
        if (state == State.INFECTED) {
            infectionTime++;
            if (infectionTime > recoveryTicks) {
                state = State.RECOVERED;
            }
        }
    }

    public CellPosition getPosition() { return position; }
    public State getState() { return state; }
    public int getId() { return id; }
}
