package ro.rusu.greutate.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ro.rusu.greutate.core.Material
import ro.rusu.greutate.core.formatDim
import ro.rusu.greutate.core.parseNumber

@Composable
fun MaterialsScreen(vm: AppViewModel) {
    val materials by vm.materials.collectAsStateWithLifecycle()
    // null = closed; Material with empty id = new material
    var editing by remember { mutableStateOf<Material?>(null) }
    var confirmReset by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Text(
            "Materiale",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp),
        )
        LazyColumn(Modifier.weight(1f)) {
            items(materials, key = { it.id }) { m ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { editing = m }
                        .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(m.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text("${formatDim(m.densityKgM3)} kg/m³", style = MaterialTheme.typography.bodyMedium)
                    if (materials.size > 1) {
                        IconButton(onClick = { vm.removeMaterial(m.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Șterge ${m.name}")
                        }
                    }
                }
                HorizontalDivider()
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(onClick = { editing = Material("", "", 0.0) }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Adaugă material")
            }
            TextButton(onClick = { confirmReset = true }) { Text("Restabilește implicitele") }
        }
    }

    editing?.let { m ->
        MaterialDialog(
            initial = m,
            onDismiss = { editing = null },
            onSave = { name, density ->
                if (m.id.isEmpty()) vm.addMaterial(name, density) else vm.updateMaterial(m.copy(name = name, densityKgM3 = density))
                editing = null
            },
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Restabilești materialele implicite?") },
            text = { Text("Materialele adăugate sau modificate de tine se pierd. Lista de elemente nu se schimbă.") },
            confirmButton = {
                TextButton(onClick = { vm.resetMaterials(); confirmReset = false }) { Text("Restabilește") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Renunță") } },
        )
    }
}

@Composable
private fun MaterialDialog(initial: Material, onDismiss: () -> Unit, onSave: (String, Double) -> Unit) {
    var name by remember { mutableStateOf(initial.name) }
    var density by remember { mutableStateOf(if (initial.densityKgM3 > 0) formatDim(initial.densityKgM3) else "") }
    var tried by remember { mutableStateOf(false) }
    val d = parseNumber(density)
    val nameError = tried && name.isBlank()
    val densityError = tried && (d == null || d <= 0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isEmpty()) "Material nou" else "Editează materialul") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nume") },
                    singleLine = true,
                    isError = nameError,
                    supportingText = if (nameError) ({ Text("Introdu un nume") }) else null,
                )
                OutlinedTextField(
                    value = density,
                    onValueChange = { density = it },
                    label = { Text("Densitate (kg/m³)") },
                    singleLine = true,
                    isError = densityError,
                    supportingText = if (densityError) ({ Text("Introdu o valoare mai mare decât 0") }) else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                tried = true
                if (name.isNotBlank() && d != null && d > 0) onSave(name.trim(), d)
            }) { Text("Salvează") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Renunță") } },
    )
}
