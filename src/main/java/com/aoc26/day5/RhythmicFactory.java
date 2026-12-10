package com.aoc26.day5;

import com.aoc26.util.StringInputParser;

import java.util.*;

public class RhythmicFactory {

    private static final String PATH = "/day5/input.txt";
    private static final int MAX_DISPLAY_VALUE = 10_000;
    private static final int MAX_BUTTON_PRESSES = 3;

    private static int append(int displayedValue, int valueToAppend) {
        if (displayedValue == 0) {
            return valueToAppend;
        }

        String result = displayedValue + String.valueOf(valueToAppend);
        return result.length() > 4 ? displayedValue : Integer.parseInt(result);
    }

    private static int multiply(int displayedValue, int multiplier) {
        int result = displayedValue * multiplier;
        return result >= MAX_DISPLAY_VALUE ? displayedValue : result;
    }

    private static int divide(int displayedValue, int divisor) {
        return displayedValue / divisor;
    }

    private static int replace(int displayedValue, String from, String to) {
        String result = String.valueOf(displayedValue).replace(from, to);
        return Integer.parseInt(result);
    }

    private static int convertToOctal(int displayedValue) {
        String result = Integer.toOctalString(displayedValue);

        return result.length() > 4
                ? displayedValue
                : Integer.parseInt(result);
    }

    private static int backspace(int displayedValue) {
        String value = String.valueOf(displayedValue);

        if (value.length() == 1) {
            return 0;
        }

        return Integer.parseInt(value.substring(0, value.length() - 1));
    }

    private static int pressButton(String button, int displayedValue) {
        String operation = button.replace("[", "").replace("]", "");

        if (operation.startsWith("*")) {
            return multiply(displayedValue, Integer.parseInt(operation.substring(1)));
        }

        if (operation.startsWith("/")) {
            return divide(displayedValue, Integer.parseInt(operation.substring(1)));
        }

        if (operation.contains("->")) {
            String[] parts = operation.split("->");
            return replace(displayedValue, parts[0], parts[1]);
        }

        return switch (operation) {
            case "oct" -> convertToOctal(displayedValue);
            case "bksp" -> backspace(displayedValue);
            default -> append(displayedValue, Integer.parseInt(operation));
        };
    }

    private record Tuple(int value, int depth) {}

    private static Set<Integer> findReachableNumbers(List<String> buttons, int maxDepth) {
        Queue<Tuple> queue = new LinkedList<>();
        Set<Integer> reachableNumbers = new HashSet<>();

        queue.add(new Tuple(0, 0));

        if (maxDepth == Integer.MAX_VALUE) {
            reachableNumbers.add(0);
        }

        while (!queue.isEmpty()) {
            Tuple current = queue.poll();

            if (current.depth == maxDepth) {
                continue;
            }

            for (String button : buttons) {
                int nextValue = pressButton(button, current.value);

                if (reachableNumbers.add(nextValue)) {
                    queue.add(new Tuple(nextValue, current.depth + 1));
                }
            }
        }

        return reachableNumbers;
    }

    private static int solvePart1(List<String> buttons) {
        return findReachableNumbers(buttons, MAX_BUTTON_PRESSES)
                .stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    private static int solvePart2(List<String> buttons) {
        return findReachableNumbers(buttons, Integer.MAX_VALUE)
                .stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    public static void solve() {
        String input = StringInputParser.parseLineToString(PATH);
        List<String> buttons = List.of(input.split(" "));

        System.out.println("Part 1: " + solvePart1(buttons));
        System.out.println("Part 2: " + solvePart2(buttons));
    }
}
