package com.aoc26.day10;

import com.aoc26.util.StringInputParser;

import java.util.*;

public class IcyExpanse {

    private static final int[][] NEIGHBOURS = new int[][] {
            new int[] { 0, 1 },
            new int[] { 0, -1 },
            new int[] { 1, 0 },
            new int[] { -1, 0 },
    };

    private static final String PATH = "/day10/input.txt";

    public static void solve() {
        String input = StringInputParser.parseToString(PATH);

        String[] mazesStrings = input.split("\\R{2,}");

        List<Long> stepCounts = new ArrayList<>();
        List<Long> stepCounts2 = new ArrayList<>();
        for (String mazeString : mazesStrings) {
            char[][] maze = mazeString.lines().map(String::toCharArray).toArray(char[][]::new);

            List<List<Integer>> roboterPositions = getRoboterPositions(maze);

            long stepCount = 0;
            for (var roboterPosition : roboterPositions) {
                stepCount += getShortestPathTo(roboterPosition.getFirst(), roboterPosition.get(1), maze, 'S');
            }
            stepCounts2.add((long)broadcastAStar(roboterPositions, maze));
            // 39009484800
            // 354779136
            System.out.println(stepCount);
            stepCounts.add(stepCount);
        }
        long result = stepCounts.stream().reduce((a, b) -> a*b).orElse(0L);
        long result2 = stepCounts2.stream().reduce((a, b) -> a*b).orElse(0L);
        System.out.println("Answer Part1: " + result);
        System.out.println("Answer Part2: " + result2);
    }

    private static List<List<Integer>> getRoboterPositions(char[][] maze) {
        List<List<Integer>> roboterPositions = new ArrayList<>();
        for (int y = 0; y < maze.length; y++) {
            for (int x = 0; x < maze[y].length; x++) {
                if (maze[y][x] == '@') roboterPositions.add(new ArrayList<>(List.of(x, y)));
            }
        }
        return  roboterPositions;
    }

    private static int getShortestPathTo(int x, int y, char[][] maze, char target) {
        ArrayDeque<List<Integer>> queue = new ArrayDeque<>();
        queue.offer(List.of(x, y, 0));
        Set<String> visited = new HashSet<>();
        visited.add(y + "," + x);

        while (!queue.isEmpty()) {
            List<Integer> vals = queue.poll();
            x = vals.getFirst();
            y = vals.get(1);
            int distance = vals.get(2);

            if (maze[y][x] == target) {
                return distance;
            }

            for (var neighbours : NEIGHBOURS) {
                int newX = x + neighbours[0];
                int newY = y + neighbours[1];

                if (newX >= 0 && newX < maze[0].length && newY >=0 && newY < maze.length &&
                    !visited.contains(newY + "," + newX) && maze[newY][newX] != '#') {
                    visited.add(newY + "," + newX);
                    queue.offer(List.of(newX, newY, distance + 1));
                }
            }
        }

        return -1;
    }

    record Room(int[][] step, boolean[] shelter) {}

    private static int broadcastAStar(List<List<Integer>> robots, char[][] maze) {
        int k = robots.size();
        Room[] comp = new Room[k];
        int[][] dist = new int[k][];
        int[] size = new int[k];
        double product = 1;
        for (int i = 0; i < k; i++) {
            comp[i] = buildCompartment(robots.get(i).get(0), robots.get(i).get(1), maze);
            dist[i] = distanceToShelter(comp[i]);
            size[i] = comp[i].step().length;
            product *= size[i];
            if (dist[i][0] == Integer.MAX_VALUE) return -1;
        }
        assert(!(product >= Long.MAX_VALUE));

        int[] cur = new int[k];
        int[] next = new int[k];
        long start = encode(cur, size);

        PriorityQueue<long[]> open = new PriorityQueue<>(
                Comparator.<long[]>comparingLong(e -> e[0]).thenComparingLong(e -> -e[1]));
        Map<Long, Integer> bestG = new HashMap<>();

        bestG.put(start, 0);
        open.add(new long[]{heuristic(cur, dist), 0, start});

        while (!open.isEmpty()) {
            long[] e = open.poll();
            int g = (int) e[1];
            long key = e[2];
            if (g > bestG.get(key)) continue;

            decode(key, size, cur);

            boolean done = true;
            for (int i = 0; i < k && done; i++) done = comp[i].shelter()[cur[i]];
            if (done) return g;

            for (int d = 0; d < NEIGHBOURS.length; d++) {
                for (int i = 0; i < k; i++) next[i] = comp[i].step()[cur[i]][d];
                long nk = encode(next, size);
                int ng = g + 1;
                Integer old = bestG.get(nk);
                if (old == null || ng < old) {
                    bestG.put(nk, ng);
                    open.add(new long[]{ng + heuristic(next, dist), ng, nk});
                }
            }
        }
        return -1;
    }

    private static int heuristic(int[] loc, int[][] dist) {
        int h = 0;
        for (int i = 0; i < loc.length; i++) h = Math.max(h, dist[i][loc[i]]);
        return h;
    }

    private static int[] distanceToShelter(Room c) {
        int m = c.step().length;
        int[] dist = new int[m];
        Arrays.fill(dist, Integer.MAX_VALUE);
        ArrayDeque<Integer> q = new ArrayDeque<>();
        for (int l = 0; l < m; l++) {
            if (c.shelter()[l]) {
                dist[l] = 0;
                q.add(l);
            }
        }
        while (!q.isEmpty()) {
            int l = q.poll();
            for (int d = 0; d < NEIGHBOURS.length; d++) {
                int n = c.step()[l][d];
                if (dist[n] == Integer.MAX_VALUE) {
                    dist[n] = dist[l] + 1;
                    q.add(n);
                }
            }
        }
        return dist;
    }

    private static Room buildCompartment(int sx, int sy, char[][] maze) {
        int width = maze[0].length;
        Map<Integer, Integer> idx = new HashMap<>();
        List<Integer> cells = new ArrayList<>();
        ArrayDeque<Integer> q = new ArrayDeque<>();

        int s = sy * width + sx;
        idx.put(s, 0);
        cells.add(s);
        q.add(s);
        while (!q.isEmpty()) {
            int c = q.poll(), x = c % width, y = c / width;
            for (int[] d : NEIGHBOURS) {
                int nx = x + d[0], ny = y + d[1];
                if (!open(nx, ny, maze)) continue;
                int nc = ny * width + nx;
                if (!idx.containsKey(nc)) {
                    idx.put(nc, cells.size());
                    cells.add(nc);
                    q.add(nc);
                }
            }
        }

        int m = cells.size();
        int[][] step = new int[m][NEIGHBOURS.length];
        boolean[] shelter = new boolean[m];
        for (int l = 0; l < m; l++) {
            int c = cells.get(l), x = c % width, y = c / width;
            shelter[l] = maze[y][x] == 'S';
            for (int d = 0; d < NEIGHBOURS.length; d++) {
                int nx = x + NEIGHBOURS[d][0], ny = y + NEIGHBOURS[d][1];
                step[l][d] = open(nx, ny, maze) ? idx.get(ny * width + nx) : l;
            }
        }
        return new Room(step, shelter);
    }

    private static boolean open(int x, int y, char[][] maze) {
        return y >= 0 && y < maze.length && x >= 0 && x < maze[y].length && maze[y][x] != '#';
    }

    private static long encode(int[] loc, int[] size) {
        long key = 0;
        for (int i = 0; i < loc.length; i++) key = key * size[i] + loc[i];
        return key;
    }

    private static void decode(long key, int[] size, int[] out) {
        for (int i = out.length - 1; i >= 0; i--) {
            out[i] = (int) (key % size[i]);
            key /= size[i];
        }
    }
}
