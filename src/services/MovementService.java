package services;

import domain.CellPosition;
import domain.Board;
import domain.Person;
import policies.MovementPolicy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MovementService {
    private final MovementPolicy movementPolicy;

    public MovementService(MovementPolicy movementPolicy) {
        this.movementPolicy = movementPolicy;
    }

    public void moveAll(Board board) {
        List<Person> orderedPeople = new ArrayList<>(board.getPeople());
        Collections.shuffle(orderedPeople);

        Set<CellPosition> occupied = new HashSet<>();
        for (Person person : board.getPeople()) {
            occupied.add(person.getPosition());
        }

        for (Person person : orderedPeople) {
            occupied.remove(person.getPosition());
            CellPosition next = movementPolicy.chooseNextPosition(person, board, occupied);
            person.moveTo(next);
            occupied.add(next);
        }
    }
}


