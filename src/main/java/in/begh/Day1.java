package in.begh;

import in.begh.util.Inputs;
import lombok.SneakyThrows;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day1 {
    @SneakyThrows
    static void main(String[] args) {
        IO.println("Advent of Code - Day 1");

        List<Integer> numbers = Inputs.stream("day1-input.txt")
                .map(Integer::parseInt)
                .toList();
        IO.println("Numbers: " + numbers);

        Map<Integer, Integer> numberMap = new HashMap<>();
        for (Integer number : numbers) {
            numberMap.compute(number, (k, v) -> v == null ? 1 : v + 1);
        }
        IO.println("Number counts: " + numberMap);

        List<Map.Entry<Integer, Integer>> top3numbers = numberMap.entrySet()
                .stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .limit(3)
                .toList();
        IO.println("Top 3 numbers:" + top3numbers);

        Integer top3product = top3numbers.stream()
                .map(Map.Entry::getKey)
                .reduce(1, (a, b) -> a * b);
        IO.println("Top 3 product: " + top3product);

        List<Map.Entry<Integer, Integer>> bottom3numbers = numberMap.entrySet()
                .stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue())
                .limit(3)
                .toList();
        IO.println("Bottom 3 numbers:" + bottom3numbers);

        Integer bottom3product = bottom3numbers.stream()
                .map(Map.Entry::getKey)
                .reduce(1, (a, b) -> a * b);
        IO.println("Bottom 3 product: " + bottom3product);
    }
}
