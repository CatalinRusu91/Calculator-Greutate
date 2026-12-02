package ro.rusu.greutate.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MaterialTest {
    @Test fun defaultsHaveTwelveMaterialsStartingWithSteel() {
        assertEquals(12, DEFAULT_MATERIALS.size)
        assertEquals(Material("otel", "Oțel S235/S355", 7850.0), DEFAULT_MATERIALS.first())
        assertEquals(Material("sticla", "Sticlă", 2500.0), DEFAULT_MATERIALS.last())
    }

    @Test fun defaultIdsAreUnique() =
        assertEquals(DEFAULT_MATERIALS.size, DEFAULT_MATERIALS.map { it.id }.toSet().size)

    @Test fun removeKeepsLastMaterial() {
        val one = listOf(Material("otel", "Oțel", 7850.0))
        assertEquals(one, Materials.remove(one, "otel"))
    }

    @Test fun removeById() {
        val r = Materials.remove(DEFAULT_MATERIALS, "inox")
        assertEquals(11, r.size)
        assertFalse(r.any { it.id == "inox" })
    }

    @Test fun addGeneratesUniqueIds() {
        val a = Materials.add(DEFAULT_MATERIALS, "Tablă", 7850.0)
        val b = Materials.add(a, "Tablă 2", 7800.0)
        assertEquals(14, b.size)
        assertEquals(b.size, b.map { it.id }.toSet().size)
        assertEquals("Tablă 2", b.last().name)
        assertTrue(b.last().id.startsWith("custom-"))
    }

    @Test fun updateReplacesById() {
        val r = Materials.update(DEFAULT_MATERIALS, Material("otel", "Oțel S355", 7860.0))
        assertEquals(Material("otel", "Oțel S355", 7860.0), r.first())
        assertEquals(12, r.size)
    }

    @Test fun addNeverReusesIdOfDeletedMaterial() {
        val a = Materials.add(DEFAULT_MATERIALS, "Tablă", 7850.0)
        val deletedId = a.last().id
        val b = Materials.add(Materials.remove(a, deletedId), "Lemn OSB", 600.0)
        assertTrue(b.last().id != deletedId)
    }
}
