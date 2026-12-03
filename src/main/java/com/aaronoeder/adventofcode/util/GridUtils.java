package com.aaronoeder.adventofcode.util;

import com.aaronoeder.adventofcode.common.Coord;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class GridUtils {
    private GridUtils() {}

    public static Coord getCoordInGridHaving(Character[][] grid, Predicate<Character> evaluator) {
        return getCoordsInGridHaving(grid, evaluator).getFirst();
    }

    public static List<Coord> getCoordsInGridHaving(Character[][] grid, Predicate<Character> evaluator) {
        List<Coord> coords = new ArrayList<>();
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                char ch = grid[i][j];
                if (evaluator.test(ch)) {
                    coords.add(new Coord(i, j));
                }
            }
        }
        return coords;
    }
}