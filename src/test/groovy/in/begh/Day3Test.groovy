package in.begh

import spock.lang.Specification
import spock.lang.Unroll

class Day3Test extends Specification {
    def "AnalyzeMap - empty map (#map)"() {
        when:

        Day3.analyzeMap(map)

        then:

        thrown(IllegalArgumentException)

        where:

        map << ['', ' ', null]
    }

    def "AnalyzeMap - invalid map (#map)"() {
        when:

        Day3.analyzeMap(map)

        then:

        thrown(IllegalArgumentException)

        where:

        map << ['abc', '123', '!', 'red##.\n.##blue']
    }

    @Unroll
    def "AnalyzeMap - golden maps (#squareCountExpected)"() {
        expect:

        Day3.analyzeMap(map) == squareCountExpected

        where:

        map       || squareCountExpected
        '#...#\n' +
        '.....\n' +
        '.....\n' +
        '.....\n' +
        '#...#\n' || 1
        '.#..#\n' +
        '.....\n' +
        '.....\n' +
        '.#..#\n' +
        '.....\n' || 1
        '.....\n' +
        '.....\n' +
        '.##..\n' +
        '.##..\n' +
        '.....\n' || 1
        '#.###\n' +
        '.##.#\n' +
        '##.##\n' +
        '.#.#.\n' +
        '.##.#\n' || 1
        '#..#\n' +
        '.##.\n' +
        '.##.\n' +
        '#..#\n' || 2
        '#...#\n' +
        '.....\n' +
        '..#.#\n' +
        '.....\n' +
        '#.#.#\n' || 2
        '#...#..\n' +
        '.......\n' +
        '..#...#\n' +
        '.......\n' +
        '#...#..\n' +
        '.......\n' +
        '..#...#\n' || 2
        '.##..\n' +
        '.##.#\n' +
        '.....\n' +
        '#.##.\n' +
        '..##.\n' || 2
        '#.#.#\n' +
        '.....\n' +
        '#.#.#\n' +
        '.....\n' +
        '#.#.#\n' || 5
        '#####\n' +
        '#####\n' +
        '#####\n' +
        '#####\n' +
        '#####\n' || 30
    }
    @Unroll
    def "AnalyzeMap - part 2 - golden maps (#squareCountExpected)"() {
        expect:

        Day3.analyzeMapPart2(map) == squareCountExpected

        where:

        map       || squareCountExpected
        '#...#\n' +
        '.....\n' +
        '.....\n' +
        '.....\n' +
        '#...#\n' || 1
        '.#...\n' +
        '....#\n' +
        '.....\n' +
        '#....\n' +
        '...#.\n' || 1
        '..#..\n' +
        '.....\n' +
        '#...#\n' +
        '.....\n' +
        '..#..\n' || 1
        '....#..\n' +
        '.......\n' +
        '#......\n' +
        '.......\n' +
        '......#\n' +
        '.......\n' +
        '..#....\n' || 1
        '#..#..#\n' +
        '.......\n' +
        '.......\n' +
        '#..#..#\n' +
        '.......\n' +
        '.......\n' +
        '#..#..#\n' || 6
        '..#....\n' +
        '....#..\n' +
        '.#....#\n' +
        '...#...\n' +
        '#....#.\n' +
        '..#....\n' +
        '....#..\n' || 6
        '#.###\n' +
        '.##.#\n' +
        '##.##\n' +
        '.#.#.\n' +
        '.##.#\n' || 5
        '#######\n' +
        '#######\n' +
        '#######\n' +
        '#######\n' +
        '#######\n' +
        '#######\n' +
        '#######\n' || 196
    }
}
