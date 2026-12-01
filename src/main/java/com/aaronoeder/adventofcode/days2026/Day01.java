package com.aaronoeder.adventofcode.days2026;

import com.aaronoeder.adventofcode.AdventDay;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day01 extends AdventDay {

    @Override
    public Object getAnswer(List<String> lines, Part part) {
        List<Integer> ids = lines.stream().map(Integer::parseInt).toList();
        Map<Integer, Integer> counts = new HashMap<>();
        for (int id : ids) {
            counts.put(id, 1 + counts.getOrDefault(id, 0));
        }

        int i = getNextBest(counts, part);
        counts.remove(i);
        int j = getNextBest(counts, part);
        counts.remove(j);
        int k = getNextBest(counts, part);

        return i * j * k;
    }

    private int getNextBest(Map<Integer, Integer> counts, Part part) {
        int bestValue = 0;
        int bestCount = part == Part.ONE ? 0 : Integer.MAX_VALUE;
        for (Map.Entry<Integer, Integer> entry : counts.entrySet()) {
            if ((part == Part.ONE && entry.getValue() > bestCount) || (part == Part.TWO && entry.getValue() < bestCount)) {
                bestValue = entry.getKey();
                bestCount = entry.getValue();
            }
        }
        return bestValue;
    }
}