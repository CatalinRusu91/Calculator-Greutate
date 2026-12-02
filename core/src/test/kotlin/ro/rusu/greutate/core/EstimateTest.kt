package ro.rusu.greutate.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EstimateTest {
    private val steel = DEFAULT_MATERIALS.first()
    private val angleDims = mapOf(Dim.A to 80.0, Dim.B to 50.0, Dim.T to 5.0)

    private fun oneAngle() = Estimate().add(SectionType.ANGLE, angleDims, 6000.0, steel)

    @Test fun addedItemDescription() =
        assertEquals("Cornier 80×50×5, L=6000, Oțel S235/S355", oneAngle().items.single().description)

    @Test fun addedItemUnitWeight() = assertEquals(29.4375, oneAngle().items.single().unitKg, 1e-9)

    @Test fun addedItemStartsWithQuantityOne() = assertEquals(1, oneAngle().items.single().quantity)

    @Test fun setQuantityUpdatesRowAndTotal() {
        val e = oneAngle().let { it.setQuantity(it.items.single().id, 3) }
        assertEquals(88.3125, e.items.single().rowKg, 1e-9)
        assertEquals(88.3125, e.totalKg, 1e-9)
    }

    @Test fun quantityBelowOneIsCoercedToOne() {
        val e = oneAngle().let { it.setQuantity(it.items.single().id, 0) }
        assertEquals(1, e.items.single().quantity)
    }

    @Test fun rowKeepsDensityAfterMaterialEdited() {
        val e = oneAngle()
        Materials.update(DEFAULT_MATERIALS, steel.copy(densityKgM3 = 1.0))
        assertEquals(7850.0, e.items.single().densityKgM3, 0.0)
        assertEquals(29.4375, e.items.single().unitKg, 1e-9)
    }

    @Test fun idsAreUniqueAndRemoveWorks() {
        val e = oneAngle().add(SectionType.PLATE, mapOf(Dim.B to 100.0, Dim.T to 5.0), 1000.0, steel)
        assertEquals(2, e.items.map { it.id }.toSet().size)
        val r = e.remove(e.items.first().id)
        assertEquals(1, r.items.size)
        assertEquals(SectionType.PLATE, r.items.single().section)
    }

    @Test fun clearEmptiesList() = assertTrue(oneAngle().clear().items.isEmpty())

    @Test fun totalSumsRows() {
        val e = oneAngle().add(SectionType.PLATE, mapOf(Dim.B to 100.0, Dim.T to 5.0), 1000.0, steel)
        assertEquals(29.4375 + 3.925, e.totalKg, 1e-9)
    }
}
