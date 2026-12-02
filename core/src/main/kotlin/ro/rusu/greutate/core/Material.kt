package ro.rusu.greutate.core

data class Material(val id: String, val name: String, val densityKgM3: Double)

val DEFAULT_MATERIALS: List<Material> = listOf(
    Material("otel", "Oțel S235/S355", 7850.0),
    Material("inox", "Inox", 7900.0),
    Material("aluminiu", "Aluminiu", 2700.0),
    Material("cupru", "Cupru", 8960.0),
    Material("alama", "Alamă", 8500.0),
    Material("zinc-titan", "Zinc-titan", 7200.0),
    Material("fonta", "Fontă", 7200.0),
    Material("beton", "Beton armat", 2500.0),
    Material("lemn-rasinoase", "Lemn rășinoase", 500.0),
    Material("lemn-stejar", "Lemn stejar", 700.0),
    Material("pvc", "PVC", 1400.0),
    Material("sticla", "Sticlă", 2500.0),
)

object Materials {
    fun add(list: List<Material>, name: String, density: Double): List<Material> {
        // Random ids are never reused, so a stale selection can't silently match a new material.
        val ids = list.map { it.id }.toSet()
        var id: String
        do { id = "custom-" + java.util.UUID.randomUUID().toString().take(8) } while (id in ids)
        return list + Material(id, name, density)
    }

    fun update(list: List<Material>, m: Material): List<Material> =
        list.map { if (it.id == m.id) m else it }

    /** Removes by id, but never removes the last remaining material. */
    fun remove(list: List<Material>, id: String): List<Material> =
        if (list.size <= 1) list else list.filterNot { it.id == id }
}
