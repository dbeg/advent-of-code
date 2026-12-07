package in.begh;

import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Day4 {
    @SneakyThrows
    static void main() {
        IO.println("Advent of Code - Day 4");
        try (InputStream inputStream = Day1.class.getResourceAsStream("/day4-input.txt")) {
            List<String> barcodes = IOUtils.readLines(
                    Objects.requireNonNull(inputStream),
                    "UTF-8"
            );
            int instructionsSum = barcodes.stream()
                    .map(Day4::generateInstructions)
                    .mapToInt(Integer::intValue)
                    .sum();
            IO.println("Total Instructions: " + instructionsSum);

            // Part 2... oops... it was just single barcode?
            String singleBarcode = String.join("", barcodes);
            int singleBarcodeInstructions = generateInstructions(singleBarcode);
            IO.println("Single Barcode Instructions: " + singleBarcodeInstructions);
        }
    }

    public static int generateInstructions(String barcode) {
        IO.println("Barcode: " + barcode);

        if (StringUtils.isEmpty(barcode)) {
            throw new IllegalArgumentException("barcode must not be empty");
        }
        if (!barcode.matches("[roygbv?]+")) {
            throw new IllegalArgumentException("barcode must match '[roygbv?]+'");
        }

        for (int i = 1; i <= barcode.length(); i++) {
            char[] columnSummary = new char[i];
            Arrays.fill(columnSummary, '?');
            boolean allMatch = true;
            for (int j = 0; j < barcode.length(); j += i) {
                String chunk = barcode.substring(j, Math.min(barcode.length(), j + i));
                char[] charArray = chunk.toCharArray();
                for (int k = 0; k < charArray.length; k++) {
                    char chunkChar = charArray[k];
                    if (columnSummary[k] == '?' && chunkChar != '?') {
                        columnSummary[k] = chunkChar;
                        continue;
                    }
                    if (chunkChar != '?' && columnSummary[k] != chunkChar) {
                        allMatch = false;
                        break;
                    }
                }
            }
            if (allMatch) {
                IO.println("Found matching column summary: " + new String(columnSummary));
                return i;
            }
        }

        return barcode.length();
    }
}
