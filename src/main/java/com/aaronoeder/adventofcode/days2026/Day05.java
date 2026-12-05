package com.aaronoeder.adventofcode.days2026;

import com.aaronoeder.adventofcode.AdventDay;
import com.aaronoeder.adventofcode.util.InputUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public class Day05 extends AdventDay {

    // Make sure to run with larger stack size (ex: -Xss4m), otherwise Java throws StackOverflowException due to perceived infinite recursion...
    @Override
    public Object getAnswer(List<String> lines, Part part) {
        List<Function<Integer, Integer>> actions = parseActions(lines.getFirst());
        Set<Integer> results = new HashSet<>();
        populateResults(actions, results, 0, 0, part);
        return results.stream().reduce(0, Integer::sum);
    }

    private List<Function<Integer, Integer>> parseActions(String line) {
        List<Function<Integer, Integer>> actions = new ArrayList<>();
        String[] elems = line.split(" ");
        for (String elem : elems) {
            List<Integer> args = InputUtils.getNums(elem);
            if (elem.contains("*")) {
                actions.add(x -> mult(x, args.get(0)));
            } else if (elem.contains("/")) {
                actions.add(x -> div(x, args.get(0)));
            } else if (elem.contains("->")) {
                actions.add(x -> replace(x, args.get(0), args.get(1)));
            } else if (elem.contains("oct")) {
                actions.add(x -> oct(x));
            } else if (elem.contains("bksp")) {
                actions.add(x -> backspace(x));
            } else {
                actions.add(x -> append(x, args.get(0)));
            }
        }
        return actions;
    }

    private void populateResults(List<Function<Integer, Integer>> actions, Set<Integer> results, int cur, int buttonsClicked, Part part) {
        if (part == Part.ONE && buttonsClicked == 3) {
            results.add(cur);
            return;
        }
        if (part == Part.TWO) {
            results.add(cur);
        }
        for (Function<Integer, Integer> action : actions) {
            applyAction(actions, results, cur, buttonsClicked, part, action);
        }
    }

    private void applyAction(List<Function<Integer, Integer>> actions, Set<Integer> results, int cur, int buttonsClicked, Part part, Function<Integer, Integer> action) {
        int newCur = action.apply(cur);
        if (part == Part.TWO && (newCur > 9999 || results.contains(newCur))) {
            return;
        }
        populateResults(actions, results, newCur, buttonsClicked + 1, part);
    }

    private int append(int x, int a) {
        return Integer.parseInt(String.valueOf(x) + a);
    }

    private int mult(int x, int a) {
        return x * a;
    }

    private int div(int x, int a) {
        return x / a;
    }

    private int replace(int x, int a, int b) {
        String s = String.valueOf(x);
        return Integer.parseInt(s.replace(String.valueOf(a), String.valueOf(b)));
    }

    private int oct(int x) {
        return Integer.parseInt(Integer.toOctalString(x));
    }

    private int backspace(int x) {
        if (x < 10) {
            return 0;
        }
        String s = String.valueOf(x);
        return Integer.parseInt(s.substring(0, s.length() - 1));
    }
}