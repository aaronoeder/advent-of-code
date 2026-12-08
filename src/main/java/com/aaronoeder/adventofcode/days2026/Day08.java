package com.aaronoeder.adventofcode.days2026;

import com.aaronoeder.adventofcode.AdventDay;
import com.aaronoeder.adventofcode.util.InputUtils;

import java.util.List;

public class Day08 extends AdventDay {

    @Override
    public Object getAnswer(List<String> lines, Part part) {
        String seed = lines.get(0).split(" ")[1];
        long start = (part == Part.TWO ? 100000000000000L : 0) + InputUtils.getNums(lines.get(1)).getFirst();
        int length = InputUtils.getNums(lines.get(2)).getFirst();

        String pass = "";
        for (long i = start; i < start + length; i++) {
            pass += getPassCharacterAt(seed, i);
        }
        return pass;
    }

    private char getPassCharacterAt(String seed, long i) {
        if (i <= seed.length()) {
            return seed.charAt((int)(i - 1));
        } else {
            // Find where our desired character was copied from
            // And repeat recursively until we get to one of the characters in the original seed
            long charsNeeded = i - seed.length();
            long stepsNeeded = getStepsNeededToReachLength(charsNeeded);
            long offset = stepsNeeded * (stepsNeeded + 1) / 2 - charsNeeded;
            return getPassCharacterAt(seed, stepsNeeded + offset);
        }
    }

    // First step adds 1 char, second step adds 2 chars, third step adds 3 chars, etc.
    // To get n chars, we need to find the value x such that x(x+1)/2 >= n
    // Comes from the fact that 1 + 2 + ... + x = x(x+1)/2
    private long getStepsNeededToReachLength(long n) {
        long steps = 0;
        while (steps * (steps + 1) / 2 < n) {
            steps++;
        }
        return steps;
    }
}