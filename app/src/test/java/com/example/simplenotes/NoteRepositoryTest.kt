package com.example.simplenotes.data.repository

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.simplenotes.data.dao.NoteDao
import com.example.simplenotes.data.entity.Note
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.*

@ExperimentalCoroutinesApi
class NoteRepositoryTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var repository: NoteRepository
    private lateinit var mockDao: NoteDao

    @Before
    fun setup() {
        mockDao = mock()
        repository = NoteRepository(mockDao)
    }

    @Test
    fun `insertNote calls dao insert`() = runTest {
        val noteId = 1L
        whenever(mockDao.insertNote(any())).thenReturn(noteId)

        val result = repository.insertNote("Test Title", "Test Content")

        assertEquals(noteId, result)
        verify(mockDao).insertNote(any())
    }

    @Test
    fun `getAllNotes returns flow from dao`() = runTest {
        val expectedNotes = listOf(
            Note(1, "Title 1", "Content 1", Date(), Date()),
            Note(2, "Title 2", "Content 2", Date(), Date())
        )
        whenever(mockDao.getAllNotes()).thenReturn(flowOf(expectedNotes))

        val result = repository.getAllNotes()

        result.collect { notes ->
            assertEquals(expectedNotes, notes)
        }
        verify(mockDao).getAllNotes()
    }
}
