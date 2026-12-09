package com.aoc26.day7;

import com.aoc26.util.StringInputParser;

import java.util.*;

public class LavaFlows {
    private static final String PATH = "/day7/input.txt";
    private static final double EPSILON = 1e-10;

    private static Object parseLine(String line) {
        if (line.contains("at")) {
            String[] values = line.split("at")[1].trim().split(",");
            return new Position(Integer.parseInt(values[0]), Integer.parseInt(values[1]));
        } else if (line.contains("between")) {
            String[] literates = line.split("between")[1].trim().split("and");
            return new Between(literates[0].trim(), literates[1].trim());
        } else if (line.contains("from")) {
            String[] splits = line.split(" ");
            String[] offsets = splits[2].split(",");
            return new From(Integer.parseInt(offsets[0]), Integer.parseInt(offsets[1]), splits[4]);
        }

        return null;
    }

    private static Position solveForShovel(String input, Map<String, String> entryMap) {
        var command = parseLine(input);

        if (command instanceof Position(int x, int y)) {
            return new Position(x, y);
        } else if (command instanceof From(int xOffset, int yOffset, String from)) {
            var position = solveForShovel(entryMap.get(from), entryMap);
            return new Position(position.x + xOffset, position.y + yOffset);
        } else if (command instanceof Between(String left, String right)) {
            var positionLeft = solveForShovel(entryMap.get(left), entryMap);
            var positionRight = solveForShovel(entryMap.get(right), entryMap);
            return new Position((positionLeft.x + positionRight.x) / 2, (positionLeft.y + positionRight.y) / 2);
        }

        return null;
    }

    public static void solve() {
        List<String> lines = StringInputParser.parseToStringList(PATH);

        Map<String, String> entryMap = new HashMap<>();
        for (String line : lines) {
            entryMap.put(line.split(" ")[0], line);
        }

        var position = solveForShovel(entryMap.get("SHOVEL"), entryMap);
        System.out.println("Answer Part1: " + "x=" + position.x + ", y=" + position.y);

        Map<String, Integer> m = new HashMap<>();

        List<String> relevantLines = getRelevantLines(lines, "X");

        for (String line : relevantLines) {
            for (String literal : getMentionedLiterals(line)) {
                m.computeIfAbsent(literal, _ -> m.size());
            }
        }

        int n = m.size();
        int equations = relevantLines.size();

        double[][] values_x = new double[equations][n];
        double[] results_x = new double[equations];

        double[][] values_y = new double[equations][n];
        double[] results_y = new double[equations];

        for (int row = 0; row < relevantLines.size(); row++) {
            var line = relevantLines.get(row);
            var literal = line.split(" ")[0];

            var command = parseLine(line);

            if (command instanceof Position(int x, int y)) {
                values_x[row][m.get(literal)] = 1;
                values_y[row][m.get(literal)] = 1;
                results_x[row] = x;
                results_y[row] = y;

            } else if (command instanceof From(int xOffset, int yOffset, String from)) {

                int fromIndex = m.get(from);

                values_x[row][m.get(literal)] = 1;
                values_x[row][fromIndex] = -1;

                values_y[row][m.get(literal)] = 1;
                values_y[row][fromIndex] = -1;

                results_x[row] = xOffset;
                results_y[row] = yOffset;

            } else if (command instanceof Between(String left, String right)) {
                // l.x = (left.x + right.x) / 2 -> 2*l.x - left.x - right.x

                values_x[row][m.get(literal)] = 2;
                values_x[row][m.get(left)] = -1;
                values_x[row][m.get(right)] = -1;

                values_y[row][m.get(literal)] = 2;
                values_y[row][m.get(left)] = -1;
                values_y[row][m.get(right)] = -1;

                results_x[row] = 0;
                results_y[row] = 0;
            }
        }

        var solutionX = solveLinearSystem(values_x, results_x);
        var solutionY = solveLinearSystem(values_y, results_y);

        var x = getUniqueValue(solutionX, m.get("X"));
        var y = getUniqueValue(solutionY, m.get("X"));

        System.out.println("Answer Part2: " + "x=" + x + " y=" + y);
    }

    // linear equation
    // QRVB is between PHJDF and KBH -> QRVB.x = (PHJDF.x + KHB.x) / 2 && QRVB.y = (PHJDF.y + KHB.y) / 2
    // KJVT is -54,-10 from PHJDF    -> KJVT.x = PHJDF.x -54 && KJVT.y = PHJDF.y - 10

    private static List<String> getRelevantLines(
            List<String> lines,
            String target
    ) {
        Map<String, List<String>> variableToEquations = new HashMap<>();

        for (String line : lines) {
            for (String literal : getMentionedLiterals(line)) {
                variableToEquations
                        .computeIfAbsent(literal, k -> new ArrayList<>())
                        .add(line);
            }
        }

        Set<String> visitedVariables = new HashSet<>();
        Set<String> relevantLines = new LinkedHashSet<>();

        Queue<String> queue = new ArrayDeque<>();
        queue.add(target);

        while (!queue.isEmpty()) {
            String current = queue.poll();

            if (!visitedVariables.add(current)) {
                continue;
            }

            for (String line : variableToEquations.getOrDefault(
                    current, List.of()
            )) {
                if (relevantLines.add(line)) {
                    for (String literal : getMentionedLiterals(line)) {
                        queue.add(literal);
                    }
                }
            }
        }

        return new ArrayList<>(relevantLines);
    }

    private static List<String> getMentionedLiterals(String line) {
        String literal = line.split(" ")[0];

        if (line.contains("from")) {
            return List.of(
                    literal,
                    line.split("from")[1].trim()
            );
        }

        if (line.contains("between")) {
            String[] parts = line.split("between")[1]
                    .trim()
                    .split(" and ");

            return List.of(literal, parts[0].trim(), parts[1].trim());
        }

        if (line.contains("at")) {
            return List.of(literal);
        }

        return List.of();
    }

    record Position(int x, int y) {
    }

    record From(int xOffset, int yOffset, String from) {
    }

    record Between(String left, String right) {
    }
    record LinearSolution(
            double[][] rref,
            double[] result,
            List<Integer> pivotColumns,
            List<Integer> freeColumns,
            boolean consistent
    ) {}

    private static LinearSolution solveLinearSystem(
            double[][] A,
            double[] b
    ) {
        int rows = A.length;
        int cols = A[0].length;

        double[][] M = new double[rows][cols + 1];

        for (int i = 0; i < rows; i++) {
            System.arraycopy(A[i], 0, M[i], 0, cols);
            M[i][cols] = b[i];
        }

        List<Integer> pivots = new ArrayList<>();
        int pivotRow = 0;

        for (int col = 0; col < cols && pivotRow < rows; col++) {

            int max = pivotRow;

            for (int i = pivotRow + 1; i < rows; i++) {
                if (Math.abs(M[i][col]) > Math.abs(M[max][col])) {
                    max = i;
                }
            }

            if (Math.abs(M[max][col]) < EPSILON) {
                continue;
            }

            double[] temp = M[pivotRow];
            M[pivotRow] = M[max];
            M[max] = temp;

            double pivot = M[pivotRow][col];

            for (int j = col; j <= cols; j++) {
                M[pivotRow][j] /= pivot;
            }

            for (int i = 0; i < rows; i++) {
                if (i == pivotRow) continue;

                double factor = M[i][col];

                for (int j = col; j <= cols; j++) {
                    M[i][j] -= factor * M[pivotRow][j];
                }
            }

            pivots.add(col);
            pivotRow++;
        }

        for (int i = 0; i < rows; i++) {
            boolean zeroRow = true;

            for (int j = 0; j < cols; j++) {
                if (Math.abs(M[i][j]) > EPSILON) {
                    zeroRow = false;
                    break;
                }
            }

            if (zeroRow && Math.abs(M[i][cols]) > EPSILON) {
                return new LinearSolution(
                        M, new double[cols], pivots, List.of(), false
                );
            }
        }

        Set<Integer> pivotSet = new HashSet<>(pivots);
        List<Integer> free = new ArrayList<>();

        for (int col = 0; col < cols; col++) {
            if (!pivotSet.contains(col)) {
                free.add(col);
            }
        }

        return new LinearSolution(
                M, new double[cols], pivots, free, true
        );
    }
    public static OptionalDouble getUniqueValue(
            LinearSolution solution,
            int variable
    ) {
        if (!solution.consistent()) {
            return OptionalDouble.empty();
        }

        int pivotRow = solution.pivotColumns().indexOf(variable);

        if (pivotRow == -1) {
            return OptionalDouble.empty();
        }

        double[][] M = solution.rref();
        int rhs = M[pivotRow].length - 1;

        for (int free : solution.freeColumns()) {
            if (Math.abs(M[pivotRow][free]) > EPSILON) {
                return OptionalDouble.empty();
            }
        }

        return OptionalDouble.of(M[pivotRow][rhs]);
    }
}
