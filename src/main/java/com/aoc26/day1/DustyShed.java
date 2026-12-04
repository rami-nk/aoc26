package com.aoc26.day1;

import com.aoc26.util.StringInputParser;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DustyShed {

    private static final String PATH = "/day1/input.txt";

    private static List<Integer> getTopThreeIds(List<Integer> ids) {
        Map<Integer, Integer> counter = new HashMap<>();
        for (var id : ids) {
            counter.put(id, counter.getOrDefault(id, 0) + 1);
        }

        return counter.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();
    }

    private static List<Integer> getTopThreeIdsReversed(List<Integer> ids) {
        Map<Integer, Integer> counter = new HashMap<>();
        for (var id : ids) {
            counter.put(id, counter.getOrDefault(id, 0) + 1);
        }

        return counter.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();
    }

    private static int calculateProduct(List<Integer> nums) {
        int product = 1;
        for (var num : nums) {
            product *= num;
        }
        return product;
    }

    public static void solve() {
        List<Integer> ids = StringInputParser.parseToIntList(PATH);

        List<Integer> topThree = getTopThreeIds(ids);
        var resultPartOne = calculateProduct(topThree);
        System.out.println("Answer Part 1: " + resultPartOne);

        List<Integer> topThreeReversed = getTopThreeIdsReversed(ids);
        var resultPartTwo = calculateProduct(topThreeReversed);
        System.out.println("Answer Part 2: " + resultPartTwo);
    }
}
