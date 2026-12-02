package ro.rusu.greutate.core

import kotlin.math.PI
import kotlin.math.min

/** A named dimension of a cross-section, in mm. */
enum class Dim(val symbol: String) { A("A"), B("B"), D("D"), H("H"), T("t"), TW("tw"), TF("tf") }

enum class SectionType(val label: String, val dims: List<Dim>) {
    PLATE("Placă", listOf(Dim.B, Dim.T)),
    ROUND_BAR("Bară rotundă", listOf(Dim.D)),
    ROUND_TUBE("Țeavă rotundă", listOf(Dim.D, Dim.T)),
    RECT_TUBE("Țeavă rectangulară", listOf(Dim.B, Dim.H, Dim.T)),
    ANGLE("Cornier", listOf(Dim.A, Dim.B, Dim.T)),
    CHANNEL("Profil U", listOf(Dim.H, Dim.B, Dim.T)),
    I_BEAM("Profil I", listOf(Dim.H, Dim.B, Dim.TW, Dim.TF)),
    T_BEAM("Profil T", listOf(Dim.B, Dim.H, Dim.TW, Dim.TF)),
}

sealed interface AreaResult {
    data class Ok(val mm2: Double) : AreaResult
    data class Invalid(val dim: Dim, val message: String) : AreaResult
}

private const val MUST_BE_POSITIVE = "Introdu o valoare mai mare decât 0"
private const val WEB_TOO_WIDE = "Inima (tw) nu poate fi mai lată decât B"

/** Cross-section area in mm² from dimensions in mm (sharp corners, no fillets). */
fun sectionArea(type: SectionType, dims: Map<Dim, Double?>): AreaResult {
    for (d in type.dims) {
        val v = dims[d]
        if (v == null || !v.isFinite() || v <= 0.0) return AreaResult.Invalid(d, MUST_BE_POSITIVE)
    }
    fun v(d: Dim) = dims.getValue(d)!!
    return when (type) {
        SectionType.PLATE -> AreaResult.Ok(v(Dim.B) * v(Dim.T))
        SectionType.ROUND_BAR -> AreaResult.Ok(PI * v(Dim.D) * v(Dim.D) / 4)
        SectionType.ROUND_TUBE -> {
            val d = v(Dim.D); val t = v(Dim.T)
            if (2 * t >= d) AreaResult.Invalid(Dim.T, "Grosimea trebuie să fie mai mică decât D/2")
            else AreaResult.Ok(PI / 4 * (d * d - (d - 2 * t) * (d - 2 * t)))
        }
        SectionType.RECT_TUBE -> {
            val b = v(Dim.B); val h = v(Dim.H); val t = v(Dim.T)
            if (2 * t >= min(b, h)) AreaResult.Invalid(Dim.T, "Grosimea trebuie să fie mai mică decât jumătate din latura mică")
            else AreaResult.Ok(b * h - (b - 2 * t) * (h - 2 * t))
        }
        SectionType.ANGLE -> {
            val a = v(Dim.A); val b = v(Dim.B); val t = v(Dim.T)
            if (t >= min(a, b)) AreaResult.Invalid(Dim.T, "Grosimea trebuie să fie mai mică decât latura mică")
            else AreaResult.Ok(t * (a + b - t))
        }
        SectionType.CHANNEL -> {
            val h = v(Dim.H); val b = v(Dim.B); val t = v(Dim.T)
            if (2 * t >= h || t >= b) AreaResult.Invalid(Dim.T, "Grosimea trebuie să fie mai mică decât H/2 și decât B")
            else AreaResult.Ok(t * (h + 2 * b - 2 * t))
        }
        SectionType.I_BEAM -> {
            val h = v(Dim.H); val b = v(Dim.B); val tw = v(Dim.TW); val tf = v(Dim.TF)
            when {
                2 * tf >= h -> AreaResult.Invalid(Dim.TF, "Talpa (tf) trebuie să fie mai mică decât H/2")
                tw > b -> AreaResult.Invalid(Dim.TW, WEB_TOO_WIDE)
                else -> AreaResult.Ok(2 * b * tf + (h - 2 * tf) * tw)
            }
        }
        SectionType.T_BEAM -> {
            val b = v(Dim.B); val h = v(Dim.H); val tw = v(Dim.TW); val tf = v(Dim.TF)
            when {
                tf >= h -> AreaResult.Invalid(Dim.TF, "Talpa (tf) trebuie să fie mai mică decât H")
                tw > b -> AreaResult.Invalid(Dim.TW, WEB_TOO_WIDE)
                else -> AreaResult.Ok(b * tf + (h - tf) * tw)
            }
        }
    }
}
