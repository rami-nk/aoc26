package com.aoc26.day4;

import com.aoc26.util.StringInputParser;

import java.util.ArrayList;
import java.util.List;

public class PerilousPier {

    private static final String PATH = "/day4/input.txt";

    private static List<String> getSubsequences(String barcode, int len) {
        List<String> substrings = new ArrayList<>();

        for (int i = 0; i < Math.ceil(barcode.length() / (float) len); i++) {

            String substring = barcode.substring(i * len, Math.min(i * len + len, barcode.length()));
            substring = String.format("%1$-" + len + "s", substring).replace(' ', '?');
            substrings.add(substring);
        }

        return substrings;
    }

    private static boolean areSequencesMatching(List<String> substrings) {
        for (int i = 0; i < substrings.size(); i++) {
            for (int j = i + 1; j < substrings.size(); j++) {
                for (int k = 0; k < substrings.get(i).length(); k++) {
                    char letter1 = substrings.get(i).charAt(k);
                    char letter2 = substrings.get(j).charAt(k);
                    if ((letter1 == letter2)
                        || (letter1 == '?' || letter2 == '?')) {
                        continue;
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private static int getMinimalInstructions(String barcode) {
        for (int len = 1; len <= barcode.length(); len++) {
            List<String> substrings = getSubsequences(barcode, len);

            if (areSequencesMatching(substrings)) {
                return len;
            }
        }

        return barcode.length();
    }

    public static void solve() {
        List<String> barcodes = StringInputParser.parseToStringList(PATH);

        int totalCost = 0;
        for (var barcode : barcodes) {
            totalCost += getMinimalInstructions(barcode);
        }

        System.out.println("Answer 1: " + totalCost);

        String barcode = barcodes.stream().reduce((s1, s2) -> s1 + s2).get();
        int totalCostComplete = getMinimalInstructions(barcode);
        System.out.println("Answer 2: " + totalCostComplete);
    }
}
