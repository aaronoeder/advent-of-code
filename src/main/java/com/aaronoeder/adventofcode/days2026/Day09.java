package com.aaronoeder.adventofcode.days2026;

import com.aaronoeder.adventofcode.AdventDay;
import com.aaronoeder.adventofcode.common.Coord;
import com.aaronoeder.adventofcode.common.Direction;
import com.aaronoeder.adventofcode.util.GridUtils;
import com.aaronoeder.adventofcode.util.InputUtils;
import lombok.Getter;

import java.util.*;

public class Day09 extends AdventDay {

    @Override
    public Object getAnswer(List<String> lines, Part part) {
        Character[][] grid = InputUtils.loadLinesIntoGrid(lines);
        Character[][] solution = getSolution(grid, part);

        long time = 0;
        for (int i = 0; i < solution.length; i++) {
            for (int j = 0; j < solution[0].length; j++) {
                time += getTime(solution, i, j);
            }
        }
        return time;
    }

    private Character[][] getSolution(Character[][] grid, Part part) {
        Coord guessCoord = null;
        List<Shape> possibleGuessesForShape = null;

        boolean done = false;
        while (!done) {
            int changed = 0;
            for (int i = 0; i < grid.length; i++) {
                for (int j = 0; j < grid.length; j++) {
                    if (grid[i][j] != '.') {
                        continue;
                    }
                    List<Shape> possibleShapes = getPossibleShapes(grid, i, j);
                    if (possibleShapes.size() == 0) {
                        return null;
                    } else if (possibleShapes.size() == 1) {
                        grid[i][j] = possibleShapes.getFirst().getCh();
                        if (part == Part.TWO && hasTooShortOfLoop(grid, i, j)) {
                            return null;
                        }
                        changed++;
                    } else if (part == Part.TWO && possibleShapes.size() >= 2) {
                        guessCoord = new Coord(i, j);
                        possibleGuessesForShape = possibleShapes;
                    }
                }
            }
            if (changed == 0) {
                done = true;
            }
        }

        if (part == Part.ONE) {
            return grid;
        } else {
            if (GridUtils.getCoordsInGridHaving(grid, ch -> ch == '.').size() == 0) {
                return grid;
            } else if (guessCoord != null) {
                for (Shape shape : possibleGuessesForShape) {
                    Character[][] copy = getCopyOfGrid(grid);
                    copy[guessCoord.getRow()][guessCoord.getCol()] = shape.getCh();
                    Character[][] possibleSolution = getSolution(copy, part);
                    if (possibleSolution != null && hasSingleLoop(possibleSolution)) {
                        return possibleSolution;
                    }
                }
            }
        }
        return null;
    }

    private List<Shape> getPossibleShapes(Character[][] grid, int i, int j) {
        Map<Direction, Boolean> validOpenings = getValidOpenings(grid, i, j);
        List<Direction> requiredOpenings = validOpenings.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .toList();
        List<Direction> optionalOpenings = validOpenings.entrySet().stream()
                .filter(e -> !e.getValue())
                .map(Map.Entry::getKey)
                .toList();

        List<Shape> possibleShapes = new ArrayList<>();
        for (Shape shape : Shape.values()) {
            boolean valid = true;
            List<Direction> openings = shape.getOpenings();
            for (Direction opening : requiredOpenings) {
                if (!openings.contains(opening)) {
                    valid = false;
                    break;
                }
            }
            for (Direction opening : openings) {
                // Has a direction that isn't allowed
                if (!requiredOpenings.contains(opening) && !optionalOpenings.contains(opening)) {
                    valid = false;
                    break;
                }
            }
            if (valid) {
                possibleShapes.add(shape);
            }
        }
        return possibleShapes;
    }


    private Map<Direction, Boolean> getValidOpenings(Character[][] grid, int i, int j) {
        Map<Direction, Boolean> dirs = new HashMap<>();
        for (Direction dir : Direction.values()) {
            Coord coord = new Coord(i + dir.getRowDiff(), j + dir.getColDiff());
            if (coord.getRow() < 0 || coord.getRow() >= grid.length || coord.getCol() < 0 || coord.getCol() >= grid[0].length) {
                continue;
            }
            char neighborCh = grid[coord.getRow()][coord.getCol()];
            Shape neighborShape = Shape.fromChar(neighborCh);
            if (neighborShape != null) {
                // If there are any non-empty neighbors, we must connect to them
                if (neighborShape.getOpenings().contains(dir.getOppositeDirection())) {
                    dirs.put(dir, true);
                }
            } else if (neighborCh == '.') {
                // If there are any empty neighbors, we can connect to them, but it's optional to do so
                dirs.put(dir, false);
            }
        }
        return dirs;
    }

    private boolean hasSingleLoop(Character[][] grid) {
        int length = getCycleLength(grid, 0, 0);
        return length == getFillableCells(grid);
    }

    private boolean hasTooShortOfLoop(Character[][] grid, int row, int col) {
        int length = getCycleLength(grid, row, col);
        return length > 0 && length < getFillableCells(grid);
    }

    private int getCycleLength(Character[][] grid, int i, int j) {
        int length = 0;

        Coord start = new Coord(i, j);
        Coord prev = null;
        Coord cur = start;
        while (true) {
            length++;

            Shape shape = Shape.fromChar(grid[cur.getRow()][cur.getCol()]);

            Coord chosenNextCoord = null;
            for (Direction dir : shape.getOpenings()) {
                Coord nextCoord = new Coord(cur.getRow() + dir.getRowDiff(), cur.getCol() + dir.getColDiff());
                if (nextCoord.equals(prev)) {
                    continue;
                }
                if (nextCoord.equals(start)) {
                    return length;
                }
                Shape nextShape = Shape.fromChar(grid[nextCoord.getRow()][nextCoord.getCol()]);
                if (nextShape == null) {
                    continue;
                }
                if (!nextShape.getOpenings().contains(dir.getOppositeDirection())) {
                    continue;
                }
                chosenNextCoord = nextCoord;
                break;
            }

            if (chosenNextCoord == null) {
                return 0;
            }

            prev = cur;
            cur = new Coord(chosenNextCoord.getRow(), chosenNextCoord.getCol());
        }
    }

    private int getFillableCells(Character[][] grid) {
        return grid.length * grid[0].length -
                GridUtils.getCoordsInGridHaving(grid, ch -> ch == '#').size();
    }

    private long getTime(Character[][] grid, int i, int j) {
        Shape shape = Shape.fromChar(grid[i][j]);
        if (shape == null) {
            return 0;
        }
        return shape.getBaseTime() * (1 + i + j * 1000L);
    }

    private Character[][] getCopyOfGrid(Character[][] grid) {
        Character[][] copy = new Character[grid.length][grid[0].length];
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                copy[i][j] = grid[i][j];
            }
        }
        return copy;
    }

    @Getter
    private enum Shape {
        PIPE('|', List.of(Direction.N, Direction.S), 2),
        DASH('-', List.of(Direction.W, Direction.E), 3),
        F('F', List.of(Direction.S, Direction.E), 5),
        SEVEN('7', List.of(Direction.S, Direction.W), 7),
        L('L', List.of(Direction.N, Direction.E), 11),
        J('J', List.of(Direction.N, Direction.W), 13);

        char ch;
        List<Direction> openings;
        int baseTime;

        Shape(char ch, List<Direction> openings, int baseTime) {
            this.ch = ch;
            this.openings = openings;
            this.baseTime = baseTime;
        }

        private static Shape fromChar(char ch) {
            for (Shape shape : Shape.values()) {
                if (shape.getCh() == ch) {
                    return shape;
                }
            }
            return null;
        }
    }
}