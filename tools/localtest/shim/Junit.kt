// Local stand-in for the parts of JUnit 4 used by core tests (Maven is unreachable locally).
// CI uses real JUnit 4.13.2; tests must compile against both.
package org.junit

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
annotation class Test

object Assert {
    @JvmStatic
    fun assertEquals(expected: Any?, actual: Any?) {
        if (expected != actual) throw AssertionError("expected:<$expected> but was:<$actual>")
    }

    @JvmStatic
    fun assertEquals(expected: Double, actual: Double, delta: Double) {
        if (Math.abs(expected - actual) > delta) throw AssertionError("expected:<$expected> but was:<$actual>")
    }

    @JvmStatic
    fun assertTrue(condition: Boolean) {
        if (!condition) throw AssertionError("expected true")
    }

    @JvmStatic
    fun assertFalse(condition: Boolean) {
        if (condition) throw AssertionError("expected false")
    }

    @JvmStatic
    fun assertNull(value: Any?) {
        if (value != null) throw AssertionError("expected null but was:<$value>")
    }

    @JvmStatic
    fun assertNotNull(value: Any?) {
        if (value == null) throw AssertionError("expected not null")
    }
}
