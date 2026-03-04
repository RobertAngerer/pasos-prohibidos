package com.example.pasosprohibidos.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.pasosprohibidos.data.Figure
import com.example.pasosprohibidos.data.FigureLevel
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiguresScreen(
    figuresFlow: Flow<List<Figure>>,
    onAddFigure: (Figure) -> Unit,
    onUpdateFigure: (Figure) -> Unit,
    onDeleteFigure: (Figure) -> Unit
) {
    val figures by figuresFlow.collectAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }
    var editingFigure by remember { mutableStateOf<Figure?>(null) }
    var selectedLevel by remember { mutableStateOf<FigureLevel?>(null) }

    val filteredFigures = if (selectedLevel != null) {
        figures.filter { it.level == selectedLevel }
    } else {
        figures
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Figures") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingFigure = null
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add figure")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Level filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedLevel == null,
                    onClick = { selectedLevel = null },
                    label = { Text("All") }
                )
                FigureLevel.entries.forEach { level ->
                    FilterChip(
                        selected = selectedLevel == level,
                        onClick = {
                            selectedLevel = if (selectedLevel == level) null else level
                        },
                        label = { Text(level.name.lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            if (filteredFigures.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "No figures yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Tap + to add your first figure",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    )
                ) {
                    items(filteredFigures, key = { it.id }) { figure ->
                        FigureCard(
                            figure = figure,
                            onEdit = {
                                editingFigure = figure
                                showDialog = true
                            },
                            onDelete = { onDeleteFigure(figure) }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        FigureDialog(
            figure = editingFigure,
            onDismiss = { showDialog = false },
            onSave = { figure ->
                if (editingFigure != null) {
                    onUpdateFigure(figure)
                } else {
                    onAddFigure(figure)
                }
                showDialog = false
            }
        )
    }
}

@Composable
private fun FigureCard(
    figure: Figure,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val uriHandler = LocalUriHandler.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = figure.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = figure.level.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelMedium,
                        color = when (figure.level) {
                            FigureLevel.BEGINNER -> MaterialTheme.colorScheme.primary
                            FigureLevel.IMPROVER -> MaterialTheme.colorScheme.tertiary
                            FigureLevel.INTERMEDIATE -> MaterialTheme.colorScheme.error
                        }
                    )
                }
                Row {
                    if (!figure.videoUrl.isNullOrBlank()) {
                        IconButton(onClick = {
                            try {
                                uriHandler.openUri(figure.videoUrl)
                            } catch (_: Exception) {}
                        }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Open video")
                        }
                    }
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                    }
                }
            }
            if (figure.steps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = figure.steps.joinToString(" → "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FigureDialog(
    figure: Figure?,
    onDismiss: () -> Unit,
    onSave: (Figure) -> Unit
) {
    var name by remember { mutableStateOf(figure?.name ?: "") }
    var stepsText by remember { mutableStateOf(figure?.steps?.joinToString(", ") ?: "") }
    var videoUrl by remember { mutableStateOf(figure?.videoUrl ?: "") }
    var level by remember { mutableStateOf(figure?.level ?: FigureLevel.BEGINNER) }
    var levelExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (figure != null) "Edit Figure" else "New Figure") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stepsText,
                    onValueChange = { stepsText = it },
                    label = { Text("Steps (comma separated)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("Video URL (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = levelExpanded,
                    onExpandedChange = { levelExpanded = it }
                ) {
                    OutlinedTextField(
                        value = level.name.lowercase().replaceFirstChar { it.uppercase() },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Level") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = levelExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = levelExpanded,
                        onDismissRequest = { levelExpanded = false }
                    ) {
                        FigureLevel.entries.forEach { entry ->
                            DropdownMenuItem(
                                text = { Text(entry.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                onClick = {
                                    level = entry
                                    levelExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        val steps = stepsText
                            .split(",")
                            .map { it.trim() }
                            .filter { it.isNotBlank() }
                        onSave(
                            Figure(
                                id = figure?.id ?: 0,
                                name = name.trim(),
                                steps = steps,
                                videoUrl = videoUrl.trim().ifBlank { null },
                                level = level
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
