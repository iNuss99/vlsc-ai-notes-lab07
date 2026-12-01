package vn.edu.vlsc.vlsc_ainotes_lab07.repository

import kotlinx.coroutines.flow.Flow
import vn.edu.vlsc.vlsc_ainotes_lab07.data.local.NoteDao
import vn.edu.vlsc.vlsc_ainotes_lab07.data.local.NoteEntity

class NoteRepository(private val noteDao: NoteDao) {
    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()

    suspend fun insert(note: NoteEntity) {
        noteDao.insertNote(note)
    }

    suspend fun update(note: NoteEntity) {
        noteDao.updateNote(note)
    }

    suspend fun delete(note: NoteEntity) {
        noteDao.deleteNote(note)
    }
}
