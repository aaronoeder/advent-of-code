package com.aaronoeder.adventofcode.days2026;

import com.aaronoeder.adventofcode.AdventDay;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day02 extends AdventDay {

    @Override
    public Object getAnswer(List<String> lines, Part part) {
        int index = 0;
        char[] instructions = lines.getFirst().toCharArray();
        if (part == Part.ONE) {
            for (char ch : instructions) {
                index += getDistance(index, ch);
            }
        } else {
            Map<Character, Integer> counts = new HashMap<>();
            for (char ch : instructions) {
                counts.put(ch, 1 + counts.getOrDefault(ch, 0));
            }
            while (!counts.isEmpty()) {
                int maxDistance = 0;
                Character maxChar = null;
                for (Map.Entry<Character, Integer> entry : counts.entrySet()) {
                    char ch = entry.getKey();
                    int distance = getDistance(index, ch);
                    if (distance > maxDistance) {
                        maxDistance = distance;
                        maxChar = ch;
                    }
                }
                index += maxDistance;
                if (counts.get(maxChar) == 1) {
                    counts.remove(maxChar);
                } else {
                    counts.put(maxChar, counts.get(maxChar) - 1);
                }
            }
        }
        return index;
    }

    private static final String PATTERN = "roygbv";
    private int getDistance(int index, char ch) {
        int remainder = PATTERN.indexOf(ch);
        for (int i = 1; i <= 6; i++) {
            if ((index + i) % 6 == remainder) {
                return i;
            }
        }
        return -1;
    }
}