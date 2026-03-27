package ui;

import domain.Board;
import domain.CellPosition;
import domain.Person;
import domain.World;

public class BoardRenderer {

    public void render(World world, int tick) {
        Board board = world.getBoard();
        char[][] grid = new char[board.getHeight()][board.getWidth()];

        for (int row = 0; row < board.getHeight(); row++) {
            for (int col = 0; col < board.getWidth(); col++) {
                grid[row][col] = '.';
            }
        }

        for (Person person : world.getPeople()) {
            CellPosition pos = person.getPosition();
            char symbol = stateToSymbol(person.getState());
            grid[pos.getRow()][pos.getCol()] = mergeSymbol(grid[pos.getRow()][pos.getCol()], symbol);
        }

        long infected = world.getPeople().stream().filter(Person::isInfected).count();
        long recovered = world.getPeople().stream().filter(p -> p.getState() == Person.State.RECOVERED).count();
        long susceptible = world.getPeople().size() - infected - recovered;

        System.out.printf("Tick %d | Board=%dx%d | S=%d I=%d R=%d%n",
                tick,
                board.getWidth(),
                board.getHeight(),
                susceptible,
                infected,
                recovered);
        System.out.println("Leyenda: S=Susceptible, I=Infectado, R=Recuperado, .=Vacia");

        printColumnHeader(board.getWidth());
        printHorizontalBorder(board.getWidth());
        for (int row = 0; row < board.getHeight(); row++) {
            System.out.printf("%2d |", row);
            for (int col = 0; col < board.getWidth(); col++) {
                System.out.printf(" %c |", grid[row][col]);
            }
            System.out.println();
            printHorizontalBorder(board.getWidth());
        }
        System.out.println();
    }

    private char stateToSymbol(Person.State state) {
        if (state == Person.State.INFECTED) {
            return 'I';
        }
        if (state == Person.State.RECOVERED) {
            return 'R';
        }
        return 'S';
    }

    private char mergeSymbol(char current, char incoming) {
        if (current == '.') {
            return incoming;
        }
        if (current == incoming) {
            return current;
        }
        if (current == 'I' || incoming == 'I') {
            return 'I';
        }
        if (current == 'R' || incoming == 'R') {
            return 'R';
        }
        return 'S';
    }

    private void printColumnHeader(int width) {
        System.out.print("   |");
        for (int col = 0; col < width; col++) {
            System.out.printf("%2d |", col);
        }
        System.out.println();
    }

    private void printHorizontalBorder(int width) {
        System.out.print("---+");
        for (int i = 0; i < width; i++) {
            System.out.print("---+");
        }
        System.out.println();
    }
}


