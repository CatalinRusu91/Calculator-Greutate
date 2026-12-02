package ro.rusu.greutate.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SectionTest {
    private val eps = 1e-6
    private val mustBePositive = "Introdu o valoare mai mare decât 0"

    private fun ok(type: SectionType, vararg dims: Pair<Dim, Double?>): Double {
        val r = sectionArea(type, mapOf(*dims))
        assertTrue(r is AreaResult.Ok)
        return (r as AreaResult.Ok).mm2
    }

    private fun invalid(type: SectionType, vararg dims: Pair<Dim, Double?>) =
        sectionArea(type, mapOf(*dims))

    @Test fun plate() = assertEquals(500.0, ok(SectionType.PLATE, Dim.B to 100.0, Dim.T to 5.0), eps)

    @Test fun roundBar() = assertEquals(314.159265, ok(SectionType.ROUND_BAR, Dim.D to 20.0), eps)

    @Test fun roundTube() =
        assertEquals(537.212344, ok(SectionType.ROUND_TUBE, Dim.D to 60.0, Dim.T to 3.0), eps)

    @Test fun rectTube() =
        assertEquals(864.0, ok(SectionType.RECT_TUBE, Dim.B to 100.0, Dim.H to 50.0, Dim.T to 3.0), eps)

    @Test fun angleUnequal() =
        assertEquals(625.0, ok(SectionType.ANGLE, Dim.A to 80.0, Dim.B to 50.0, Dim.T to 5.0), eps)

    @Test fun channel() =
        assertEquals(582.0, ok(SectionType.CHANNEL, Dim.H to 100.0, Dim.B to 50.0, Dim.T to 3.0), eps)

    @Test fun iBeam() = assertEquals(
        3080.0,
        ok(SectionType.I_BEAM, Dim.H to 200.0, Dim.B to 100.0, Dim.TW to 6.0, Dim.TF to 10.0), eps
    )

    @Test fun tBeam() = assertEquals(
        1720.0,
        ok(SectionType.T_BEAM, Dim.B to 100.0, Dim.H to 100.0, Dim.TW to 8.0, Dim.TF to 10.0), eps
    )

    @Test fun missingDimIsInvalid() = assertEquals(
        AreaResult.Invalid(Dim.T, mustBePositive),
        invalid(SectionType.ANGLE, Dim.A to 80.0, Dim.B to 50.0)
    )

    @Test fun nullDimIsInvalid() = assertEquals(
        AreaResult.Invalid(Dim.T, mustBePositive),
        invalid(SectionType.ANGLE, Dim.A to 80.0, Dim.B to 50.0, Dim.T to null)
    )

    @Test fun zeroDimIsInvalid() = assertEquals(
        AreaResult.Invalid(Dim.T, mustBePositive),
        invalid(SectionType.ANGLE, Dim.A to 80.0, Dim.B to 50.0, Dim.T to 0.0)
    )

    @Test fun negativeDimIsInvalid() = assertEquals(
        AreaResult.Invalid(Dim.A, mustBePositive),
        invalid(SectionType.ANGLE, Dim.A to -1.0, Dim.B to 50.0, Dim.T to 5.0)
    )

    @Test fun firstInvalidDimInOrderIsReported() = assertEquals(
        AreaResult.Invalid(Dim.A, mustBePositive),
        invalid(SectionType.ANGLE, Dim.B to 0.0)
    )

    @Test fun roundTubeTooThick() = assertEquals(
        AreaResult.Invalid(Dim.T, "Grosimea trebuie să fie mai mică decât D/2"),
        invalid(SectionType.ROUND_TUBE, Dim.D to 60.0, Dim.T to 30.0)
    )

    @Test fun rectTubeTooThick() = assertEquals(
        AreaResult.Invalid(Dim.T, "Grosimea trebuie să fie mai mică decât jumătate din latura mică"),
        invalid(SectionType.RECT_TUBE, Dim.B to 100.0, Dim.H to 50.0, Dim.T to 25.0)
    )

    @Test fun angleTooThick() = assertEquals(
        AreaResult.Invalid(Dim.T, "Grosimea trebuie să fie mai mică decât latura mică"),
        invalid(SectionType.ANGLE, Dim.A to 80.0, Dim.B to 50.0, Dim.T to 50.0)
    )

    @Test fun channelTooThickForHeight() = assertEquals(
        AreaResult.Invalid(Dim.T, "Grosimea trebuie să fie mai mică decât H/2 și decât B"),
        invalid(SectionType.CHANNEL, Dim.H to 20.0, Dim.B to 50.0, Dim.T to 10.0)
    )

    @Test fun channelTooThickForFlange() = assertEquals(
        AreaResult.Invalid(Dim.T, "Grosimea trebuie să fie mai mică decât H/2 și decât B"),
        invalid(SectionType.CHANNEL, Dim.H to 100.0, Dim.B to 5.0, Dim.T to 5.0)
    )

    @Test fun iBeamFlangeTooThick() = assertEquals(
        AreaResult.Invalid(Dim.TF, "Talpa (tf) trebuie să fie mai mică decât H/2"),
        invalid(SectionType.I_BEAM, Dim.H to 200.0, Dim.B to 100.0, Dim.TW to 6.0, Dim.TF to 100.0)
    )

    @Test fun iBeamWebWiderThanFlange() = assertEquals(
        AreaResult.Invalid(Dim.TW, "Inima (tw) nu poate fi mai lată decât B"),
        invalid(SectionType.I_BEAM, Dim.H to 200.0, Dim.B to 100.0, Dim.TW to 101.0, Dim.TF to 10.0)
    )

    @Test fun tBeamFlangeTooThick() = assertEquals(
        AreaResult.Invalid(Dim.TF, "Talpa (tf) trebuie să fie mai mică decât H"),
        invalid(SectionType.T_BEAM, Dim.B to 100.0, Dim.H to 100.0, Dim.TW to 8.0, Dim.TF to 100.0)
    )

    @Test fun tBeamWebWiderThanFlange() = assertEquals(
        AreaResult.Invalid(Dim.TW, "Inima (tw) nu poate fi mai lată decât B"),
        invalid(SectionType.T_BEAM, Dim.B to 100.0, Dim.H to 100.0, Dim.TW to 120.0, Dim.TF to 10.0)
    )

    @Test fun sectionDimsOrder() {
        assertEquals(listOf(Dim.A, Dim.B, Dim.T), SectionType.ANGLE.dims)
        assertEquals(listOf(Dim.H, Dim.B, Dim.TW, Dim.TF), SectionType.I_BEAM.dims)
        assertEquals("t", Dim.T.symbol)
    }
}
