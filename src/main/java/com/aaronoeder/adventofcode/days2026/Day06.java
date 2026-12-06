package com.aaronoeder.adventofcode.days2026;

import com.aaronoeder.adventofcode.AdventDay;
import com.aaronoeder.adventofcode.common.Coord;
import com.aaronoeder.adventofcode.util.GridUtils;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.*;

public class Day06 extends AdventDay {

    @Override
    public Object getAnswer(List<String> lines, Part part) {
        List<Light> lights = parseLights(lines);
        String[][] arr = buildArray(lights);

        if (part == Part.ONE) {
            return arr[arr.length / 2][arr.length / 2];
        }

        String[][] correctArr = null;
        for (int i = 0; i < 3; i++) {
            // Check with no flips
            if (hasCorrectCoordinates(arr)) {
                correctArr = arr;
                break;
            }

            // Check flipped horizontally
            String[][] flippedHorizontallyArr = flipArrayHorizontally(arr);
            if (hasCorrectCoordinates(flippedHorizontallyArr)) {
                correctArr = flippedHorizontallyArr;
                break;
            }

            // Check flipped vertically
            String[][] flippedVerticallyArr = flipArrayVertically(arr);
            if (hasCorrectCoordinates(flippedVerticallyArr)) {
                correctArr = flippedVerticallyArr;
                break;
            }

            arr = rotateArrayClockwise(arr);
        }

        Coord actualLight1 = GridUtils.getCoordInGridHaving(correctArr, s -> s.equals("1"));
        Coord actualTargetLight = GridUtils.getCoordInGridHaving(correctArr, s -> s.equals(TARGET_LIGHT_ID));
        int row = LIGHT_1.getRow() + (actualTargetLight.getRow() - actualLight1.getRow());
        int col = LIGHT_1.getCol() + (actualTargetLight.getCol() - actualLight1.getCol());

        return row + "," + col;
    }

    @Data
    @AllArgsConstructor
    private static class Light {
        private String id;
        private Set<String> neighborIds;
    }

    private List<Light> parseLights(List<String> lines) {
        Set<String> nodes = new HashSet<>();
        Map<String, Set<String>> neighbors = new HashMap<>();
        for (String line : lines) {
            String[] elems = line.split("-");

            String node = elems[0];
            nodes.add(node);
            for (String neighbor : elems[1].split(",")) {
                if (!neighbors.containsKey(node)) {
                    neighbors.put(node, new HashSet<>());
                }
                if (!neighbors.containsKey(neighbor)) {
                    neighbors.put(neighbor, new HashSet<>());
                }
                nodes.add(neighbor);
                neighbors.get(node).add(neighbor);
                neighbors.get(neighbor).add(node);
            }
        }

        List<Light> lights = new ArrayList<>();
        for (String node : nodes) {
            lights.add(new Light(node, neighbors.get(node)));
        }
        return lights;
    }

    private String[][] buildArray(List<Light> lights) {
        int len = (int)Math.sqrt(lights.size());
        String[][] arr = new String[len][len];

        List<Light> corners = lights.stream()
                .filter(light -> light.getNeighborIds().size() == 2)
                .toList();

        int i = 0;
        int j = 0;
        Light cur = corners.getFirst();
        Set<String> placed = new HashSet<>();

        while (i < len && j < len) {
            arr[i][j] = cur.getId();
            placed.add(cur.getId());

            if (j < len - 1) {
                j++;
            } else {
                i++;
                j = 0;
                String placedIdAbove = arr[i - 1][j];
                cur = lights.stream().filter(l -> l.getId().equals(placedIdAbove)).findFirst().orElse(null);
            }

            // Determine if next position is a corner or side (these require a certain number of neighbors)
            boolean isCorner = (i == 0 && j == len - 1) || (i == len - 1 && j == 0) || (i == len - 1 && j == len - 1);
            boolean isSide = !isCorner && (i == 0 || i == len - 1 || j == 0 || j == len - 1);

            int bestConnections = 0;
            Light best = null;
            for (String neighborId : cur.getNeighborIds()) {
                if (placed.contains(neighborId)) {
                    continue;
                }

                Light neighbor = lights.stream().filter(l -> l.getId().equals(neighborId)).findFirst().orElse(null);
                int neighborNeighborCount = neighbor.getNeighborIds().size();

                if (isCorner && neighborNeighborCount != 2) {
                    continue;
                }
                if (isSide && neighborNeighborCount != 3) {
                    continue;
                }
                if (!isCorner && !isSide && neighborNeighborCount != 4) {
                    continue;
                }

                int connections = 0;
                boolean valid = true;
                for (String neighborNeighborId : neighbor.getNeighborIds()) {
                    if (placed.contains(neighborNeighborId)) {
                        if (!getNeighborsInArray(arr, i, j).contains(neighborNeighborId)) {
                            valid = false;
                        } else {
                            connections++;
                        }
                    }
                }
                if (valid && connections > bestConnections) {
                    bestConnections = connections;
                    best = neighbor;
                }
            }
            cur = best;
        }
        return arr;
    }

    private List<String> getNeighborsInArray(String[][] arr, int i, int j) {
        List<String> neighborsInArray = new ArrayList<>();

        int len = arr.length;
        if (i > 0) { // North
            neighborsInArray.add(arr[i - 1][j]);
        }
        if (i < len - 1) { // South
            neighborsInArray.add(arr[i + 1][j]);
        }
        if (j > 0) { // West
            neighborsInArray.add(arr[i][j - 1]);
        }
        if (j < len - 1) { // East
            neighborsInArray.add(arr[i][j + 1]);
        }
        return neighborsInArray;
    }

    private String[][] rotateArrayClockwise(String[][] arr) {
        int len = arr.length;
        String[][] rotated = new String[len][len];
        for (int i = 0; i < len; i++) {
            for (int j = 0; j < len; j++) {
                rotated[i][j] = arr[len - j - 1][i];
            }
        }
        return rotated;
    }

    private String[][] flipArrayHorizontally(String[][] arr) {
        int len = arr.length;
        String[][] flipped = new String[len][len];
        for (int i = 0; i < len; i++) {
            for (int j = 0; j < len; j++) {
                flipped[i][j] = arr[i][len - j - 1];
            }
        }
        return flipped;
    }

    private String[][] flipArrayVertically(String[][] arr) {
        int len = arr.length;
        String[][] flipped = new String[len][len];
        for (int i = 0; i < len; i++) {
            for (int j = 0; j < len; j++) {
                flipped[i][j] = arr[len - i - 1][j];
            }
        }
        return flipped;
    }

    private static final Coord LIGHT_1 = new Coord(47, 30);
    private static final Coord LIGHT_2 = new Coord(29, 59);
    private static final Coord LIGHT_3 = new Coord(56, 35);
    private static final String TARGET_LIGHT_ID = "2026";

    private boolean hasCorrectCoordinates(String[][] arr) {
        Coord actualLight1 = GridUtils.getCoordInGridHaving(arr, s -> s.equals("1"));
        Coord actualLight2 = GridUtils.getCoordInGridHaving(arr, s -> s.equals("2"));
        Coord actualLight3 = GridUtils.getCoordInGridHaving(arr, s -> s.equals("3"));

        if (!getDelta(LIGHT_1, LIGHT_2).equals(getDelta(actualLight1, actualLight2))) {
            return false;
        }
        if (!getDelta(LIGHT_1, LIGHT_3).equals(getDelta(actualLight1, actualLight3))) {
            return false;
        }
        return true;
    }

    private Coord getDelta(Coord c1, Coord c2) {
        return new Coord(c1.getRow() - c2.getRow(), c1.getCol() - c2.getCol());
    }
}