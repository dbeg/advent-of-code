package in.begh;

import lombok.SneakyThrows;
import lombok.Value;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Day6 {
    @SneakyThrows
    static void main() {
        IO.println("Advent of Code - Day 6");
        try (InputStream inputStream = Day6.class.getResourceAsStream("/day6-input.txt")) {
            List<InstructionRecord> instructions = IOUtils.readLines(
                    Objects.requireNonNull(inputStream),
                    StandardCharsets.UTF_8
            ).stream().map(InstructionRecord::new).toList();

            for (InstructionRecord instruction : instructions) {
                IO.println(String.format("%s -> %s", instruction.id, instruction.connections));
                // TODO: work in progress...
            }
        }
    }

    @Value
    static class InstructionRecord {
        int id;
        List<Integer> connections;

        public InstructionRecord(String instruction) {
            String[] parts = StringUtils.split(instruction, "-");
            this.id = Integer.parseInt(parts[0]);
            this.connections = Arrays.stream(StringUtils.split(parts[1], ","))
                    .map(Integer::parseInt)
                    .toList();
        }
    }
}
