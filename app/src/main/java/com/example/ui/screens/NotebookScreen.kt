package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.NotebookEntry

@Composable
fun NotebookScreen(
    notebooks: List<NotebookEntry>,
    streamingAiOutput: String?,
    isAiLoading: Boolean,
    onSaveNotebook: (String?, String, String, String, (String) -> Unit) -> Unit,
    onDeleteNotebook: (String) -> Unit,
    onAskAi: (String?, String, String, String, (String) -> Unit) -> Unit,
    onCloseNotebookWork: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedNotebookId by rememberSaveable { mutableStateOf<String?>(null) }
    var titleInput by rememberSaveable { mutableStateOf("") }
    var contentInput by rememberSaveable { mutableStateOf("") }
    var savedAiOutput by rememberSaveable { mutableStateOf("") }
    var showCustomPromptDialog by remember { mutableStateOf(false) }
    var customPromptText by remember { mutableStateOf("") }

    LaunchedEffect(notebooks, selectedNotebookId) {
        if (selectedNotebookId == null && notebooks.isNotEmpty()) {
            val first = notebooks.first()
            selectedNotebookId = first.id
            titleInput = first.title
            contentInput = first.content
            savedAiOutput = first.lastAiOutput
        } else {
            val match = notebooks.firstOrNull { it.id == selectedNotebookId }
            if (match != null && titleInput.isEmpty() && contentInput.isEmpty()) {
                titleInput = match.title
                contentInput = match.content
                savedAiOutput = match.lastAiOutput
            }
        }
    }

    val displayedAiOutput = streamingAiOutput ?: savedAiOutput

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Shree Ji Notebook", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Create notebooks, save notes, and ask AI to work on any note",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = {
                    selectedNotebookId = null
                    titleInput = ""
                    contentInput = ""
                    savedAiOutput = ""
                },
                modifier = Modifier.testTag("new_notebook_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(" New")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Saved Notebook Selector Row
        if (notebooks.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                notebooks.forEach { nb ->
                    FilterChip(
                        selected = nb.id == selectedNotebookId,
                        onClick = {
                            selectedNotebookId = nb.id
                            titleInput = nb.title
                            contentInput = nb.content
                            savedAiOutput = nb.lastAiOutput
                        },
                        label = { Text(nb.title.ifBlank { "Untitled" }) },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    if (selectedNotebookId == nb.id) {
                                        selectedNotebookId = null
                                        titleInput = ""
                                        contentInput = ""
                                        savedAiOutput = ""
                                    }
                                    onDeleteNotebook(nb.id)
                                },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete Notebook",
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Notebook Title") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notebook_title_input"),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = contentInput,
                    onValueChange = { contentInput = it },
                    label = { Text("Note Content") },
                    placeholder = { Text("Write or paste your notes here...") },
                    minLines = 6,
                    maxLines = 12,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notebook_content_input"),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            onSaveNotebook(selectedNotebookId, titleInput, contentInput, displayedAiOutput) { newId ->
                                selectedNotebookId = newId
                            }
                        },
                        modifier = Modifier.testTag("save_notebook_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save Note")
                    }
                    OutlinedButton(
                        onClick = {
                            if (titleInput.isNotBlank() || contentInput.isNotBlank()) {
                                onSaveNotebook(selectedNotebookId, titleInput, contentInput, displayedAiOutput) { newId ->
                                    selectedNotebookId = newId
                                }
                            }
                            onCloseNotebookWork()
                        },
                        modifier = Modifier.testTag("close_notebook_work_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Done & Close")
                    }
                    if (isAiLoading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("Working...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Ask Shree Ji AI on this note:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = {
                            onAskAi(
                                selectedNotebookId,
                                titleInput,
                                contentInput,
                                "Summarize this note clearly with key bullet points."
                            ) { id -> selectedNotebookId = id }
                        },
                        enabled = !isAiLoading,
                        leadingIcon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Summarize") }
                    )
                    AssistChip(
                        onClick = {
                            onAskAi(
                                selectedNotebookId,
                                titleInput,
                                contentInput,
                                "Rewrite and polish this note into clear, professional language."
                            ) { id -> selectedNotebookId = id }
                        },
                        enabled = !isAiLoading,
                        label = { Text("Rewrite") }
                    )
                    AssistChip(
                        onClick = {
                            onAskAi(
                                selectedNotebookId,
                                titleInput,
                                contentInput,
                                "Extract an actionable checklist from this note."
                            ) { id -> selectedNotebookId = id }
                        },
                        enabled = !isAiLoading,
                        label = { Text("Action Items") }
                    )
                    AssistChip(
                        onClick = { showCustomPromptDialog = true },
                        enabled = !isAiLoading,
                        label = { Text("Custom Prompt") }
                    )
                }
            }
        }

        if (displayedAiOutput.isNotBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Shree Ji AI Result",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedButton(
                            onClick = {
                                contentInput = if (contentInput.isBlank()) displayedAiOutput
                                else "$contentInput\n\n---\n$displayedAiOutput"
                            }
                        ) {
                            Text("Append to Note")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = displayedAiOutput,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }

    if (showCustomPromptDialog) {
        AlertDialog(
            onDismissRequest = { showCustomPromptDialog = false },
            title = { Text("Ask AI on Note") },
            text = {
                OutlinedTextField(
                    value = customPromptText,
                    onValueChange = { customPromptText = it },
                    placeholder = { Text("e.g., Translate to Hindi, or turn into quiz questions") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val prompt = customPromptText.trim()
                        showCustomPromptDialog = false
                        customPromptText = ""
                        if (prompt.isNotEmpty()) {
                            onAskAi(selectedNotebookId, titleInput, contentInput, prompt) { id ->
                                selectedNotebookId = id
                            }
                        }
                    }
                ) { Text("Run AI") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomPromptDialog = false }) { Text("Cancel") }
            }
        )
    }
}
