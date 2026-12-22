package com.chooloo.www.chooloolib.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.chooloo.www.chooloolib.di.IoDispatcher
import com.chooloo.www.chooloolib.di.NumberNotesDataStore
import com.chooloo.www.chooloolib.domain.repository.NumberLabelRepository
import com.chooloo.www.chooloolib.domain.repository.PhoneRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher

/** A note is stored per number like a label, in its own file. */
@Singleton
class NoteRepository @Inject constructor(
    @NumberNotesDataStore dataStore: DataStore<Preferences>,
    phoneRepository: PhoneRepository,
    @IoDispatcher ioDispatcher: CoroutineDispatcher,
) : NumberLabelRepository by NumberLabelRepositoryImpl(dataStore, phoneRepository, ioDispatcher)
