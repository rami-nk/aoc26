package com.aoc26.day1;

import com.aoc26.util.StringInputParser;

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

        return List.of();
    }

    private static int calculateProduct(List<Integer> nums) {
        int product = 1;
        for (var num : nums) {
            product *= num;
        }
        return product;
    }

    public static int getAnswer() {
        List<Integer> ids = StringInputParser.parseToIntList(PATH);

        List<Integer> topThree = getTopThreeIds(ids);

        return calculateProduct(topThree);
    }
}
