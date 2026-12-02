package ro.rusu.greutate.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ro.rusu.greutate.core.Estimate
import ro.rusu.greutate.core.formatKg
import ro.rusu.greutate.core.toCsv
import ro.rusu.greutate.core.toShareText
import java.io.File

@Composable
fun EstimateScreen(vm: AppViewModel) {
    val estimate by vm.estimate.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Listă elemente", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Box {
                IconButton(onClick = { menu = true }, enabled = estimate.items.isNotEmpty()) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Opțiuni")
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("Partajează text") }, onClick = {
                        menu = false; shareText(context, estimate)
                    })
                    DropdownMenuItem(text = { Text("Partajează CSV") }, onClick = {
                        menu = false; shareCsv(context, estimate)
                    })
                    DropdownMenuItem(text = { Text("Golește lista") }, onClick = {
                        menu = false; confirmClear = true
                    })
                }
            }
        }

        if (estimate.items.isEmpty()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Lista e goală", style = MaterialTheme.typography.titleMedium)
                Text("Adaugă elemente din ecranul Calcul.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyColumn(Modifier.weight(1f)) {
                items(estimate.items, key = { it.id }) { item ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(item.description, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "${formatKg(item.unitKg)} / buc · total ${formatKg(item.rowKg)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextButton(onClick = { vm.setQuantity(item.id, item.quantity - 1) }) { Text("−") }
                        Text("${item.quantity}", fontWeight = FontWeight.Medium)
                        IconButton(onClick = { vm.setQuantity(item.id, item.quantity + 1) }) {
                            Icon(Icons.Default.Add, contentDescription = "Crește cantitatea")
                        }
                        IconButton(onClick = { vm.removeItem(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Șterge")
                        }
                    }
                    HorizontalDivider()
                }
            }
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Total: ${formatKg(estimate.totalKg)}",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Golești lista?") },
            text = { Text("Toate elementele din listă vor fi șterse.") },
            confirmButton = {
                TextButton(onClick = { vm.clearEstimate(); confirmClear = false }) { Text("Golește") }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Renunță") } },
        )
    }
}

private fun shareText(context: Context, estimate: Estimate) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, estimate.toShareText())
    }
    context.startActivity(Intent.createChooser(send, "Partajează lista"))
}

private fun shareCsv(context: Context, estimate: Estimate) {
    val file = File(context.cacheDir, "lista-greutati.csv")
    file.writeText("﻿" + estimate.toCsv(), Charsets.UTF_8)
    val uri = FileProvider.getUriForFile(context, "ro.rusu.greutate.files", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "Partajează CSV"))
}
