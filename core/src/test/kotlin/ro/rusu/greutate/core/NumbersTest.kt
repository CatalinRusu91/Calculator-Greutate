package ro.rusu.greutate.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NumbersTest {
    @Test fun parseCommaDecimal() = assertEquals(2.5, parseNumber("2,5"))
    @Test fun parseTrimsSpaces() = assertEquals(80.0, parseNumber(" 80 "))
    @Test fun parseTrailingComma() = assertEquals(6.0, parseNumber("6,"))
    @Test fun parseDotDecimal() = assertEquals(2.5, parseNumber("2.5"))
    @Test fun parseBlankIsNull() = assertNull(parseNumber(""))
    @Test fun parseGarbageIsNull() = assertNull(parseNumber("abc"))
    @Test fun parseInfinityIsNull() = assertNull(parseNumber("1e999"))
    @Test fun parseNaNIsNull() = assertNull(parseNumber("NaN"))

    @Test fun formatKgSmall() = assertEquals("20,10 kg", formatKg(20.1))
    @Test fun formatKgWithTonnes() = assertEquals("1.234,56 kg (1,23 t)", formatKg(1234.561))
    @Test fun formatKgRoundsHalfUp() = assertEquals("29,44 kg", formatKg(29.4375))

    @Test fun formatDimInteger() = assertEquals("80", formatDim(80.0))
    @Test fun formatDimDecimal() = assertEquals("2,5", formatDim(2.5))
    @Test fun formatDimThousands() = assertEquals("6000", formatDim(6000.0))

    @Test fun formatNumberGroupsThousands() = assertEquals("12.345,68", formatNumber(12345.678, 2))

    private val mustBePositive = "Introdu o valoare mai mare decât 0"

    @Test fun fieldErrorEmpty() = assertEquals(mustBePositive, positiveFieldError(""))
    @Test fun fieldErrorNegative() = assertEquals(mustBePositive, positiveFieldError("-3"))
    @Test fun fieldErrorGarbage() = assertEquals(mustBePositive, positiveFieldError("-"))
    @Test fun fieldErrorValid() = assertNull(positiveFieldError("0,5"))
    @Test fun fieldErrorTypingZeroPrefix() {
        assertNull(positiveFieldError("0"))
        assertNull(positiveFieldError("0,"))
        assertNull(positiveFieldError("0.0"))
    }
}
