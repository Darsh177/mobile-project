package com.example.simplenotes

import android.app.Application
import com.example.simplenotes.data.database.AppDatabase
import com.example.simplenotes.data.repository.NoteRepository

class SimpleNotesApplication : Application() {
    private val database by lazy { AppDatabase.getDatabase(this) }
    val noteRepository by lazy { NoteRepository(database.noteDao()) }
}