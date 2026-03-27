package services;

import domain.CellPosition;
import domain.Person;
import domain.World;
import policies.MovementPolicy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class MovementService {
    private final MovementPolicy movementPolicy;
    private final Random random;

    public MovementService(MovementPolicy movementPolicy, Random random) {
        this.movementPolicy = movementPolicy;
        this.random = random;
    }

    public void moveAll(World world) {
        List<Person> orderedPeople = new ArrayList<>(world.getPeople());
        Collections.shuffle(orderedPeople, random);

        Set<CellPosition> occupied = new HashSet<>();
        for (Person person : world.getPeople()) {
            occupied.add(person.getPosition());
        }

        for (Person person : orderedPeople) {
            occupied.remove(person.getPosition());
            CellPosition next = movementPolicy.chooseNextPosition(person, world, occupied);
            person.moveTo(next);
            occupied.add(next);
        }
    }
}


