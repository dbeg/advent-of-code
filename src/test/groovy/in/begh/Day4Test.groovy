package in.begh

import spock.lang.Specification
import spock.lang.Unroll

class Day4Test extends Specification {
    def "GenerateInstructions - empty barcode (#barcode)"() {
        when:

        Day4.generateInstructions(barcode)

        then:

        thrown(IllegalArgumentException)

        where:

        barcode << ['', ' ', null]
    }

    def "GenerateInstructions - invalid barcode (#barcode)"() {
        when:

        Day4.generateInstructions(barcode)

        then:

        thrown(IllegalArgumentException)

        where:

        barcode << ['abc', '123', '!', 'redblue', 'roygbv?z']
    }

    @Unroll
    def "GenerateInstructions - golden barcodes (#barcode -> #minInstructionsExpected)"() {
        expect:

        Day4.generateInstructions(barcode) == minInstructionsExpected

        where:

        barcode      || minInstructionsExpected
        'rgbrgbrgbr' || 3
        '?rv'        || 2
        'o??v???y'   || 5
        '??b?????'   || 1
        '???'        || 1
        'rgbrgbrgb'  || 3
    }
}
