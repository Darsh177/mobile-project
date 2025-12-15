package com.example.simplenotes.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.simplenotes.SimpleNotesApplication
import com.example.simplenotes.data.entity.Note
import com.example.simplenotes.data.repository.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NoteUiState(
    val notes: List<Note> = emptyList(),
    val currentNote: Note? = null,
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val filteredNotes: List<Note> = emptyList(),
    val error: String? = null
)

class NoteViewModel(
    private val noteRepository: NoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteUiState())
    val uiState: StateFlow<NoteUiState> = _uiState.asStateFlow()

    init {
        loadNotes()
    }

    private fun loadNotes() {
        viewModelScope.launch {
            noteRepository.getAllNotes().collect { notes ->
                _uiState.update { currentState ->
                    val filtered = if (currentState.searchQuery.isNotEmpty()) {
                        notes.filter { note ->
                            note.title.contains(currentState.searchQuery, ignoreCase = true) ||
                                    note.content.contains(currentState.searchQuery, ignoreCase = true)
                        }
                    } else {
                        notes
                    }

                    currentState.copy(
                        notes = notes,
                        filteredNotes = filtered
                    )
                }
            }
        }
    }

    fun loadNoteById(noteId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val note = noteRepository.getNoteById(noteId)
                _uiState.update { it.copy(currentNote = note, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            try {
                noteRepository.insertNote(title, content)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun updateNote(noteId: Long, title: String, content: String) {
        viewModelScope.launch {
            try {
                noteRepository.updateNote(noteId, title, content)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            try {
                noteRepository.deleteNote(noteId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun togglePinNote(noteId: Long, isPinned: Boolean) {
        viewModelScope.launch {
            try {
                noteRepository.togglePinNote(noteId, isPinned)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { currentState ->
            val filtered = if (query.isNotEmpty()) {
                currentState.notes.filter { note ->
                    note.title.contains(query, ignoreCase = true) ||
                            note.content.contains(query, ignoreCase = true)
                }
            } else {
                currentState.notes
            }

            currentState.copy(
                searchQuery = query,
                filteredNotes = filtered
            )
        }
    }

    fun clearCurrentNote() {
        _uiState.update { it.copy(currentNote = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as SimpleNotesApplication)
                NoteViewModel(application.noteRepository)
            }
        }
    }
}