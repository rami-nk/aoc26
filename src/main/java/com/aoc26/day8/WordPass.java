package com.aoc26.day8;

import com.aoc26.util.StringInputParser;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WordPass {

    private static final String PATH = "/day8/input.txt";

    record Range(BigInteger min, BigInteger max) {

    }

    public static void solve() {
        List<String> lines = StringInputParser.parseToStringList(PATH);

        String seed = lines.getFirst().split(" ")[1];
        int start = Integer.parseInt(lines.get(1).split(":")[1].trim());
        int length = Integer.parseInt(lines.get(2).split(":")[1].trim());

        solvePart1(seed, start, length);

        BigInteger startFrom = BigInteger.valueOf(start).add(new BigInteger("100000000000000"));
        BigInteger sum = BigInteger.valueOf(length).add(startFrom);

        BigInteger n = BigInteger.ZERO;
        BigInteger resultingLength = BigInteger.ZERO;
        BigInteger seedLen = new BigInteger(String.valueOf(seed.length()));
        while (seedLen.add(((n.multiply(n.add(BigInteger.ONE))).divide(BigInteger.TWO))).compareTo(sum) < 0) {
            n = n.add(BigInteger.ONE);
            resultingLength = (n.multiply(n.add(BigInteger.ONE))).divide(BigInteger.TWO);
        }
        resultingLength = resultingLength.add(seedLen);
        System.out.println("Number of steps: " + n);
        System.out.println(resultingLength.subtract(n));
        System.out.println("Length: " + resultingLength);

        Map<BigInteger, Range > ranges = new HashMap<>();

        var minStarting = resultingLength.subtract(n);
        var maxStarting = resultingLength.subtract(BigInteger.ONE);
        ranges.put(n, new Range(minStarting, maxStarting));
        BigInteger j = BigInteger.ONE;
        System.out.println("-----------------------------------------");
        int a = 0;
        // for (int i=n-1; i >= 0; i--)
        // 10 >= 0 -> 10.compare(0) 1
        // 9 >= 0
        // ...
        // -1 >= 0, -1.compare(0) -1
        for (BigInteger i = n.subtract(BigInteger.ONE); i.compareTo(BigInteger.ZERO) > 0; i = i.subtract(BigInteger.ONE)) {
            minStarting = minStarting.subtract(n.subtract(j));
            j = j.add(BigInteger.ONE);
            maxStarting = maxStarting.subtract(i.add(BigInteger.ONE));
            ranges.put(i, new Range(minStarting, maxStarting));
        }

        BigInteger to =  sum.subtract(BigInteger.ONE);

        List<Range> results = new ArrayList<>();

        for (BigInteger i = startFrom.subtract(BigInteger.ONE); i.compareTo(to) < 0; i = i.add(BigInteger.ONE)) {
            BigInteger step = BigInteger.ZERO;
            while (seedLen.add(((step.multiply(step.add(BigInteger.ONE))).divide(BigInteger.TWO))).compareTo(i) <= 0) {
                step = step.add(BigInteger.ONE);
            }

            var begin = ranges.get(step).max.subtract(ranges.get(step).min);
            var end = begin.add(begin).add(BigInteger.ONE);
            results.add(new Range(step.subtract(BigInteger.ONE).add(ranges.get(step).max.subtract(i)), end));
        }

        System.out.println("---------------------");
        for (Range range : results) {
            System.out.println(range);
        }

        int max = results.stream().map(v -> v.min).max(BigInteger::compareTo).get().intValue() + 1;


        StringBuilder sb = new StringBuilder();
        sb.append(seed);

        int i = 0;

        while (sb.length() < max) {
            int len = i + 1;
            StringBuilder reversed = new StringBuilder(sb.substring(i, len + i)).reverse();
            sb.append(reversed);
            i++;
        }

        System.out.println("Resulting len: " + sb.length());

        StringBuilder result2 = new StringBuilder();

        for (Range range : results) {
            result2.append(sb.charAt(range.min.intValue()));
        }

        System.out.println("Answer Part2: " + result2);
    }

    private static void solvePart1(String seed, int start, int length) {
        StringBuilder sb = new StringBuilder();
        sb.append(seed);

        int i = 0;

        while (sb.length() < start + length) {
            int len = i + 1;
            StringBuilder reversed = new StringBuilder(sb.substring(i, len + i)).reverse();
            sb.append(reversed);
            i++;
        }

        System.out.println("Answer Part1: " + sb.substring(start - 1, start - 1 + length));
    }
}
