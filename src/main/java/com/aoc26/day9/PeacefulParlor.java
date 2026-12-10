package com.aoc26.day9;

import com.aoc26.util.StringInputParser;

import java.util.*;

public class PeacefulParlor {
    private static final String PATH = "/day9/input.txt";

    public static void solve() {
        String input = StringInputParser.parseToString(PATH);

        Motherboard motherboard = new Motherboard(input);
        System.out.println("Before:");
        System.out.println(motherboard);

        int repairedTiles = repairBrokenTiles(motherboard);
        while (repairedTiles != 0) {
            repairedTiles = repairBrokenTiles(motherboard);
        }

        System.out.println("After:");
        System.out.println(motherboard);

        System.out.println(calculateCost(motherboard));
    }

    private static long calculateCost(Motherboard motherboard) {
        long cost = 0;
        for (var pos : motherboard.positions()) {
            if (motherboard.get(pos) == '#' || motherboard.get(pos) == '.') continue;
            long baseCost = motherboard.getBaseCost(pos);
            long positionFactor = (pos.row() + 1) + pos.col() * 1000L;
            cost += baseCost * positionFactor;
        }
        return cost;
    }

    private static int repairBrokenTiles(Motherboard motherboard) {
        Map<Position, Character> repairs = new HashMap<>();

        for (Position pos : motherboard.positions()) {
            if (motherboard.get(pos) != '.') continue;

            resolve(pos, motherboard).ifPresent(tile -> repairs.put(pos, tile));
        }

        repairs.forEach(motherboard::set);
        return repairs.size();
    }

    private static Optional<Character> resolve(Position pos, Motherboard motherboard) {
        Set<Direction> possibleDirections = getPossibleDirections(pos, motherboard);

        Set<Direction> forcedDirections = getForcedDirections(pos, motherboard);

        if (forcedDirections.size() == 2) {
            return Optional.of(getTile(forcedDirections));
        }

        if (possibleDirections.size() == 2) {
            return Optional.of(getTile(possibleDirections));
        }

        return Optional.empty();
    }

    private static Set<Direction> getPossibleDirections(Position pos, Motherboard motherboard) {
        Set<Direction> possible = EnumSet.noneOf(Direction.class);

        for (Direction direction : Direction.values()) {
            Position neighbour = pos.move(direction);

            if (!motherboard.contains(neighbour)) continue;

            char neighbourTile = motherboard.get(neighbour);

            if (neighbourTile == '.') {
                possible.add(direction);
                continue;
            }

            Set<Direction> neighbourConnections = getConnections(neighbourTile);

            if (neighbourConnections.contains(direction.opposite())) {
                possible.add(direction);
            }
        }

        return possible;
    }

    private static Set<Direction> getForcedDirections(Position pos, Motherboard motherboard) {
        Set<Direction> forced = EnumSet.noneOf(Direction.class);

        for (Direction direction : Direction.values()) {
            Position neighbour = pos.move(direction);

            if (!motherboard.contains(neighbour)) continue;

            char neighbourTile = motherboard.get(neighbour);

            if (neighbourTile == '.') continue;

            Set<Direction> neighbourConnections = getConnections(neighbourTile);

            if (neighbourConnections.contains(direction.opposite())) {
                forced.add(direction);
            }
        }

        return forced;
    }

    private static Set<Direction> getConnections(char tile) {
        return switch (tile) {
            case '|' -> EnumSet.of(Direction.UP, Direction.DOWN);
            case '-' -> EnumSet.of(Direction.LEFT, Direction.RIGHT);
            case 'F' -> EnumSet.of(Direction.RIGHT, Direction.DOWN);
            case 'L' -> EnumSet.of(Direction.RIGHT, Direction.UP);
            case '7' -> EnumSet.of(Direction.LEFT, Direction.DOWN);
            case 'J' -> EnumSet.of(Direction.LEFT, Direction.UP);
            default -> EnumSet.noneOf(Direction.class);
        };
    }

    private static char getTile(Set<Direction> directions) {
        if (directions.equals(EnumSet.of(Direction.UP, Direction.DOWN))) {
            return '|';
        }

        if (directions.equals(EnumSet.of(Direction.LEFT, Direction.RIGHT))) {
            return '-';
        }

        if (directions.equals(EnumSet.of(Direction.RIGHT, Direction.DOWN))) {
            return 'F';
        }

        if (directions.equals(EnumSet.of(Direction.RIGHT, Direction.UP))) {
            return 'L';
        }

        if (directions.equals(EnumSet.of(Direction.LEFT, Direction.DOWN))) {
            return '7';
        }

        if (directions.equals(EnumSet.of(Direction.LEFT, Direction.UP))) {
            return 'J';
        }

        throw new IllegalArgumentException("Invalid connections: " + directions);
    }
}
