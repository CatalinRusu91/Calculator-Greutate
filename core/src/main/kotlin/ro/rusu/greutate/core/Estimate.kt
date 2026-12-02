package ro.rusu.greutate.core

/**
 * One row of the estimate. Stores the material's name and density at the time it was added,
 * so later edits to the material list do not change existing rows.
 */
data class EstimateItem(
    val id: Long,
    val section: SectionType,
    val dims: Map<Dim, Double>,
    val lengthMm: Double,
    val materialName: String,
    val densityKgM3: Double,
    val quantity: Int,
) {
    val unitKg: Double
        get() = when (val a = sectionArea(section, dims)) {
            is AreaResult.Ok -> weightOf(a.mm2, lengthMm, densityKgM3).totalKg
            is AreaResult.Invalid -> 0.0
        }

    val rowKg: Double get() = unitKg * quantity

    val description: String
        get() {
            val size = section.dims.joinToString("×") { formatDim(dims[it] ?: 0.0) }
            return "${section.label} $size, L=${formatDim(lengthMm)}, $materialName"
        }
}

data class Estimate(val items: List<EstimateItem> = emptyList()) {
    val totalKg: Double get() = items.sumOf { it.rowKg }

    fun add(section: SectionType, dims: Map<Dim, Double>, lengthMm: Double, material: Material): Estimate {
        val id = (items.maxOfOrNull { it.id } ?: 0L) + 1
        val item = EstimateItem(id, section, dims, lengthMm, material.name, material.densityKgM3, 1)
        return copy(items = items + item)
    }

    fun remove(id: Long): Estimate = copy(items = items.filterNot { it.id == id })

    fun setQuantity(id: Long, q: Int): Estimate =
        copy(items = items.map { if (it.id == id) it.copy(quantity = q.coerceAtLeast(1)) else it })

    fun clear(): Estimate = Estimate()
}
