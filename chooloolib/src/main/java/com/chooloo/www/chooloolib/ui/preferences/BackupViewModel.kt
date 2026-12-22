package com.chooloo.www.chooloolib.ui.preferences

import android.content.Context
import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.data.repository.BackupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class BackupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val backupRepository: BackupRepository,
) : ViewModel() {
    private val _result = MutableStateFlow<Int?>(null)

    @get:StringRes val result: StateFlow<Int?> = _result.asStateFlow()

    fun onExport(uri: Uri) = run(R.string.backup_exported) {
        val json = backupRepository.export()
        withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri, "wt")!!.use {
                it.write(json.toByteArray())
            }
        }
    }

    fun onRestore(uri: Uri) = run(R.string.backup_restored) {
        val json = withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() }
        }
        backupRepository.restore(json)
    }

    fun onResultShown() {
        _result.value = null
    }

    private fun run(@StringRes success: Int, action: suspend () -> Unit) {
        viewModelScope.launch {
            _result.value = try {
                action()
                success
            } catch (error: Exception) {
                android.util.Log.e("BackupViewModel", "Backup failed", error)
                R.string.backup_failed
            }
        }
    }
}
