package com.chooloo.www.chooloolib.ui.covers

import android.graphics.ImageDecoder.DecodeException
import android.net.Uri
import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.data.repository.CoverRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@HiltViewModel
class CoversViewModel @Inject constructor(private val coverRepository: CoverRepository) :
    ViewModel() {
    private val _error = MutableStateFlow<Int?>(null)

    @get:StringRes val error: StateFlow<Int?> = _error.asStateFlow()

    /** The cover as a `file:` URI string, ready for the image loader. */
    fun coverOf(number: String): Flow<String?> = coverRepository.coverOf(number).map {
        it?.let { file ->
            // The version makes the image reload when the file is replaced.
            Uri.fromFile(file).buildUpon()
                .appendQueryParameter("v", file.lastModified().toString())
                .build()
                .toString()
        }
    }

    fun onPicked(number: String, source: Uri) {
        viewModelScope.launch {
            try {
                coverRepository.setCover(number, source)
            } catch (error: IOException) {
                Log.e("CoversViewModel", "Cover not saved", error)
                _error.value = R.string.cover_failed
            } catch (error: DecodeException) {
                Log.e("CoversViewModel", "Cover not readable", error)
                _error.value = R.string.cover_failed
            }
        }
    }

    fun onRemove(number: String) {
        viewModelScope.launch { coverRepository.removeCover(number) }
    }

    fun onErrorShown() {
        _error.value = null
    }
}
