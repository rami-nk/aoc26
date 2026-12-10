package com.aoc26.day8;

import com.aoc26.util.StringInputParser;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WordPass {

    private static final String PATH = "/day8/input.txt";

    public static void solve() {
        List<String> lines = StringInputParser.parseToStringList(PATH);

        String seed = lines.getFirst().split(" ")[1];
        int start = Integer.parseInt(lines.get(1).split(":")[1].trim());
        int length = Integer.parseInt(lines.get(2).split(":")[1].trim());

        solvePart1(seed, start, length);
        solvePart2(seed, start, length);
    }

    private static String generateExpandedSeedString(String seed, int start, int length) {
        StringBuilder sb = new StringBuilder();
        sb.append(seed);

        int i = 0;

        while (sb.length() < start + length) {
            int len = i + 1;
            StringBuilder reversed = new StringBuilder(sb.substring(i, len + i)).reverse();
            sb.append(reversed);
            i++;
        }

        return sb.toString();
    }

    private static BigInteger getMinimumStepsNeeded(BigInteger seedLen, BigInteger max) {
        BigInteger diff = max.subtract(seedLen);

        if (diff.signum() <= 0) {
            return BigInteger.ZERO;
        }

        BigInteger discriminant = BigInteger.ONE.add(BigInteger.valueOf(8).multiply(diff));
        BigInteger sqrt = discriminant.sqrt();
        BigInteger n = sqrt.subtract(BigInteger.ONE).divide(BigInteger.TWO);

        while (seedLen.add(n.multiply(n.add(BigInteger.ONE)).divide(BigInteger.TWO)).compareTo(max) < 0) {
            n = n.add(BigInteger.ONE);
        }

        return n;
    }

    private static void solvePart1(String seed, int start, int length) {
        String expanedString = generateExpandedSeedString(seed, start, length);

        System.out.println("Answer Part1: " + expanedString.substring(start - 1, start - 1 + length));
    }

    record Range(BigInteger min, BigInteger max) {

    }

    private static void solvePart2(String seed, int start, int length) {
        BigInteger startFrom = BigInteger.valueOf(start).add(new BigInteger("100000000000000"));
        BigInteger sum = BigInteger.valueOf(length).add(startFrom);
        BigInteger seedLen = new BigInteger(String.valueOf(seed.length()));

        BigInteger n = getMinimumStepsNeeded(seedLen, sum);

        BigInteger resultingLength = (n.multiply(n.add(BigInteger.ONE))).divide(BigInteger.TWO);
        resultingLength = resultingLength.add(seedLen);

        System.out.println("Number of steps: " + n);
        System.out.println("Length: " + resultingLength);

        Map<BigInteger, Range> ranges = new HashMap<>();

        var minStarting = resultingLength.subtract(n);
        var maxStarting = resultingLength.subtract(BigInteger.ONE);
        ranges.put(n, new Range(minStarting, maxStarting));
        BigInteger j = BigInteger.ONE;
        System.out.println("-----------------------------------------");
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

        BigInteger to = sum.subtract(BigInteger.ONE);

        List<BigInteger> results = new ArrayList<>();

        for (BigInteger i = startFrom.subtract(BigInteger.ONE); i.compareTo(to) < 0; i = i.add(BigInteger.ONE)) {
            var step = getMinimumStepsNeeded(seedLen, i);

            results.add(step.subtract(BigInteger.ONE).add(ranges.get(step).max.subtract(i)));
        }

        int max = results.stream().max(BigInteger::compareTo).get().intValueExact() + 1;

        String expandedString = generateExpandedSeedString(seed, max, 0);

        StringBuilder result2 = new StringBuilder();

        for (var result : results) {
            result2.append(expandedString.charAt(result.intValue()));
        }

        System.out.println("Answer Part2: " + result2);
    }
}
