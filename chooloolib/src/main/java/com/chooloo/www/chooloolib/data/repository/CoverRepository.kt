package com.chooloo.www.chooloolib.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.chooloo.www.chooloolib.di.IoDispatcher
import com.chooloo.www.chooloolib.di.NumberCoversDataStore
import com.chooloo.www.chooloolib.domain.repository.PhoneRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * A cover photo chosen for a number, shown full screen during its calls.
 * The picture is copied into the app, so it survives the original being moved or deleted.
 */
@Singleton
class CoverRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    @NumberCoversDataStore dataStore: DataStore<Preferences>,
    phoneRepository: PhoneRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    // The file name is stored like a label, so numbers match the same way.
    private val names = NumberLabelRepositoryImpl(dataStore, phoneRepository, ioDispatcher)
    private val directory get() = File(context.filesDir, DIRECTORY)

    fun coverOf(number: String): Flow<File?> = names.labelsOf(setOf(number)).map { labels ->
        labels[number]?.let { File(directory, it) }?.takeIf(File::exists)
    }

    /** Throws when [source] cannot be read as a picture. */
    suspend fun setCover(number: String, source: Uri) {
        val name = withContext(ioDispatcher) {
            val bitmap = ImageDecoder.decodeBitmap(
                ImageDecoder.createSource(context.contentResolver, source),
            ) { decoder, info, _ ->
                val scale = MAX_SIDE.toFloat() / max(info.size.width, info.size.height)
                if (scale < 1f) {
                    decoder.setTargetSize(
                        (info.size.width * scale).toInt(),
                        (info.size.height * scale).toInt(),
                    )
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
            directory.mkdirs()
            "${UUID.randomUUID()}.jpg".also { name ->
                File(directory, name).outputStream().use {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, it)
                }
            }
        }
        val previous = names.labelsOf(setOf(number)).first()[number]
        names.setLabel(number, name)
        previous?.let { delete(it) }
    }

    suspend fun removeCover(number: String) {
        val previous = names.labelsOf(setOf(number)).first()[number]
        names.removeLabel(number)
        previous?.let { delete(it) }
    }

    private suspend fun delete(name: String) {
        withContext(ioDispatcher) { File(directory, name).delete() }
    }

    private companion object {
        const val DIRECTORY = "covers"
        const val MAX_SIDE = 1600
        const val QUALITY = 90
    }
}
