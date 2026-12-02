package ro.rusu.greutate.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StorageCodecTest {
    private val estimate = Estimate()
        .add(SectionType.ANGLE, mapOf(Dim.A to 80.0, Dim.B to 50.0, Dim.T to 5.0), 6000.0, DEFAULT_MATERIALS.first())
        .add(SectionType.I_BEAM, mapOf(Dim.H to 200.0, Dim.B to 100.0, Dim.TW to 6.5, Dim.TF to 10.0), 1234.5, DEFAULT_MATERIALS[2])
        .let { it.setQuantity(it.items.last().id, 4) }

    @Test fun materialsRoundTrip() {
        val list = Materials.add(DEFAULT_MATERIALS, "Tablă, zincată", 7850.5)
        assertEquals(list, StorageCodec.decodeMaterials(StorageCodec.encodeMaterials(list)))
    }

    @Test fun estimateRoundTrip() =
        assertEquals(estimate, StorageCodec.decodeEstimate(StorageCodec.encodeEstimate(estimate)))

    @Test fun emptyEstimateRoundTrip() =
        assertEquals(Estimate(), StorageCodec.decodeEstimate(StorageCodec.encodeEstimate(Estimate())))

    @Test fun unknownVersionIsNull() = assertNull(StorageCodec.decodeEstimate("v9\n"))

    @Test fun garbageMaterialsIsNull() = assertNull(StorageCodec.decodeMaterials("garbage"))

    @Test fun emptyMaterialsListIsNull() = assertNull(StorageCodec.decodeMaterials("v1"))

    @Test fun badNumberInEstimateIsNull() =
        assertNull(StorageCodec.decodeEstimate("v1\n1\tANGLE\tA=x,B=50,T=5\t6000\tOțel\t7850\t1"))

    @Test fun unknownSectionIsNull() =
        assertNull(StorageCodec.decodeEstimate("v1\n1\tHEXAGON\tA=1\t6000\tOțel\t7850\t1"))

    @Test fun duplicateMaterialIdsIsNull() =
        assertNull(StorageCodec.decodeMaterials("v1\nx\tA\t1.0\nx\tB\t2.0"))

    @Test fun emptyMaterialIdIsNull() = assertNull(StorageCodec.decodeMaterials("v1\n\tA\t1.0"))

    @Test fun duplicateEstimateIdsIsNull() = assertNull(
        StorageCodec.decodeEstimate(
            "v1\n1\tPLATE\tB=1.0,T=1.0\t1.0\tO\t1.0\t1\n1\tPLATE\tB=1.0,T=1.0\t1.0\tO\t1.0\t1"
        )
    )
}
