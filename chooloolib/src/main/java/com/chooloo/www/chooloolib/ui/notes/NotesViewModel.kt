package com.chooloo.www.chooloolib.ui.notes

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chooloo.www.chooloolib.data.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@HiltViewModel
class NotesViewModel @Inject constructor(private val noteRepository: NoteRepository) : ViewModel() {
    fun noteOf(number: String): Flow<String?> =
        noteRepository.labelsOf(setOf(number)).map { it[number] }

    fun save(number: String, note: String) {
        viewModelScope.launch {
            try {
                if (note.isBlank()) {
                    noteRepository.removeLabel(number)
                } else {
                    noteRepository.setLabel(number, note.trim())
                }
            } catch (error: IOException) {
                Log.e("NotesViewModel", "Failed saving a note", error)
            }
        }
    }
}
