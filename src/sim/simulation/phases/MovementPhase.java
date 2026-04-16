package sim.simulation.phases;

import sim.simulation.policy.MovementPolicy;
import sim.world.CellPosition;
import sim.world.Person;
import sim.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class MovementPhase {
    private final MovementPolicy movementPolicy;
    private final Random random;

    public MovementPhase(MovementPolicy movementPolicy, Random random) {
        if (movementPolicy == null) {
            throw new IllegalArgumentException("movementPolicy cannot be null");
        }
        if (random == null) {
            throw new IllegalArgumentException("random cannot be null");
        }
        this.movementPolicy = movementPolicy;
        this.random = random;
    }

    public void apply(World world) {
        List<Person> orderedPeople = new ArrayList<>(world.getPeople());
        Collections.shuffle(orderedPeople, random);

        Set<CellPosition> occupied = new HashSet<>(world.getOccupiedPositions());

        for (Person person : orderedPeople) {
            if (person.isDead()) {
                continue;
            }
            CellPosition current = world.getPosition(person);
            occupied.remove(current);
            CellPosition next = movementPolicy.chooseNextPosition(person, world, occupied);
            world.movePerson(person, next);
            occupied.add(next);
        }
    }
}



