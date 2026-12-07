package in.begh

import spock.lang.Specification

class Day5Test extends Specification {
    def "PushButtons - golden numbers"() {
        given:

        def buttonsString = '[9] [*9] [/2] [1->9] [oct] [bksp]'

        when:

        def buttons = Day5.convertButtonsStringToList(buttonsString)
        def tuples = Day5.generateTuples(buttons, 3)
        def numbers = Day5.getNumbers(tuples)

        then:

        numbers.unique().sum() == 4268
    }

    def "PushButtons - part 2 - golden numbers"() {
        given:

        def buttonsString = '[9] [*9] [/2] [1->9] [oct] [bksp]'

        when:

        def buttons = Day5.convertButtonsStringToList(buttonsString)
        def sum = Day5.part2(buttons)

        then:

        sum == 35_332_647
    }
}
