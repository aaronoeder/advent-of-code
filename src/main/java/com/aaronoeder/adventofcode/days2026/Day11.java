package com.aaronoeder.adventofcode.days2026;

import com.aaronoeder.adventofcode.AdventDay;
import com.aaronoeder.adventofcode.util.InputUtils;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class Day11 extends AdventDay {

    @Override
    public Object getAnswer(List<String> lines, Part part) {
        long acc = 2026;

        List<Instruction> instructions = new ArrayList<>();
        for (String line : lines) {
            Function<Long, Boolean> isApplicable = v -> true;
            Function<Long, Long> applicator = null;

            List<Long> nums = InputUtils.getLongNums(line);
            if (line.contains("<")) {
                isApplicable = v -> v < nums.get(1);
            }
            if (line.contains(">")) {
                isApplicable = v -> v > nums.get(1);
            }
            if (line.contains("acc +")) {
                applicator = v -> v + nums.getFirst();
            }
            if (line.contains("- acc")) {
                applicator = v -> nums.getFirst() - v;
            }
            Long threshold = nums.size() > 1 ? nums.get(1) : null;
            instructions.add(new Instruction(isApplicable, applicator, nums.getFirst(), threshold));
        }

        if (part == Part.ONE) {
            for (Instruction instruction : instructions) {
                if (instruction.getIsApplicable().apply(acc)) {
                    acc = instruction.getApplicator().apply(acc);
                }
            }
            return acc;
        } else {
            long totalChange = 0;
            for (Instruction instruction : instructions) {
                totalChange += Math.abs(instruction.getOperand());
            }
            long bound = acc + totalChange;

            Map<Range, Long> ranges = Map.of(new Range(-bound, bound), 1L);
            for (Instruction instruction : instructions) {
                Map<Range, Long> nextRanges = new HashMap<>();
                for (Map.Entry<Range, Long> entry : ranges.entrySet()) {
                    long low = entry.getKey().getLow();
                    long high = entry.getKey().getHigh();
                    long count = entry.getValue();
                    boolean appliesToLow = instruction.getIsApplicable().apply(low);
                    boolean appliesToHigh = instruction.getIsApplicable().apply(high);

                    if (!appliesToLow && !appliesToHigh) {
                        nextRanges.merge(entry.getKey(), count, Long::sum);
                        continue;
                    }
                    if (appliesToLow != appliesToHigh) {
                        long threshold = instruction.getThreshold();
                        if (appliesToLow) {
                            nextRanges.merge(new Range(threshold, high), count, Long::sum);
                            high = threshold - 1;
                        } else {
                            nextRanges.merge(new Range(low, threshold), count, Long::sum);
                            low = threshold + 1;
                        }
                    }

                    long first = instruction.getApplicator().apply(low);
                    long last = instruction.getApplicator().apply(high);
                    nextRanges.merge(new Range(Math.min(first, last), Math.max(first, last)), count, Long::sum);
                }
                ranges = nextRanges;
            }

            long seeds = 0;
            for (Map.Entry<Range, Long> entry : ranges.entrySet()) {
                Range range = entry.getKey();
                if (range.getLow() <= acc && acc <= range.getHigh()) {
                    seeds += entry.getValue();
                }
            }
            return seeds;
        }
    }

    @Data
    @AllArgsConstructor
    private static class Range {
        private long low;
        private long high;
    }

    @Data
    @AllArgsConstructor
    private static class Instruction {
        private Function<Long, Boolean> isApplicable;
        private Function<Long, Long> applicator;
        private long operand;
        private Long threshold;
    }
}