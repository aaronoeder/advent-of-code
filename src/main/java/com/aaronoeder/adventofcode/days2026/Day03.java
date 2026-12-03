package com.aaronoeder.adventofcode.days2026;

import com.aaronoeder.adventofcode.AdventDay;
import com.aaronoeder.adventofcode.common.Coord;
import com.aaronoeder.adventofcode.util.GridUtils;
import com.aaronoeder.adventofcode.util.InputUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Day03 extends AdventDay {

    @Override
    public Object getAnswer(List<String> lines, Part part) {
        Character[][] grid = InputUtils.loadLinesIntoGrid(lines);
        List<Coord> trees = GridUtils.getCoordsInGridHaving(grid, ch -> ch == '#');
        List<List<Coord>> results = new ArrayList<>();
        populateResults(results, new ArrayList<>(), trees, part);
        return results.size();
    }

    private void populateResults(List<List<Coord>> results, List<Coord> squareCoords, List<Coord> trees, Part part) {
        if (squareCoords.size() == 4) {
            sortCoords(squareCoords);
            if (!results.contains(squareCoords)) {
                results.add(squareCoords);
            }
        } else {
            if (squareCoords.size() == 0) { // Pick first corner
                for (Coord coord : trees) {
                    populateResults(results, buildUpdatedSquareCoords(squareCoords, coord), trees, part);
                }
            } else if (squareCoords.size() ==  1) { // Pick second corner
                Coord first = squareCoords.get(0);
                for (Coord coord : trees) {
                    if (squareCoords.contains(coord)) {
                        continue;
                    }
                    if (part == Part.TWO || coord.getRow() == first.getRow()) {
                        populateResults(results, buildUpdatedSquareCoords(squareCoords, coord), trees, part);
                    }
                }
            } else { // Pick remaining corners
                Coord prevPrev = squareCoords.get(squareCoords.size() - 2);
                Coord prev = squareCoords.get(squareCoords.size() - 1);

                int rowDiff = prev.getRow() - prevPrev.getRow();
                int colDiff = prev.getCol() - prevPrev.getCol();

                for (Coord coord : trees) {
                    int coordRowDiff = coord.getRow() - prev.getRow();
                    int coordColDiff = coord.getCol() - prev.getCol();

                    if (colDiff == coordRowDiff && rowDiff == -coordColDiff) {
                        populateResults(results, buildUpdatedSquareCoords(squareCoords, coord), trees, part);
                    }
                }
            }
        }
    }
    
    private List<Coord> buildUpdatedSquareCoords(List<Coord> squareCoords, Coord coord) {
        List<Coord> updatedSquareCoords = new ArrayList<>(squareCoords);
        updatedSquareCoords.add(coord);
        return updatedSquareCoords;
    }

    private void sortCoords(List<Coord> coords) {
        Collections.sort(coords, (c1, c2) -> {
            if (c1.getRow() != c2.getRow()) {
                return c1.getRow() - c2.getRow();
            }
            return c1.getCol() - c2.getCol();
        });
    }
}