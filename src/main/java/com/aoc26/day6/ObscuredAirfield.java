package com.aoc26.day6;

import com.aoc26.util.StringInputParser;

import java.util.*;

public class ObscuredAirfield {

    private static final String PATH = "/day6/input.txt";

    private static Map<String, List<String>> generateAdjacencyList(List<String> lines) {
        Map<String, List<String>> adjacencyList = new HashMap<>();
        for (String line : lines) {
            String[] parts = line.split("-");
            String key = parts[0];
            String list = parts[1];
            List<String> values = new ArrayList<>(Arrays.asList(list.split(",")));
            adjacencyList.put(key, values);
        }

        for (var entry : new ArrayList<>(adjacencyList.entrySet())) {
            for (String value : entry.getValue()) {
                adjacencyList.computeIfAbsent(value, _ -> new ArrayList<>());

                if (!adjacencyList.get(value).contains(entry.getKey())) {
                    adjacencyList.get(value).add(entry.getKey());
                }
            }
        }

        return adjacencyList;
    }

    private static List<String> getCorners(Map<String, List<String>> adjacencyList) {
        List<String> corners = new ArrayList<>();

        for (var entry : adjacencyList.entrySet()) {
            if (entry.getValue().size() == 2) {
                corners.add(entry.getKey());
            }
        }

        return corners;
    }

    private static Map<String, Integer> getDistances(String from, Map<String, List<String>> adjacencyList) {
        Map<String, Integer> distances = new HashMap<>();
        Queue<String> queue = new LinkedList<>();
        queue.add(from);
        distances.put(from, 0);

        while (!queue.isEmpty()) {
            String current = queue.poll();

            for (var adjacency : adjacencyList.get(current)) {
                if (!distances.containsKey(adjacency)) {
                    distances.put(adjacency, distances.get(current) + 1);
                    queue.add(adjacency);
                }
            }
        }

        return distances;
    }

    private static Map<String, int[]> reconstructCoordinates(
            Map<String, List<String>> adjacencyList,
            List<String> corners,
            int n
    ) {
        String a = corners.getFirst();
        Map<String, Integer> distA = getDistances(a, adjacencyList);

        List<String> adjacentCorners = corners.stream()
                .filter(c -> !c.equals(a))
                .filter(c -> distA.get(c) == n - 1)
                .toList();

        String b = adjacentCorners.get(0);
        String c = adjacentCorners.get(1);

        Map<String, Integer> distB = getDistances(b, adjacencyList);
        Map<String, Integer> distC = getDistances(c, adjacencyList);

        Map<String, int[]> coordinates = new HashMap<>();

        for (String node : adjacencyList.keySet()) {
            int da = distA.get(node);
            int db = distB.get(node);
            int dc = distC.get(node);

            int x = (da - db + n - 1) / 2;
            int y = (da - dc + n - 1) / 2;

            coordinates.put(node, new int[]{x, y});
        }

        return coordinates;
    }

    private static int[] transform(int x, int y, int rotation, int n) {
        return switch (rotation) {
            case 0 -> new int[]{x, y};
            case 1 -> new int[]{n - 1 - y, x};
            case 2 -> new int[]{n - 1 - x, n - 1 - y};
            case 3 -> new int[]{y, n - 1 - x};
            case 4 -> new int[]{n - 1 - x, y};
            case 5 -> new int[]{n - 1 - y, n - 1 - x};
            case 6 -> new int[]{x, n - 1 - y};
            case 7 -> new int[]{y, x};
            default -> throw new IllegalArgumentException("Invalid rotation");
        };
    }

    private static int[] findTargetCoordinates(Map<String, int[]> coordinates, int n) {
        String[] nodes = {"1", "2", "3"};
        int[][] known = {
                {47, 30},
                {29, 59},
                {56, 35}
        };

        for (int rotation = 0; rotation < 8; rotation++) {

            int[] p1 = transform(
                    coordinates.get(nodes[0])[0],
                    coordinates.get(nodes[0])[1],
                    rotation,
                    n
            );

            int offsetX = known[0][0] - p1[0];
            int offsetY = known[0][1] - p1[1];

            boolean valid = true;

            for (int i = 1; i < 3; i++) {
                int[] p = transform(
                        coordinates.get(nodes[i])[0],
                        coordinates.get(nodes[i])[1],
                        rotation,
                        n
                );

                if (p[0] + offsetX != known[i][0] ||
                    p[1] + offsetY != known[i][1]) {
                    valid = false;
                    break;
                }
            }

            if (valid) {
                int[] target = transform(coordinates.get("2026")[0], coordinates.get("2026")[1], rotation, n
                );

                return new int[]{
                        target[0] + offsetX,
                        target[1] + offsetY
                };
            }
        }

        return new int[]{-1, -1};
    }

    public static void solve() {
        List<String> lines = StringInputParser.parseToStringList(PATH);

        Map<String, List<String>> adjacencyList = generateAdjacencyList(lines);
        List<String> corners = getCorners(adjacencyList);

        List<Map<String, Integer>> cornerDistances = new ArrayList<>();
        for (var corner : corners) {
            cornerDistances.add(getDistances(corner, adjacencyList));
        }

        for (var key : cornerDistances.getFirst().keySet()) {
            if (Objects.equals(cornerDistances.get(0).get(key), cornerDistances.get(1).get(key)) &&
                Objects.equals(cornerDistances.get(1).get(key), cornerDistances.get(2).get(key)) &&
                Objects.equals(cornerDistances.get(2).get(key), cornerDistances.get(3).get(key))) {
                System.out.println("Answer Part1: " + key);
                break;
            }
        }

        int n = (int) Math.sqrt(adjacencyList.size());

        Map<String, int[]> coordinates = reconstructCoordinates(adjacencyList, corners, n);

        int[] target = findTargetCoordinates(coordinates, n);

        System.out.println("Answer Part2: " + target[0] + ", " + target[1]);
    }
}
