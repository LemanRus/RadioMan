package com.lemanrus.radioman.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class E24NominalsTest {
    @Test
    fun standardResistor_roundTrip() {
        val result = E24Nominals.calculateStandardResistor(4700.0, true)
        assertEquals(4700.0, result, 0.01)
    }
}

class E24NominalsEdgeCasesTest {
    @Test
    fun zeroNegativeAndNonFinite_returnZeroWithoutHanging() {
        assertEquals(0.0, E24Nominals.calculateStandardResistor(0.0, true), 0.0)
        assertEquals(0.0, E24Nominals.calculateStandardResistor(-5.0, false), 0.0)
        assertEquals(0.0, E24Nominals.calculateStandardResistor(Double.NaN, true), 0.0)
        assertEquals(0.0, E24Nominals.calculateStandardResistor(Double.POSITIVE_INFINITY, true), 0.0)
    }

    @Test
    fun ledZeroCurrent_isInvalidInput() {
        val result = LedCalculator.calculate("5", "2", "0", "1")
        assertEquals(ValueFormatter.INVALID, result.resistance)
    }
}

class UnitConverterTest {
    @Test
    fun sameUnit_returnsValue() {
        assertEquals("10", UnitConverter.convert("10", "см", "см"))
    }

    @Test
    fun cmToMm() {
        assertEquals("100", UnitConverter.convert("10", "см", "мм"))
    }
}

class LedCalculatorTest {
    @Test
    fun lowVoltage_returnsError() {
        val result = LedCalculator.calculate("3", "3", "20", "1")
        assert(result.resistance.contains("малое"))
    }
}

class ParallelResistorCalculatorTest {
    @Test
    fun twoEqualResistors() {
        assertEquals("5 Ом", ParallelResistorCalculator.calculate(listOf("10", "10")))
    }
}

class ValueFormatterGTest {
    @Test
    fun matchesPythonG() {
        assertEquals("10.0935", ValueFormatter.g(10.093535783537956))
        assertEquals("29", ValueFormatter.g(29.000000000000004))
        assertEquals("0.578704", ValueFormatter.g(0.5787037037037036))
        assertEquals("462.963", ValueFormatter.g(462.96296296296293))
        assertEquals("0.0001", ValueFormatter.g(0.0001))
        assertEquals("1e-05", ValueFormatter.g(0.00001))
        assertEquals("1e+06", ValueFormatter.g(1_000_000.0))
        assertEquals("123457", ValueFormatter.g(123456.7))
        assertEquals("1.23457e+06", ValueFormatter.g(1234567.0))
        assertEquals("0", ValueFormatter.g(0.0))
        assertEquals("-2.5", ValueFormatter.g(-2.5))
    }

    @Test
    fun ledResultMatchesKivyFormat() {
        val r = LedCalculator.calculate("12", "2", "20", "3")
        assertEquals("300 Ом", r.resistance)
        assertEquals("600 мВт", r.power)
        assertEquals("60 мА", r.current)
    }

    @Test
    fun resistorFormatUsesSixSignificantDigits() {
        assertEquals("1.2 кОм", ValueFormatter.formatResistor(1200.0000000000002))
    }
}
