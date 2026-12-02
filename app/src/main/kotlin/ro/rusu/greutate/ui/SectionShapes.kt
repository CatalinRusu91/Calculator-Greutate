package ro.rusu.greutate.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ro.rusu.greutate.core.Dim
import ro.rusu.greutate.core.SectionType

/** Polygons in a unit square (0..1). Round sections are handled separately. */
private val polygons: Map<SectionType, List<Pair<Float, Float>>> = mapOf(
    SectionType.PLATE to listOf(0.05f to 0.38f, 0.95f to 0.38f, 0.95f to 0.62f, 0.05f to 0.62f),
    SectionType.ANGLE to listOf(
        0.2f to 0.05f, 0.35f to 0.05f, 0.35f to 0.8f, 0.95f to 0.8f, 0.95f to 0.95f, 0.2f to 0.95f
    ),
    SectionType.CHANNEL to listOf(
        0.2f to 0.1f, 0.8f to 0.1f, 0.8f to 0.22f, 0.32f to 0.22f,
        0.32f to 0.78f, 0.8f to 0.78f, 0.8f to 0.9f, 0.2f to 0.9f
    ),
    SectionType.I_BEAM to listOf(
        0.15f to 0.08f, 0.85f to 0.08f, 0.85f to 0.2f, 0.56f to 0.2f, 0.56f to 0.8f, 0.85f to 0.8f,
        0.85f to 0.92f, 0.15f to 0.92f, 0.15f to 0.8f, 0.44f to 0.8f, 0.44f to 0.2f, 0.15f to 0.2f
    ),
    SectionType.T_BEAM to listOf(
        0.1f to 0.1f, 0.9f to 0.1f, 0.9f to 0.24f, 0.57f to 0.24f,
        0.57f to 0.92f, 0.43f to 0.92f, 0.43f to 0.24f, 0.1f to 0.24f
    ),
)

/** Where each dimension's letter is drawn, in the same unit square (may fall outside it). */
private val labelAnchors: Map<SectionType, List<Triple<Dim, Float, Float>>> = mapOf(
    SectionType.PLATE to listOf(Triple(Dim.B, 0.5f, 0.76f), Triple(Dim.T, 1.07f, 0.5f)),
    SectionType.ROUND_BAR to listOf(Triple(Dim.D, 0.5f, 0.4f)),
    SectionType.ROUND_TUBE to listOf(Triple(Dim.D, 0.5f, -0.09f), Triple(Dim.T, 1.07f, 0.5f)),
    SectionType.RECT_TUBE to listOf(Triple(Dim.B, 0.5f, 0.9f), Triple(Dim.H, -0.07f, 0.5f), Triple(Dim.T, 0.5f, 0.38f)),
    SectionType.ANGLE to listOf(Triple(Dim.A, 0.08f, 0.5f), Triple(Dim.B, 0.6f, 1.07f), Triple(Dim.T, 0.275f, -0.06f)),
    SectionType.CHANNEL to listOf(Triple(Dim.H, 0.08f, 0.5f), Triple(Dim.B, 0.5f, -0.01f), Triple(Dim.T, 0.43f, 0.5f)),
    SectionType.I_BEAM to listOf(
        Triple(Dim.H, 0.04f, 0.5f), Triple(Dim.B, 0.5f, -0.03f), Triple(Dim.TW, 0.67f, 0.5f), Triple(Dim.TF, 0.97f, 0.14f)
    ),
    SectionType.T_BEAM to listOf(
        Triple(Dim.B, 0.5f, -0.01f), Triple(Dim.H, 0.27f, 0.6f), Triple(Dim.TW, 0.69f, 0.6f), Triple(Dim.TF, 1.02f, 0.17f)
    ),
)

/**
 * Draws the cross-section outline with a 15% fill. With [textMeasurer] set, the shape is inset
 * and each dimension's symbol is drawn in [labelColor].
 */
fun DrawScope.drawSection(
    type: SectionType,
    color: Color,
    textMeasurer: TextMeasurer? = null,
    labelColor: Color = color,
) {
    val inset = if (textMeasurer != null) 0.16f else 0.04f
    val side = minOf(size.width, size.height)
    val ox = (size.width - side) / 2
    val oy = (size.height - side) / 2
    fun p(x: Float, y: Float) = Offset(ox + (inset + x * (1 - 2 * inset)) * side, oy + (inset + y * (1 - 2 * inset)) * side)
    val strokeWidth = side * if (textMeasurer != null) 0.012f else 0.04f

    val path = Path()
    when (type) {
        SectionType.ROUND_BAR, SectionType.ROUND_TUBE -> {
            val c = p(0.5f, 0.5f)
            val r = 0.45f * (1 - 2 * inset) * side
            path.addOval(androidx.compose.ui.geometry.Rect(c, r))
            if (type == SectionType.ROUND_TUBE) {
                path.fillType = PathFillType.EvenOdd
                path.addOval(androidx.compose.ui.geometry.Rect(c, r * 0.72f))
            }
        }
        SectionType.RECT_TUBE -> {
            path.fillType = PathFillType.EvenOdd
            path.addRect(androidx.compose.ui.geometry.Rect(p(0.1f, 0.22f), p(0.9f, 0.78f)))
            path.addRect(androidx.compose.ui.geometry.Rect(p(0.2f, 0.32f), p(0.8f, 0.68f)))
        }
        else -> {
            val pts = polygons.getValue(type)
            path.moveTo(p(pts[0].first, pts[0].second).x, p(pts[0].first, pts[0].second).y)
            pts.drop(1).forEach { (x, y) -> val o = p(x, y); path.lineTo(o.x, o.y) }
            path.close()
        }
    }
    drawPath(path, color.copy(alpha = 0.15f))
    drawPath(path, color, style = Stroke(width = strokeWidth))

    if (textMeasurer != null) {
        if (type == SectionType.ROUND_BAR) {
            drawLine(labelColor, p(0.07f, 0.5f), p(0.93f, 0.5f), strokeWidth)
        }
        val style = TextStyle(color = labelColor, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        labelAnchors.getValue(type).forEach { (dim, x, y) ->
            val layout = textMeasurer.measure(dim.symbol, style)
            val c = p(x, y)
            drawText(layout, topLeft = Offset(c.x - layout.size.width / 2f, c.y - layout.size.height / 2f))
        }
    }
}
