package com.aoc26.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class StringInputParser {

    public static List<Integer> parseToIntList(String path) {
        List<Integer> nums = new ArrayList<>();

        try (var stream = StringInputParser.class.getResourceAsStream(path)) {
            assert stream != null;
            try (var scanner = new Scanner(stream)) {
                while (scanner.hasNextLine()) {
                    nums.add(Integer.parseInt(scanner.nextLine()));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return nums;
    }

    public static String parseLineToString(String path) {
        try (var stream = StringInputParser.class.getResourceAsStream(path)) {
            assert stream != null;
            try (var scanner = new Scanner(stream)) {
                return scanner.nextLine();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String parseToString(String path) {
        StringBuilder sb = new StringBuilder();
        try (var stream = StringInputParser.class.getResourceAsStream(path)) {
            assert stream != null;
            try (var scanner = new Scanner(stream)) {
                while (scanner.hasNextLine()) {
                    sb.append(scanner.nextLine()).append("\n");
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return sb.toString();
    }

    public static List<String> parseToStringList(String path) {
        List<String> strings = new ArrayList<>();

        try (var stream = StringInputParser.class.getResourceAsStream(path)) {
            assert stream != null;
            try (var scanner = new Scanner(stream)) {
                while (scanner.hasNextLine()) {
                    strings.add(scanner.nextLine());
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return strings;
    }
}
