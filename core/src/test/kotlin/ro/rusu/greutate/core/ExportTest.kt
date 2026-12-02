package ro.rusu.greutate.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportTest {
    private val estimate = Estimate()
        .add(SectionType.ANGLE, mapOf(Dim.A to 80.0, Dim.B to 50.0, Dim.T to 5.0), 6000.0, DEFAULT_MATERIALS.first())
        .let { it.setQuantity(it.items.single().id, 3) }

    @Test fun csvHeader() = assertEquals(
        "Nr;Element;Cantitate (buc);Greutate unitară (kg);Greutate totală (kg)",
        estimate.toCsv().lines()[0]
    )

    @Test fun csvRow() = assertEquals(
        "1;Cornier 80×50×5, L=6000, Oțel S235/S355;3;29,44;88,31",
        estimate.toCsv().lines()[1]
    )

    @Test fun csvTotal() = assertEquals("TOTAL;;;;88,31", estimate.toCsv().lines().last())

    @Test fun shareTextStartsWithTitle() = assertTrue(estimate.toShareText().startsWith("Listă greutăți"))

    @Test fun shareTextRow() = assertTrue(
        estimate.toShareText().lines().contains("1. Cornier 80×50×5, L=6000, Oțel S235/S355 — 3 buc × 29,44 kg = 88,31 kg")
    )

    @Test fun shareTextEndsWithTotal() = assertTrue(estimate.toShareText().endsWith("Total: 88,31 kg"))
}
