package in.begh;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

public class Day2 {
    private static final String CHARS = "roygbv";

    static void main(String[] args) {
        IO.println("Advent of Code - Day 2");

        InputStream inputStream = Day2.class.getResourceAsStream("/day2-input.txt");
        String instructions = IOUtils.readLines(inputStream, "UTF-8")
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No input found"));
        IO.println("Instructions: " + instructions);

        int distance = calculateDistance(instructions);
        IO.println("Distance: " + distance);

        String rearrangedInstructions = rearrangeInstructions(instructions);
        IO.println("Rearranged Instructions: " + rearrangedInstructions);

        calculateDistance(rearrangedInstructions);
        IO.println("Distance after rearranging: " + calculateDistance(rearrangedInstructions));
    }

    public static int calculateDistance(String instructions) {
        if (StringUtils.isBlank(instructions)) {
            throw new IllegalArgumentException("Instructions cannot be null or empty");
        }

        if (!instructions.matches("[rgybov]+")) {
            throw new IllegalArgumentException(
                    "Instructions can only contain the characters: " + String.valueOf(CHARS)
            );
        }

        int distance = 0;
        char previousChar = 'r'; // we always start at red...

        for (char c : instructions.toCharArray()) {
            int index = CHARS.indexOf(c);
            int previousIndex = CHARS.indexOf(previousChar);

            // Two consecutive characters are the same, add 6 to the distance to simulate a loop
            if (previousChar == c) {
                distance += 6;
            }
            // New index is less than previous index, so we need to loop around
            else if (index < previousIndex) {
                distance += 6 - (previousIndex - index);
            }
            // Skipped chars... so add the index of the current char to the distance
            else {
                distance += index - previousIndex;
            }

            previousChar = c;
        }

        return distance;
    }

    public static String rearrangeInstructions(String instructions) {
        // r -> v -> b -> g -> y -> o
        // The most un-efficient ordering to sum up to the longest distance...
        // We always start at red, so order all reds first, which causes "loops"
        // Then go to the "end" of the pattern and repeat all violets
        // Rinse and repeat until we reach the end of the pattern
        String order = "rvbgyo";
        return Arrays.stream(instructions.split(""))
                .sorted((Comparator.comparingInt(order::indexOf)))
                .collect(Collectors.joining());
    }
}
