package domain;

import java.util.List;

public class World {
    private final Board board;
    private final List<Person> people;

    public World(Board board, List<Person> people) {
        this.board = board;
        this.people = people;
    }

    public Board getBoard() {
        return board;
    }

    public List<Person> getPeople() {
        return people;
    }
}
