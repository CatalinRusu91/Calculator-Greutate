package ro.rusu.greutate.core

data class Weight(val kgPerM: Double, val totalKg: Double)

/** Area in mm², length in mm, density in kg/m³. */
fun weightOf(areaMm2: Double, lengthMm: Double, densityKgM3: Double): Weight {
    val kgPerM = areaMm2 * 1e-6 * densityKgM3
    return Weight(kgPerM, kgPerM * lengthMm / 1000.0)
}
