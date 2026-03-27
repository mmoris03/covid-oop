package app;

import domain.World;
import services.DiseaseProgressionService;
import services.InfectionService;
import services.MovementService;

public class Simulation {
	private final World world;
	private final MovementService movementService;
	private final InfectionService infectionService;
	private final DiseaseProgressionService diseaseProgressionService;

	public Simulation(
			World world,
			MovementService movementService,
			InfectionService infectionService,
			DiseaseProgressionService diseaseProgressionService
	) {
		this.world = world;
		this.movementService = movementService;
		this.infectionService = infectionService;
		this.diseaseProgressionService = diseaseProgressionService;
	}

	public void tick() {
		movementService.moveAll(world);
		infectionService.apply(world);
		diseaseProgressionService.apply(world);
	}

	public World getWorld() {
		return world;
	}
}

