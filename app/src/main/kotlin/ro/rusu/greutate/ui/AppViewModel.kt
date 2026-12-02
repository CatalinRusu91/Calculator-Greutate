package ro.rusu.greutate.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ro.rusu.greutate.core.DEFAULT_MATERIALS
import ro.rusu.greutate.core.Dim
import ro.rusu.greutate.core.Estimate
import ro.rusu.greutate.core.Material
import ro.rusu.greutate.core.Materials
import ro.rusu.greutate.core.SectionType
import ro.rusu.greutate.core.StorageCodec

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("greutate", Context.MODE_PRIVATE)

    private val _materials = MutableStateFlow(
        prefs.getString(KEY_MATERIALS, null)?.let(StorageCodec::decodeMaterials) ?: DEFAULT_MATERIALS
    )
    val materials: StateFlow<List<Material>> = _materials.asStateFlow()

    private val _estimate = MutableStateFlow(
        prefs.getString(KEY_ESTIMATE, null)?.let(StorageCodec::decodeEstimate) ?: Estimate()
    )
    val estimate: StateFlow<Estimate> = _estimate.asStateFlow()

    private fun setMaterials(list: List<Material>) {
        _materials.value = list
        prefs.edit().putString(KEY_MATERIALS, StorageCodec.encodeMaterials(list)).apply()
    }

    private fun setEstimate(e: Estimate) {
        _estimate.value = e
        prefs.edit().putString(KEY_ESTIMATE, StorageCodec.encodeEstimate(e)).apply()
    }

    fun addToEstimate(section: SectionType, dims: Map<Dim, Double>, lengthMm: Double, material: Material) =
        setEstimate(_estimate.value.add(section, dims, lengthMm, material))

    fun setQuantity(id: Long, q: Int) = setEstimate(_estimate.value.setQuantity(id, q))
    fun removeItem(id: Long) = setEstimate(_estimate.value.remove(id))
    fun clearEstimate() = setEstimate(_estimate.value.clear())

    fun addMaterial(name: String, density: Double) = setMaterials(Materials.add(_materials.value, name, density))
    fun updateMaterial(m: Material) = setMaterials(Materials.update(_materials.value, m))
    fun removeMaterial(id: String) = setMaterials(Materials.remove(_materials.value, id))
    fun resetMaterials() = setMaterials(DEFAULT_MATERIALS)

    private companion object {
        const val KEY_MATERIALS = "materials"
        const val KEY_ESTIMATE = "estimate"
    }
}
