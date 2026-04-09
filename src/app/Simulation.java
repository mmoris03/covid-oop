package app;

import domain.Board;
import policies.MovementPolicy;
import policies.RandomMovementPolicy;
import services.DiseaseProgressionService;
import services.InfectionService;
import services.MovementService;
import ui.BoardRenderer;
import ui.Renderer;

public final class Simulation {
	private final Board board;
	private final int totalTicks;
	private final MovementService movementService;
	private final InfectionService infectionService;
	private final DiseaseProgressionService diseaseProgressionService;
	private final Renderer renderer;

	private Simulation(Builder builder) {
		this.board = builder.board;
		this.totalTicks = builder.totalTicks;
		this.movementService = builder.movementService;
		this.infectionService = builder.infectionService;
		this.diseaseProgressionService = builder.diseaseProgressionService;
		this.renderer = builder.renderer;
	}

	private void tick() {
		movementService.moveAll(board);
		infectionService.apply(board);
		diseaseProgressionService.apply(board);
	}

	void run() {
		renderer.render(board, 0);
		for (int tick = 1; tick <= totalTicks; tick++) {
			this.tick();
			renderer.render(board, tick);
		}
	}

	public static Builder builder() {
		return new Builder();
	}

	public static final class Builder {

		private static final int DEFAULT_TOTAL_TICKS = 60;

		private int boardWidth = Board.DEFAULT_WIDTH;
		private int boardHeight = Board.DEFAULT_HEIGHT;
		private int populationSize = Board.DEFAULT_POPULATION_SIZE;
		private int initialInfectedCount = Board.DEFAULT_INITIAL_INFECTED_COUNT;
		private int totalTicks = DEFAULT_TOTAL_TICKS;
		private double infectionProbability = InfectionService.DEFAULT_INFECTION_PROBABILITY;
		private int recoveryTicks = DiseaseProgressionService.DEFAULT_RECOVERY_TICKS;
		private MovementPolicy movementPolicy = new RandomMovementPolicy();
		private Renderer renderer = new BoardRenderer();
		private Board board;
		private MovementService movementService;
		private InfectionService infectionService;
		private DiseaseProgressionService diseaseProgressionService;

		private Builder() {
		}

		public Builder setBoardWidth(int boardWidth) {
			if (boardWidth <= 0) {
				throw new IllegalArgumentException("boardWidth must be > 0");
			}
			this.boardWidth = boardWidth;
			return this;
		}

		public Builder setBoardHeight(int boardHeight) {
			if (boardHeight <= 0) {
				throw new IllegalArgumentException("boardHeight must be > 0");
			}
			this.boardHeight = boardHeight;
			return this;
		}

		public Builder setPopulation(int populationSize) {
			if (populationSize <= 0) {
				throw new IllegalArgumentException("population must be > 0");
			}
			if (initialInfectedCount > populationSize) {
				throw new IllegalArgumentException("population cannot be lower than initialInfectedCount");
			}
			this.populationSize = populationSize;
			return this;
		}

		public Builder setInitialInfectedCount(int initialInfectedCount) {
			if (initialInfectedCount < 0) {
				throw new IllegalArgumentException("initialInfectedCount must be >= 0");
			}
			if (initialInfectedCount > populationSize) {
				throw new IllegalArgumentException("initialInfectedCount must be <= population");
			}
			this.initialInfectedCount = initialInfectedCount;
			return this;
		}

		public Builder setTotalTicks(int totalTicks) {
			if (totalTicks < 0) {
				throw new IllegalArgumentException("totalTicks must be >= 0");
			}
			this.totalTicks = totalTicks;
			return this;
		}

		public Builder setInfectionProbability(double infectionProbability) {
			if (infectionProbability < 0.0 || infectionProbability > 1.0) {
				throw new IllegalArgumentException("infectionProbability must be in [0,1]");
			}
			this.infectionProbability = infectionProbability;
			return this;
		}

		public Builder setRecoveryTicks(int recoveryTicks) {
			if (recoveryTicks < 0) {
				throw new IllegalArgumentException("recoveryTicks must be >= 0");
			}
			this.recoveryTicks = recoveryTicks;
			return this;
		}

		public Builder setRenderer(Renderer renderer) {
			if (renderer == null) {
				throw new IllegalArgumentException("renderer cannot be null");
			}
			this.renderer = renderer;
			return this;
		}

		public Builder setMovementPolicy(MovementPolicy movementPolicy) {
			if (movementPolicy == null) {
				throw new IllegalArgumentException("movementPolicy cannot be null");
			}
			this.movementPolicy = movementPolicy;
			return this;
		}

		public Simulation build() {
			board = new Board(
					boardWidth,
					boardHeight,
					populationSize,
					initialInfectedCount
			);
			movementService = new MovementService(movementPolicy);
			infectionService = new InfectionService(infectionProbability);
			diseaseProgressionService = new DiseaseProgressionService(recoveryTicks);

			return new Simulation(this);
		}
	}
}

