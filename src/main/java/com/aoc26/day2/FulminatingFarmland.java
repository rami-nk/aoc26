package com.aoc26.day2;

import com.aoc26.util.StringInputParser;

import java.util.Arrays;
import java.util.HashMap;

public class FulminatingFarmland {

    private static final String PATH = "/day2/input.txt";

    private static int getDistance(String program) {
        String waypoints = "roygbv";

        int currentPosition = 0;

        for (int i=0; i < program.length(); i++) {

            for (int j=0; j < waypoints.length(); j++) {
                boolean found = program.charAt(i) == waypoints.charAt(j);

                if (j == currentPosition && found) {
                    currentPosition += waypoints.length();
                    break;
                }

                if (found) {
                    int relativeIndex = currentPosition%waypoints.length();
                    var increment = j - relativeIndex == 0 ? waypoints.length() : j - relativeIndex;
                    currentPosition += j < relativeIndex ? (waypoints.length() - relativeIndex) + j : increment;
                    break;
                }
            }
        }

        return currentPosition;
    }

    private static String rearrangeProgram(String program) {
        var values = new HashMap<Character, Integer>();
        values.put('r', 6);
        values.put('v', 5);
        values.put('b', 4);
        values.put('g', 3);
        values.put('y', 2);
        values.put('o', 1);
        var programArr = program.toCharArray();
        for (int i = 0; i < programArr.length; i++) {
            for (int j = i + 1; j < programArr.length; j++) {
                if (values.get(programArr[j]) > values.get(programArr[i])) {
                    var temp = programArr[j];
                    programArr[j] = programArr[i];
                    programArr[i] = temp;
                }
            }
        }
        return Arrays.toString(programArr);
    }

    public static void solve() {
        String program= StringInputParser.parseLineToString(PATH);

        var distance = getDistance(program);

        System.out.println("Answer Part 1: " + distance);

        var rearrangedProgram = rearrangeProgram(program);
        var rearrangedDistance = getDistance(rearrangedProgram);

        System.out.println("Answer Part 2: " + rearrangedDistance);
    }
}
