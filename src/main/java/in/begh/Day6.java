package in.begh;

import in.begh.util.Inputs;
import lombok.SneakyThrows;
import lombok.Value;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.util.*;

public class Day6 {
    @SneakyThrows
    static void main() {
        IO.println("Advent of Code - Day 6");

        // Parse out string instructions to helper objects
        List<InstructionRecord> instructions = Inputs.stream("day6-input.txt")
                .map(InstructionRecord::new)
                .toList();

        // Expand and map out bidirectional connections
        Map<Integer, Set<Integer>> map = new HashMap<>();
        for (InstructionRecord instruction : instructions) {
            map.computeIfAbsent(instruction.id, _ -> new HashSet<>())
                    .addAll(instruction.connections);
            instruction.connections.forEach(connection ->
                    map.computeIfAbsent(connection, _ -> new HashSet<>())
                            .add(instruction.id)
            );
        }

        // The actual approach here is as follows:
        // 1. Find width/heigh length
        // 2. Find corners (and pick an arbitrary starting point)
        // 3. Walk from the starting corner through all connections,
        //      calculating its distance from the start
        // 4. Repeat for all points
        // 5. Find a second corner, adjacent to the first (we can
        //      find this by just comparing known corner
        //      light IDs against the distance map)
        // 6. Walk the second corner and repeat for all points
        // 7. Find a given point of distance (width - 1) in both maps

        // We know our grid is a square...
        int width = (int) Math.sqrt(map.size());
        List<Map.Entry<Integer, Set<Integer>>> corners = map.entrySet()
                .stream()
                .filter(entry -> entry.getValue().size() == 2)
                .toList();

        // Lights we've already seen (and how many steps it takes to get there from a starting corner)
        Map<Integer, Integer> idToStepMap = new HashMap<>();
        // Queue of lights we still need to process (located at N+1 from the current "ring" we're looking at)
        Deque<Integer> queue = new ArrayDeque<>();

        // Pick an arbitrary corner to walk first
        idToStepMap.put(corners.getFirst().getKey(), 0);
        queue.add(corners.getFirst().getKey());

        // Walk the queue
        while (!queue.isEmpty()) {
            Integer id = queue.poll();
            Set<Integer> connections = map.get(id);
            for (Integer connection : connections) {
                // If the map doesn't yet have this connecting light in it,
                // we know we're on a new "ring" so increment the distance
                // by 1 from this connecting light's "parent"
                if (!idToStepMap.containsKey(connection)) {
                    idToStepMap.put(connection, idToStepMap.get(id) + 1);
                    queue.add(connection);
                }
            }
        }

        // So we completed a full walk from our starting corner...
        // Now let's find an adjacent corner (which means a distance equal to width)
        Map.Entry<Integer, Set<Integer>> nextCorner = corners.stream()
                .filter(it -> idToStepMap.get(it.getKey()) + 1 == width) // +1 to handle zero-base
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Expected adjacent corner but none found..."));
        Map<Integer, Integer> idToStepMapNext = new HashMap<>();
        Deque<Integer> queueNext = new ArrayDeque<>();
        idToStepMapNext.put(nextCorner.getKey(), 0);
        queueNext.add(nextCorner.getKey());

        // Walk the queue again from our new starting corner
        while (!queueNext.isEmpty()) {
            Integer id = queueNext.poll();
            Set<Integer> connections = map.get(id);
            for (Integer connection : connections) {
                if (!idToStepMapNext.containsKey(connection)) {
                    idToStepMapNext.put(connection, idToStepMapNext.get(id) + 1);
                    queueNext.add(connection);
                }
            }
        }

        // Finally, find all possible lights which could be in the center
        // of our grid based on a distance from a corner alone. We know
        // this must be a distance of (width - 1). Once we find all of
        // these lights (there can be numerous) we must compare against
        // the second map, where we should find only 1 match which also
        // has the same distance from that second corner...
        idToStepMap.entrySet().stream()
                .filter(it -> it.getValue() == width - 1)
                .forEach(first -> {
                    if (idToStepMapNext.get(first.getKey()) == width - 1) {
                        IO.println("Found center light = " + first.getKey());
                    }
                });

        // Part two requires us to actually plot each light on a grid
        // and gives us clues as to the correct orientation of the
        // entire lighting/wire system... We're told the location of
        // some specific lights and need the location of light 2026.
        // Light 1 = (47, 30)
        // Light 2 = (29, 59)
        // Light 3 = (56, 35)

        Map<Integer, Pair<Integer, Integer>> grid;
        for (int i = 1; i <= 8; i++) {
            // Reset...
            grid = plot(idToStepMap, idToStepMapNext, width);

            // Flip
            if (i >= 5) {
                IO.println(i + " flipping");
                // flip    : (x, y) -> (-x,  y)
                for (Map.Entry<Integer, Pair<Integer, Integer>> entry : grid.entrySet()) {
                    Pair<Integer, Integer> oldPair = entry.getValue();
                    entry.setValue(Pair.of(-oldPair.getLeft(), oldPair.getRight()));
                }
            }
            else {
                IO.println(i + " not flipping");
            }

            // Rotate
            if (i == 1 || i == 5) {
                IO.println(i + " not rotating");
                // rotate 0: (x, y) -> ( x,  y)
            }
            else if (i == 2 || i == 6) {
                IO.println(i + " rotating 90");
                // rotate 1: (x, y) -> (−y,  x)
                for (Map.Entry<Integer, Pair<Integer, Integer>> entry : grid.entrySet()) {
                    Pair<Integer, Integer> oldPair = entry.getValue();
                    entry.setValue(Pair.of(-oldPair.getRight(), oldPair.getLeft()));
                }
            }
            else if (i == 3 || i == 7) {
                IO.println(i + " rotating 180");
                // rotate 2: (x, y) -> (−x, −y)
                for (Map.Entry<Integer, Pair<Integer, Integer>> entry : grid.entrySet()) {
                    Pair<Integer, Integer> oldPair = entry.getValue();
                    entry.setValue(Pair.of(-oldPair.getLeft(), -oldPair.getRight()));
                }
            }
            else { // if (i == 4 || i == 8) {
                IO.println(i + " rotating 270");
                // rotate 3: (x, y) -> ( y, −x)
                for (Map.Entry<Integer, Pair<Integer, Integer>> entry : grid.entrySet()) {
                    Pair<Integer, Integer> oldPair = entry.getValue();
                    entry.setValue(Pair.of(oldPair.getRight(), -oldPair.getLeft()));
                }
            }

            // Shift to re-plot given our known light 1 position
            Pair<Integer, Integer> light1 = grid.get(1);
            int xOffset = (light1.getLeft() > 47) ? -(light1.getLeft() - 47) : 47 - light1.getLeft();
            int yOffset = (light1.getRight() > 30) ? -(light1.getRight() - 30) : 30 - light1.getRight();
            for (Map.Entry<Integer, Pair<Integer, Integer>> entry : grid.entrySet()) {
                Pair<Integer, Integer> oldPair = entry.getValue();
                entry.setValue(Pair.of(oldPair.getLeft() + xOffset, oldPair.getRight() + yOffset));
            }

            light1 = grid.get(1);
            Pair<Integer, Integer> light2 = grid.get(2);
            Pair<Integer, Integer> light3 = grid.get(3);
            if (
                    light1.getLeft() == 47 && light1.getRight() == 30 &&
                            light2.getLeft() == 29 && light2.getRight() == 59 &&
                            light3.getLeft() == 56 && light3.getRight() == 35
            ) {
                IO.println("Correct orientation found. Light 2026 coordinates: " + grid.get(2026));
            }
        }
    }

    static Map<Integer, Pair<Integer, Integer>> plot(Map<Integer, Integer> mapA, Map<Integer, Integer> mapB, int width) {
        Map<Integer, Pair<Integer, Integer>> plottedMap = new HashMap<>();
        for (Map.Entry<Integer, Integer> entry : mapA.entrySet()) {
            Integer light = entry.getKey();

            Integer a = entry.getValue(); // distance from corner 1
            Integer b = mapB.get(light); // distance from corner 2

            // Knowing our two distances, we can plot coordinates easily against the known grid width
            int x = (a - b + (width - 1)) / 2;
            int y = (a + b - (width - 1)) / 2;

            //noinspection SuspiciousNameCombination
            plottedMap.put(light, Pair.of(x, y));
        }
        return plottedMap;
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
