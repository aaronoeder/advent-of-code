package com.aaronoeder.adventofcode.days2026;

import com.aaronoeder.adventofcode.AdventDay;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day04 extends AdventDay {

    @Override
    public Object getAnswer(List<String> lines, Part part) {
        int total = 0;
        if (part == Part.ONE) {
            for (String line : lines) {
                total += getMin(line);
            }
        } else {
            String combinedLine = "";
            for (String line : lines) {
                combinedLine += line;
            }
            total += getMin(combinedLine);
        }
        return total;
    }

    private int getMin(String line) {
        for (int i = 1; i <= line.length(); i++) {
            List<String> substrings = getSubstringsWithLength(line, i);

            boolean valid = true;
            for (int j = 0; j < i; j++) {
                Set<Character> nonQuestionMarks = new HashSet<>();
                for (String substring : substrings) {
                    char ch = substring.toCharArray()[j];
                    if (ch != '?') {
                        nonQuestionMarks.add(ch);
                    }
                }
                if (nonQuestionMarks.size() > 1) {
                    valid = false;
                    break;
                }
            }
            if (valid) {
                return i;
            }
        }
        return -1;
    }

    private List<String> getSubstringsWithLength(String line, int length) {
        List<String> substrings = new ArrayList<>();

        String cur = "";
        char[] arr = line.toCharArray();
        for (int i = 0; i < arr.length; i++) {
            cur += arr[i];
            if (cur.length() == length) {
                substrings.add(cur);
                cur = "";
            }
        }
        if (cur.length() > 0) {
            while (cur.length() < length) {
                cur += "?";
            }
            substrings.add(cur);
        }
        return substrings;
    }
}