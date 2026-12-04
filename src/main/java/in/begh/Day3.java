package in.begh;

import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.util.*;

public class Day3 {
    @SneakyThrows
    static void main() {
        IO.println("Advent of Code - Day 3");
        try (InputStream inputStream = Day3.class.getResourceAsStream("/day3-input.txt")) {
            String map = new String(inputStream.readAllBytes());
            IO.println("Map: \n" + map);

            int result = analyzeMap(map);
            IO.println("Result: " + result);

            int resultPart2 = analyzeMapPart2(map);
            IO.println("Result Part 2: " + resultPart2);
        }
    }

    public static int analyzeMap(String map) {
        validateMap(map);

        char[][] mapArray = convertMapStringToArray(map);

        Set<String> squares = new HashSet<>();

        for (int row = 0; row < mapArray.length; row++) {
            for (int col = 0; col < mapArray[row].length; col++) {
                char currentChar = mapArray[row][col];
                if (currentChar == '#') {
                    // Tree found, now draw lines from N, S, E, W to the edges of the map.
                    // Since we're after squares, we must have uniform distances in all directions,
                    // we must also record previously detected squares to avoid double counting.
                    Set<String> detectedSquares = detectSquares(mapArray, row, col);
                    squares.addAll(detectedSquares);
                }
            }
        }

        return squares.size();
    }

    private static Set<String> detectSquares(char[][] mapArray, int row, int col) {
        Set<String> newlyDetectedSquares = new HashSet<>();

        for (int east = col + 1; east < mapArray[row].length; east++) {
            if (mapArray[row][east] == '#') {
                // Found another tree east... now check for equal distance tree in southern corners
                int distance = east - col;

                if (row + distance >= mapArray.length) {
                    continue;
                }
                if (col + distance >= mapArray[row].length) {
                    continue;
                }

                char sw = mapArray[row + distance][col];
                char se = mapArray[row + distance][col + distance];
                if (sw == '#' && se == '#') {
                    // Square found!
                    newlyDetectedSquares.add("" +
                            row + col + // nw
                            row + east + // ne
                            (row + distance) + col + // sw
                            (row + distance) + (col + distance) // se
                    );
                }
            }
        }

        return newlyDetectedSquares;
    }

    public static int analyzeMapPart2(String map) {
        validateMap(map);

        // Parse map as a 2d array of chars...
        char[][] mapArray = convertMapStringToArray(map);

        Set<String> squares = new HashSet<>();

        for (int row = 0; row < mapArray.length; row++) {
            for (int col = 0; col < mapArray[row].length; col++) {
                char currentChar = mapArray[row][col];
                if (currentChar == '#') {
                    Set<String> detectedSquares = detectSquares(mapArray, row, col);
                    squares.addAll(detectedSquares);

                    Set<String> detectedSquaresPart2 = detectSquaresPart2(mapArray, row, col);
                    squares.addAll(detectedSquaresPart2);
                }
            }
        }

        return squares.size();
    }

    private static Set<String> detectSquaresPart2(char[][] mapArray, int currentRow, int currentCol) {
        Set<String> newlyDetectedSquares = new HashSet<>();

        // So for part 2... any rotation of the square on a 2d plane is now supported...
        // This means instead of searching for a possible distance to the east first,
        // maybe instead we want to iterate over distances up to the bounds and perform a
        // comparison in each cardinal direction finding a central coordinate that
        // will have "mirrored" (flipped?) values for row/col... right?
        // Below is that first attempt... which I abandoned... but left in here for reference.
        //        for (int row = 1; row < mapArray.length; row++) {
        //            for (int col = 1; col < mapArray[row].length; col++) {
        //                char se = mapArray[currentRow + row][currentCol + col];
        //                if (se == '#') {
        //                    char sw = mapArray[currentRow + col][currentCol - row];
        //                    char nw = mapArray[currentRow - row][currentCol - col];
        //                    char ne = mapArray[currentRow - col][currentCol + row];
        //                    if (sw == '#' && nw == '#' && ne == '#') {
        //                        // Square found!
        //                        newlyDetectedSquares.add("" +
        //                                (currentRow - row) + (currentCol - col) + // nw
        //                                (currentRow - col) + (currentCol + row) + // ne
        //                                (currentRow + col) + (currentCol - row) + // sw
        //                                (currentRow + row) + (currentCol + row) // se
        //                        );
        //                    }
        //                }
        //            }
        //        }

        // Orrrr... a different approach... what if we brute force things by assuming current row/col is the NW,
        // and we then iterate through all possible coordinates through the remainder of the map, and for each
        // coordinate we check if it is a tree, and if so we calculate the distance to the current NW coordinate,
        // and then we check if the other two coordinates (SW and SE) are also trees. This would be a lot of
        // iterations, but it would be a brute force approach that would work for any rotation of the square,
        // and it would be a lot simpler to implement than the previous approach, and it would also be a lot
        // easier to understand and reason about...

        // This isn't optimal at all...
        for (int row = 0; row < mapArray.length; row++) {
            for (int col = 0; col < mapArray[row].length; col++) {
                if (row <= currentRow || col <= currentCol) {
                    continue;
                }

                // example:
                // current coordinate 0,1 is a tree #
                // next found tree is 1,4...
                // distanceRow = 1 - 0 = 1
                // distanceCol = 4 - 1 = 3
                // this means we have a possible square in up to
                // 2 different orientations... we need to check if the
                // other two corners are also trees...

                if (mapArray[row][col] == '#') {
                    // found a tree... but we don't know if there's a square, and if so,
                    // what possible corner this tree could be... So... let's calculate the
                    // distance try to determine the other two corners of the square.
                    int distanceRow = row - currentRow;
                    int distanceCol = col - currentCol;

                    // Assume two points are NW and NE
                    int swRow = currentRow + distanceCol;
                    int swCol = currentCol - distanceRow;
                    int seRow = swRow + distanceRow;
                    int seCol = swCol + distanceCol;

                    IO.println(
                            "Checking for square with NW: " + currentRow + "," + currentCol +
                                    " and NE: " + row + "," + col +
                                    " and SW: " + swRow + "," + swCol +
                                    " and SE: " + seRow + "," + seCol
                    );

                    if (swRow <= 0 || swCol < 0 ||
                            seRow <= 0 || seCol < 0 ||
                            swRow >= mapArray.length || swCol >= mapArray[0].length ||
                            seRow >= mapArray.length || seCol >= mapArray[0].length) {
                        IO.println("\tSquare is out of bounds, skipping...");
                        continue;
                    }

                    char sw = mapArray[swRow][swCol];
                    char se = mapArray[seRow][seCol];
                    if (sw == '#' && se == '#') {
                        // Square found!
                        IO.println("\tSquare found!");
                        newlyDetectedSquares.add("" +
                                currentRow + currentCol + // nw
                                row + col + // ne
                                swRow + swCol + // sw
                                seRow + seCol // se
                        );
                    }

                    // How many other orientations could there be?
                    // Just flipped vertically? Or horizontally? Or both?
                    // Do we even care about that possibility?
                    // I guess not?
                }
            }
        }

        return newlyDetectedSquares;
    }

    /**
     * Validate map string to ensure it's valid.
     * @param map
     */
    private static void validateMap(String map) {
        if (StringUtils.isBlank(map)) {
            throw new IllegalArgumentException("Map cannot be null or empty");
        }
        if (!map.matches("[.#\n]+")) {
            throw new IllegalArgumentException("Map can only contain the characters: . and #");
        }
    }

    /**
     * Convert a map string to a 2d array of chars.
     * @param map
     * @return 2d array of chars
     */
    private static char[][] convertMapStringToArray(String map) {
        return Arrays.stream(StringUtils.split(map, "\n"))
                .map(String::toCharArray)
                .toArray(char[][]::new);
    }
}
