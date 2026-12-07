package in.begh;

import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;

import java.io.InputStream;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Day5 {
    @SneakyThrows
    static void main() {
        IO.println("Advent of Code - Day 5");
        try (InputStream inputStream = Day5.class.getResourceAsStream("/day5-input.txt")) {
            List<String> buttons = convertButtonsStringToList(
                    new String(Objects.requireNonNull(inputStream).readAllBytes())
            );
            List<List<String>> tuples = generateTuples(buttons, 3);
            IO.println("Total tuples = " + tuples.size());
            List<Integer> numbers = getNumbers(tuples);
            IO.println(
                    "Sum of all numbers: " +
                            numbers.stream().mapToInt(Integer::intValue).sum()
            );
            IO.println(
                    "Sum of all unique numbers: " +
                            numbers.stream().distinct().mapToInt(Integer::intValue).sum()
            );
            IO.println("Part 2");
            IO.println(
                    "Sum of all possible buttons (with value of 4 digits max): " +
                            part2(buttons)
            );
        }
    }

    public static List<String> convertButtonsStringToList(String buttonsString) {
        return Arrays.stream(StringUtils.split(buttonsString, "[]"))
                .filter(StringUtils::isNotBlank)
                .toList();
    }

    /**
     * Given a list of input buttons and size, perform what is essentially
     * an n-sized cartesian product list. This method is pretty naive, and
     * stores everything in memory. It probably wouldn't scale well with
     * a large input list and/or size...
     *
     * @param buttons list of possible buttons
     * @param size desired size of each tuple
     * @return 2d list with inner lists having a length of size
     */
    public static List<List<String>> generateTuples(List<String> buttons, int size) {
        int totalTuples = (int) Math.pow(buttons.size(), size);
        List<List<String>> tuples = new ArrayList<>(totalTuples);
        // Maintain our own indices across tuples, for each tuple
        int[] idx = new int[size];
        for (int i = 0; i < totalTuples; i++) {
            List<String> tuple = new ArrayList<>(size);
            for (int pos = 0; pos < size; pos++) {
                tuple.add(buttons.get(idx[pos]));
            }
            tuples.add(tuple);

            for (int pos = size - 1; pos >= 0; pos--) {
                if (idx[pos] + 1 < buttons.size()) {
                    idx[pos]++;
                    break;
                } else {
                    idx[pos] = 0;
                }
            }
        }
        return tuples;
    }

    /**
     * Part2 is different... in that we don't have our n-sized cartesian product list,
     * but instead we want to determine ALL possible button sums from our original
     * input with the only restriction of a total of 4 visible digits on the display.
     *
     * @param buttons list of possible buttons
     * @return sum of distinct, valid numbers
     */
    public static int part2(List<String> buttons) {
        // The unique numbers we've been able to generate thus far.
        Set<Integer> visited = new HashSet<>();
        visited.add(0);

        // A maintained queue of numbers we still need to
        // attempt to operate upon with new button pushes.
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(0);

        while (!queue.isEmpty()) {
            Integer current = queue.poll();
            for (String button : buttons) {
                int next = pushButton(current, button);
                if (next > 9999) {
                    // Would have gone over our digit limit,
                    // so revert back to starting "current".
                    next = current;
                }
                // Add value to set, if it's new, then
                // also add to the queue for further
                // operations. Else if we've already
                // visited it, then there's nothing to do.
                if (visited.add(next)) {
                    queue.add(next);
                }
            }
        }

        return visited.stream().mapToInt(Integer::intValue).sum();
    }

    public static List<Integer> getNumbers(List<List<String>> tuples) {
        return tuples.stream()
                .map(tuple -> {
                    int display = 0;
                    for (String value : tuple) {
                        display = pushButton(display, value);
                    }
                    IO.println(String.format(
                            "%s: [%s]",
                            display, String.join("][", tuple)
                    ));
                    return display;
                })
                .collect(Collectors.toList());
    }

    private static int pushButton(int display, String value) {
        if (StringUtils.isNumeric(value)) {
            return operatorAppend(display, value);
        }
        if (Strings.CI.startsWith(value, "*")) {
            return operatorMultiply(display, value);
        }
        if (Strings.CI.startsWith(value, "/")) {
            return operatorDivide(display, value);
        }
        if (Pattern.compile("\\d+->\\d+").matcher(value).matches()) {
            return operatorReplace(display, value);
        }
        if (Strings.CI.equals(value, "oct")) {
            return operatorOctal(display);
        }
        if (Strings.CI.equals(value, "bksp")) {
            return operatorBackspace(display);
        }
        throw new IllegalArgumentException("Invalid button push: " + value);
    }

    private static int operatorAppend(int display, String value) {
        if (display == 0) {
            return Integer.parseInt(value);
        }
        return Integer.parseInt(display + value);
    }

    private static int operatorMultiply(int display, String value) {
        if (display == 0) {
            return display;
        }
        return display * Integer.parseInt(Strings.CI.removeStart(value, "*"));
    }

    private static int operatorDivide(int display, String value) {
        return display / Integer.parseInt(Strings.CI.removeStart(value, "/"));
    }

    private static int operatorReplace(int display, String value) {
        String[] replace = StringUtils.split(value, "->");
        if (display == 0) {
            return Integer.parseInt(replace[1]);
        }
        return Integer.parseInt(String.valueOf(display).replace(replace[0], replace[1]));
    }

    private static int operatorOctal(int display) {
        return Integer.parseInt(Integer.toOctalString(display));
    }

    private static int operatorBackspace(int display) {
        if (display < 10) {
            return 0;
        }
        String displayString = String.valueOf(display);
        return Integer.parseInt(displayString.substring(0, displayString.length() - 1));
    }
}
