package sim.world;

public class Person {
    public enum State {
        SUSCEPTIBLE('S', "Susceptible"),
        INFECTED('I', "Infectado"),
        RECOVERED('R', "Recuperado"),
        DEAD('D', "Fallecido");

        private final char symbol;
        private final String displayText;

        State(char symbol, String displayText) {
            this.symbol = symbol;
            this.displayText = displayText;
        }

        public char getSymbol() {
            return symbol;
        }

        public String getDisplayText() {
            return displayText;
        }
    }

    private State state;
    private int infectionTime;

    public Person(State state) {
        this.state = state;
        this.infectionTime = 0;
    }

    public boolean isSusceptible() {
        return state == State.SUSCEPTIBLE;
    }

    public boolean isInfected() {
        return state == State.INFECTED;
    }

    public boolean isDead() {
        return state == State.DEAD;
    }

    public void infect() {
        if (state == State.SUSCEPTIBLE) {
            state = State.INFECTED;
            infectionTime = 0;
        }
    }

    public void advanceInfectionTime() {
        if (state == State.INFECTED) {
            infectionTime++;
        }
    }

    public boolean canResolveInfection(int recoveryTicks) {
        return state == State.INFECTED && infectionTime > recoveryTicks;
    }

    public void recover() {
        if (state == State.INFECTED) {
            state = State.RECOVERED;
        }
    }

    public void die() {
        if (state == State.INFECTED) {
            state = State.DEAD;
        }
    }

    public State getState() { return state; }
}
