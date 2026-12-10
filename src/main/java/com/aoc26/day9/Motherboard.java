package com.aoc26.day9;

import java.util.ArrayList;
import java.util.List;

public class Motherboard {

    private final char[][] cells;

    public Motherboard(String input) {
        this.cells = input.lines()
                .map(String::toCharArray)
                .toArray(char[][]::new);
    }

    public boolean contains(Position pos) {
        return pos.row() >= 0
               && pos.row() < cells.length
               && pos.col() >= 0
               && pos.col() < cells[pos.row()].length;
    }

    public char get(Position pos) {
        if (!contains(pos)) {
            throw new IndexOutOfBoundsException(
                    "Invalid position: " + pos
            );
        }

        return cells[pos.row()][pos.col()];
    }

    public void set(Position pos, char value) {
        if (!contains(pos)) {
            throw new IndexOutOfBoundsException(
                    "Invalid position: " + pos
            );
        }

        cells[pos.row()][pos.col()] = value;
    }

    public int getBaseCost(Position pos) {
        char tile = get(pos);

        return switch (tile) {
            case '|' -> 2;
            case '-' -> 3;
            case 'F' -> 5;
            case '7' -> 7;
            case 'L' -> 11;
            case 'J' -> 13;
            default -> throw new IllegalArgumentException("Invalid tile: " + tile);
        };
    }

    public List<Position> positions() {
        List<Position> positions = new ArrayList<>();

        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                positions.add(new Position(row, col));
            }
        }

        return positions;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();

        for (char[] row : cells) {
            result.append(row).append('\n');
        }

        return result.toString();
    }
}
