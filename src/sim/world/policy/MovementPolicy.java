package sim.world.policy;

import sim.world.person.CellPosition;
import sim.world.person.Person;
import sim.world.World;

public interface MovementPolicy {
    CellPosition chooseNextPosition(Person person, World world);
}


