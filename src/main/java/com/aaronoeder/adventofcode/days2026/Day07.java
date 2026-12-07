package com.aaronoeder.adventofcode.days2026;

import com.aaronoeder.adventofcode.AdventDay;
import com.aaronoeder.adventofcode.util.InputUtils;
import com.microsoft.z3.*;

import java.util.Arrays;
import java.util.List;

public class Day07 extends AdventDay {

    // Part 1 could be solved with simple recursion, but part 2 is a mess of equations that only Z3 can untangle...
    @Override
    public Object getAnswer(List<String> lines, Part part) {
        try (Context ctx = new Context()) {
            Solver solver = ctx.mkSolver();

            for (String line : lines) {
                List<Integer> nums = InputUtils.getNums(line);
                String[] words = line.split(" ");

                RealExpr[] coord = createCoord(ctx, words[0]);
                if (line.contains("is at")) {
                    for (int i = 0; i < coord.length; i++) {
                        solver.add(ctx.mkEq(coord[i], ctx.mkReal(nums.get(i))));
                    }
                } else if (line.contains("from")) {
                    RealExpr[] referenceCoord = createCoord(ctx, words[4]);
                    List<Integer> offsets = Arrays.stream(words[2].split(",")).map(Integer::parseInt).toList();
                    for (int i = 0; i < coord.length; i++) {
                        solver.add(ctx.mkEq(coord[i], ctx.mkAdd(referenceCoord[i], ctx.mkReal(offsets.get(i)))));
                    }
                } else if (line.contains("is between")) {
                    RealExpr[] firstReferenceCoord = createCoord(ctx, words[3]);
                    RealExpr[] secondReferenceCoord = createCoord(ctx, words[5]);
                    for (int i = 0; i < coord.length; i++) {
                        solver.add(ctx.mkEq(ctx.mkMul(ctx.mkReal(2), coord[i]),
                                ctx.mkAdd(firstReferenceCoord[i], secondReferenceCoord[i])));
                    }
                }
            }

            solver.check();
            Model model = solver.getModel();
            return formatCoord(model, createCoord(ctx, part == Part.ONE ? "SHOVEL" : "X"));
        }
    }

    private RealExpr[] createCoord(Context ctx, String id) {
        return new RealExpr[] { ctx.mkRealConst(id + "_x"), ctx.mkRealConst(id + "_y") };
    }

    private String formatCoord(Model model, RealExpr[] coord) {
        RatNum x = (RatNum)model.getConstInterp(coord[0]);
        RatNum y = (RatNum)model.getConstInterp(coord[1]);
        return x.toString() + "," + y.toString();
    }
}