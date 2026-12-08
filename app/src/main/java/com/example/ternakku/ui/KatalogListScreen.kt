package com.example.ternakku.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ternakku.datamodel.Katalog

@Composable
fun KatalogListScreen(
    viewModel: KatalogViewModel,
    onAdd: () -> Unit,
    onEdit: (Katalog) -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var itemToDelete by remember { mutableStateOf<Katalog?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Text("+") }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Katalog Hewan", style = MaterialTheme.typography.headlineSmall)
                TextButton(onClick = onLogout) { Text("Logout") }
            }
            Spacer(Modifier.height(8.dp))

            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.error != null -> Column(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.error!!, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { viewModel.load() }) { Text("Coba lagi") }
                }
                state.items.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text("Belum ada data hewan")
                }
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.items) { item ->
                        KatalogItemCard(
                            item = item,
                            onEdit = { onEdit(item) },
                            onDelete = { itemToDelete = item }
                        )
                    }
                }
            }
        }
    }

    itemToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Hapus data?") },
            text = { Text("${item.nama} akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    item.id?.let { viewModel.delete(it) }
                    itemToDelete = null
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun KatalogItemCard(
    item: Katalog,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(item.nama, style = MaterialTheme.typography.titleMedium)
            Text(item.jenis, style = MaterialTheme.typography.bodyMedium)
            Text("Rp ${item.harga}", style = MaterialTheme.typography.bodyMedium)
            if (item.deskripsi.isNotBlank()) {
                Text(item.deskripsi, style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onDelete) { Text("Hapus") }
            }
        }
    }
}
