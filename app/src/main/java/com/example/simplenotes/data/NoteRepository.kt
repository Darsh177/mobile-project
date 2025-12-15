package com.example.simplenotes.data.repository

import com.example.simplenotes.data.dao.NoteDao
import com.example.simplenotes.data.entity.Note
import kotlinx.coroutines.flow.Flow
class NoteRepository(private val noteDao: NoteDao) {
    fun getAllNotes(): Flow<List<Note>> = noteDao.getAllNotes()

    suspend fun getNoteById(noteId: Long): Note? = noteDao.getNoteById(noteId)
    suspend fun insertNote(title: String, content: String): Long {
        val note = Note(
            title = title,
            content = content
        )
        return noteDao.insertNote(note)
    }
    suspend fun updateNote(noteId: Long, title: String, content: String) {
        val existingNote = noteDao.getNoteById(noteId)
        existingNote?.let { note ->
            noteDao.updateNote(
                note.copy(
                    title = title,
                    content = content,
                    updatedAt = java.util.Date()
                )
            )
        }
    }

    suspend fun deleteNote(noteId: Long) = noteDao.deleteNoteById(noteId)

    suspend fun togglePinNote(noteId: Long, isPinned: Boolean) {
        noteDao.updatePinStatus(noteId, isPinned)
    }

    fun searchNotes(query: String): Flow<List<Note>> = noteDao.searchNotes("%$query%")
}