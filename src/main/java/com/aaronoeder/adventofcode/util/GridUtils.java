package com.aaronoeder.adventofcode.util;

import com.aaronoeder.adventofcode.common.Coord;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class GridUtils {
    private GridUtils() {}

    public static <T> Coord getCoordInGridHaving(T[][] grid, Predicate<T> evaluator) {
        return getCoordsInGridHaving(grid, evaluator).getFirst();
    }

    public static <T> List<Coord> getCoordsInGridHaving(T[][] grid, Predicate<T> evaluator) {
        List<Coord> coords = new ArrayList<>();
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                T ch = grid[i][j];
                if (evaluator.test(ch)) {
                    coords.add(new Coord(i, j));
                }
            }
        }
        return coords;
    }
}