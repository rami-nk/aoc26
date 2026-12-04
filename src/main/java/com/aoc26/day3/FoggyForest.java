package com.aoc26.day3;

import com.aoc26.util.StringInputParser;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FoggyForest {

    private static final String PATH = "/day3/input.txt";

    private static List<Integer> getTreePositions(String row) {
        List<Integer> positions = new ArrayList<>();
        for (int i = 0; i < row.length(); i++) {
            if (row.charAt(i) == '#') {
                positions.add(i);
            }
        }

        return positions;
    }

    private static List<Pair> generatePairs(List<Integer> positions) {
        List<Pair> pairs = new ArrayList<>();

        for (int i = 0; i < positions.size(); i++) {
            for (int j = i + 1; j < positions.size(); j++) {
                pairs.add(new Pair(positions.get(i), positions.get(j)));
            }
        }

        return pairs;
    }

    private static int getSquaresInRow(List<Pair> pairs, List<String> rows, int row) {
        int squaresCounter = 0;

        for (var pair : pairs) {
            int size = pair.p2 - pair.p1;
            if ((size + row) > rows.size() - 1) {
                continue;
            }
            var nextRow = rows.get(size + row);
            if (nextRow.charAt(pair.p1) == '#' &&
                nextRow.charAt(pair.p2) == '#') {
                squaresCounter++;
            }
        }
        return squaresCounter;
    }

    private static int countRotatedSquares(List<Position> positions, List<String> rows) {
        Set<Set<Position>> squares = new HashSet<>();

        int height = rows.size();
        int width = rows.getFirst().length();

        for (int i = 0; i < positions.size(); i++) {
            for (int j = i + 1; j < positions.size(); j++) {

                var a = positions.get(i);
                var c = positions.get(j);

                int dx = c.x - a.x;
                int dy = c.y - a.y;

                if (Math.abs(dx) == Math.abs(dy)) {
                    continue;
                }

                int bx2 = a.x + c.x - dy;
                int by2 = a.y + c.y + dx;

                int ex2 = a.x + c.x + dy;
                int ey2 = a.y + c.y - dx;

                if (bx2 % 2 != 0 || by2 % 2 != 0 ||
                    ex2 % 2 != 0 || ey2 % 2 != 0) {
                    continue;
                }

                int bx = bx2 / 2;
                int by = by2 / 2;

                int ex = ex2 / 2;
                int ey = ey2 / 2;

                if (bx < 0 || bx >= width ||
                    ex < 0 || ex >= width ||
                    by < 0 || by >= height ||
                    ey < 0 || ey >= height) {
                    continue;
                }

                if (rows.get(by).charAt(bx) == '#' &&
                    rows.get(ey).charAt(ex) == '#') {

                    squares.add(Set.of(
                            a,
                            c,
                            new Position(bx, by),
                            new Position(ex, ey)
                    ));
                }
            }
        }

        return squares.size();
    }

    public static void solve() {
        List<String> rows = StringInputParser.parseToStringList(PATH);

        int squaresCounter = 0;
        List<Position> allPositions = new ArrayList<>();

        for (int row = 0; row < rows.size(); row++) {
            String currentRow = rows.get(row);

            List<Integer> positions = getTreePositions(currentRow);
            List<Pair> pairs = generatePairs(positions);
            int finalRow = row;
            allPositions.addAll(positions.stream().map(v -> new Position(v, finalRow)).toList());
            int squaresInRow = getSquaresInRow(pairs, rows, row);
            squaresCounter += squaresInRow;
        }

        squaresCounter += countRotatedSquares(allPositions, rows);

        System.out.println(squaresCounter);
    }

    record Pair(int p1, int p2) {
    }

    record Position(int x, int y) {
    }
}
