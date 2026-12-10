package com.aaronoeder.adventofcode.days2026;

import com.aaronoeder.adventofcode.AdventDay;
import com.aaronoeder.adventofcode.common.Coord;
import com.aaronoeder.adventofcode.common.Direction;
import com.aaronoeder.adventofcode.graph.BFS;
import com.aaronoeder.adventofcode.util.GridUtils;
import com.aaronoeder.adventofcode.util.InputUtils;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.*;

public class Day10 extends AdventDay {

    @Override
    public Object getAnswer(List<String> lines, Part part) {
        List<Character[][]> grids = new ArrayList<>();
        List<String> gridLines = new ArrayList<>();
        for (String line : lines) {
            if (line.isBlank()) {
                grids.add(InputUtils.loadLinesIntoGrid(gridLines));
                gridLines.clear();
            } else {
                gridLines.add(line);
            }
        }
        grids.add(InputUtils.loadLinesIntoGrid(gridLines));

        long total = 1;
        for (Character[][] grid : grids) {
            List<Coord> starts = GridUtils.getCoordsInGridHaving(grid, ch -> ch == '@');
            List<Coord> ends = GridUtils.getCoordsInGridHaving(grid, ch -> ch == 'S');

            if (part == Part.ONE) {
                long minDistanceSum = 0;
                for (Coord start : starts) {
                    for (Coord end : ends) {
                        int minDistance = BFS.getMinDistance(grid, start, end, false,
                                (c1, c2) -> grid[c2.getRow()][c2.getCol()] != '#');

                        if (minDistance > 0) {
                            minDistanceSum += minDistance;
                            break;
                        }
                    }
                }
                total *= minDistanceSum;
            } else {
                Map<Coord, Integer> distances = new HashMap<>();
                for (Coord end : ends) {
                    distances.putAll(BFS.getDistances(grid, end, null, false,
                            (c1, c2) -> grid[c2.getRow()][c2.getCol()] != '#'));
                }

                int maxRemainingDistance = starts.stream()
                        .mapToInt(distances::get)
                        .max()
                        .orElse(0);

                PriorityQueue<State> queue = new PriorityQueue<>(Comparator.comparingLong(State::getPriority));
                queue.add(new State(starts, 0, maxRemainingDistance));

                Map<List<Coord>, Long> bestMoves = new HashMap<>();
                bestMoves.put(starts, 0L);

                long minMoveCount = Long.MAX_VALUE;
                while (!queue.isEmpty()) {
                    State currentState = queue.remove();
                    if (currentState.getMaxRemainingDistance() == 0) {
                        minMoveCount = currentState.getMoveCount();
                        break;
                    }

                    long nextMoveCount = currentState.getMoveCount() + 1;
                    for (Direction dir : Direction.values()) {
                        maxRemainingDistance = Integer.MIN_VALUE;
                        List<Coord> nextPositions = new ArrayList<>(starts.size());
                        for (Coord position : currentState.getPositions()) {
                            int row = position.getRow() + dir.getRowDiff();
                            int col = position.getCol() + dir.getColDiff();
                            Coord nextPosition = position;
                            if (row >= 0 && row < grid.length && col >= 0 && col < grid[row].length && grid[row][col] != '#') {
                                nextPosition = new Coord(row, col);
                            }
                            nextPositions.add(nextPosition);
                            maxRemainingDistance = Math.max(maxRemainingDistance, distances.get(nextPosition));
                        }
                        if (nextMoveCount < bestMoves.getOrDefault(nextPositions, Long.MAX_VALUE)) {
                            bestMoves.put(nextPositions, nextMoveCount);
                            queue.add(new State(nextPositions, nextMoveCount, maxRemainingDistance));
                        }
                    }
                }
                total *= minMoveCount;
            }
        }
        return total;
    }

    @Data
    @AllArgsConstructor
    private static class State {
        private List<Coord> positions;
        private long moveCount;
        private int maxRemainingDistance;

        public long getPriority() {
            return moveCount + maxRemainingDistance;
        }
    }
}