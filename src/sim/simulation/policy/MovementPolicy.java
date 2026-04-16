package sim.simulation.policy;

import sim.world.CellPosition;
import sim.world.Person;
import sim.world.World;

import java.util.Set;

public interface MovementPolicy {
    CellPosition chooseNextPosition(Person person, World world, Set<CellPosition> occupiedPositions);
}


