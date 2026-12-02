package ro.rusu.greutate.core

import org.junit.Assert.assertEquals
import org.junit.Test

class WeightTest {
    @Test fun angleSixMetresOfSteel() {
        val w = weightOf(625.0, 6000.0, 7850.0)
        assertEquals(4.90625, w.kgPerM, 1e-9)
        assertEquals(29.4375, w.totalKg, 1e-9)
    }
}
