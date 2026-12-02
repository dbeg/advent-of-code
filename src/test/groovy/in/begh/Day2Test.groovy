package in.begh

import spock.lang.Specification
import spock.lang.Unroll

class Day2Test extends Specification {
    @Unroll
    def "CalculateDistance - empty instructions (#instructions)"() {
        when:

        Day2.calculateDistance(instructions)

        then:

        thrown(IllegalArgumentException)

        where:

        instructions << ['', ' ', null]
    }

    @Unroll
    def "CalculateDistance - invalid instructions (#instructions)"() {
        when:

        Day2.calculateDistance(instructions)

        then:

        thrown(IllegalArgumentException)

        where:

        instructions << ['abc', '123', '!', 'redblue']
    }

    @Unroll
    def "CalculateDistance - golden instructions (#instructions)"() {
        expect:

        Day2.calculateDistance(instructions) == distanceExpected

        where:

        instructions || distanceExpected
        'obbvb'      || 16
        'roygbv'     || 11
        'vbgyor'     || 30
        'vvvvvv'     || 35
    }

    @Unroll
    def "RearrangeInstructions - golden instructions (#instructions)"() {
        given:

        String rearrangedInstructions = Day2.rearrangeInstructions(instructions)

        expect:

        rearrangedInstructions == rearrangedInstructionsExpected
        Day2.calculateDistance(rearrangedInstructions) == distanceExpected

        where:

        instructions         | rearrangedInstructionsExpected || distanceExpected
        'rybryb'             | 'rrbbyy'                       || 32
        'vrvbvg'             | 'rvvvbg'                       || 33
        'groovyyoyo'         | 'rvgyyyoooo'                   || 55
        'roygbvroygbvroygbv' | 'rrrvvvbbbgggyyyooo'           || 103
    }
}
