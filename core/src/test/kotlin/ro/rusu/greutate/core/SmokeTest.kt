package ro.rusu.greutate.core

import org.junit.Assert.assertEquals
import org.junit.Test

class SmokeTest {
    @Test
    fun coreVersionIsSet() {
        assertEquals("1", CORE_VERSION)
    }
}
