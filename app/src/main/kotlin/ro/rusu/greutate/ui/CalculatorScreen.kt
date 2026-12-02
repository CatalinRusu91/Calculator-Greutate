package ro.rusu.greutate.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import ro.rusu.greutate.core.AreaResult
import ro.rusu.greutate.core.Dim
import ro.rusu.greutate.core.SectionType
import ro.rusu.greutate.core.formatDim
import ro.rusu.greutate.core.formatKg
import ro.rusu.greutate.core.formatNumber
import ro.rusu.greutate.core.parseNumber
import ro.rusu.greutate.core.positiveFieldError
import ro.rusu.greutate.core.sectionArea
import ro.rusu.greutate.core.weightOf

private const val MUST_BE_POSITIVE = "Introdu o valoare mai mare decât 0"

private val stringMapSaver = listSaver<SnapshotStateMap<String, String>, String>(
    save = { m -> m.entries.map { "${it.key}\u0000${it.value}" } },
    restore = { l ->
        mutableStateMapOf<String, String>().apply {
            l.forEach { s -> s.split('\u0000', limit = 2).let { put(it[0], it.getOrElse(1) { "" }) } }
        }
    },
)

private fun key(section: SectionType, dim: Dim?) = "${section.name}.${dim?.name ?: "L"}"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(vm: AppViewModel, snackbar: SnackbarHostState) {
    val materials by vm.materials.collectAsStateWithLifecycle()
    var sectionName by rememberSaveable { mutableStateOf(SectionType.ANGLE.name) }
    val section = SectionType.valueOf(sectionName)
    val fields = rememberSaveable(saver = stringMapSaver) { mutableStateMapOf<String, String>() }
    val touched = rememberSaveable(saver = stringMapSaver) { mutableStateMapOf<String, String>() }
    var materialId by rememberSaveable { mutableStateOf(materials.first().id) }
    val material = materials.find { it.id == materialId } ?: materials.first()
    LaunchedEffect(materials) {
        if (materials.none { it.id == materialId }) materialId = materials.first().id
    }
    val scope = rememberCoroutineScope()

    val dims: Map<Dim, Double?> = section.dims.associateWith { parseNumber(fields[key(section, it)] ?: "") }
    val length = parseNumber(fields[key(section, null)] ?: "")
    val area = sectionArea(section, dims)
    val lengthOk = length != null && length > 0
    val weight = if (area is AreaResult.Ok && lengthOk) weightOf(area.mm2, length!!, material.densityKgM3) else null

    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Alege secțiunea", style = MaterialTheme.typography.labelLarge)
        SectionType.entries.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { type ->
                    SectionTile(type, selected = type == section, Modifier.weight(1f)) { sectionName = type.name }
                }
            }
        }

        val measurer = rememberTextMeasurer()
        val shapeColor = MaterialTheme.colorScheme.onSurface
        val labelColor = MaterialTheme.colorScheme.primary
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) { drawSection(section, shapeColor, measurer, labelColor) }

        val invalidDim = (area as? AreaResult.Invalid)
        (section.dims.map<Dim, Dim?> { it } + listOf(null)).chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { dim ->
                    val k = key(section, dim)
                    val error = when {
                        touched[k] == null -> null
                        else -> positiveFieldError(fields[k] ?: "")
                            ?: invalidDim?.takeIf { dim != null && it.dim == dim && it.message != MUST_BE_POSITIVE }?.message
                    }
                    OutlinedTextField(
                        value = fields[k] ?: "",
                        onValueChange = { fields[k] = it; touched[k] = "1" },
                        label = { Text(if (dim == null) "L (mm)" else "${dim.symbol} (mm)") },
                        singleLine = true,
                        isError = error != null,
                        supportingText = error?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        var expanded by rememberSaveable { mutableStateOf(false) }
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = "${material.name} – ${formatDim(material.densityKgM3)} kg/m³",
                onValueChange = {},
                readOnly = true,
                label = { Text("Material") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                    .fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                materials.forEach { m ->
                    DropdownMenuItem(
                        text = { Text("${m.name} – ${formatDim(m.densityKgM3)} kg/m³") },
                        onClick = { materialId = m.id; expanded = false },
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Greutate", style = MaterialTheme.typography.labelMedium)
                Text(
                    weight?.let { formatKg(it.totalKg) } ?: "–",
                    style = MaterialTheme.typography.headlineMedium,
                )
                if (weight != null && area is AreaResult.Ok) {
                    Text(
                        "${formatNumber(weight.kgPerM, 2)} kg/m · Aria ${formatNumber(area.mm2, 0)} mm²",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        Button(
            onClick = {
                if (weight != null && length != null) {
                    @Suppress("UNCHECKED_CAST")
                    vm.addToEstimate(section, dims as Map<Dim, Double>, length, material)
                    scope.launch { snackbar.showSnackbar("Adăugat în listă") }
                }
            },
            enabled = weight != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Adaugă în listă")
        }
    }
}

@Composable
private fun SectionTile(type: SectionType, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    OutlinedCard(
        onClick = onClick,
        modifier = modifier,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Canvas(Modifier.size(40.dp)) { drawSection(type, color) }
            Text(
                type.label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}
