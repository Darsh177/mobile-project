package com.example.simplenotes.presentation.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.simplenotes.presentation.viewmodel.NoteViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailScreen(
    noteId: Long?,
    onBack: () -> Unit,
    viewModel: NoteViewModel = viewModel(factory = NoteViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var title by remember { mutableStateOf(TextFieldValue()) }
    var content by remember { mutableStateOf(TextFieldValue()) }
    var isSaving by remember { mutableStateOf(false) }

    // Load note if editing
    LaunchedEffect(noteId) {
        if (noteId != null) {
            viewModel.loadNoteById(noteId)
        } else {
            viewModel.clearCurrentNote()
        }
    }

    // Update fields when note loads
    LaunchedEffect(uiState.currentNote) {
        uiState.currentNote?.let { note ->
            title = TextFieldValue(note.title)
            content = TextFieldValue(note.content)
        }
    }

    // Auto-focus title field
    LaunchedEffect(Unit) {
        delay(100)
        focusRequester.requestFocus()
    }

    val isSaveEnabled = title.text.isNotEmpty() || content.text.isNotEmpty()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (noteId == null) "New Note" else "Edit Note",
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // زر Share باستخدام Intent
                    IconButton(
                        onClick = {
                            val note = uiState.currentNote
                            val shareText = if (note != null) {
                                "${note.title}\n\n${note.content}"
                            } else {
                                "${title.text}\n\n${content.text}"
                            }

                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share note via"))
                        },
                        enabled = title.text.isNotEmpty() || content.text.isNotEmpty()
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share")
                    }

                    // زر Save
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(8.dp)
                                .size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        IconButton(
                            onClick = {
                                isSaving = true
                                if (noteId == null) {
                                    viewModel.addNote(title.text, content.text)
                                } else {
                                    viewModel.updateNote(noteId, title.text, content.text)
                                }
                                scope.launch {
                                    delay(500)
                                    isSaving = false
                                    onBack()
                                }
                            },
                            enabled = isSaveEnabled && !isSaving
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = "Save")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading && noteId != null) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        placeholder = { Text("Enter note title") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        singleLine = true,
                        isError = title.text.isEmpty()
                    )

                    androidx.compose.material3.OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("Content") },
                        placeholder = { Text("Start typing your note...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(top = 16.dp),
                        singleLine = false,
                        maxLines = Int.MAX_VALUE
                    )
                }
            }
        }
    }
}
