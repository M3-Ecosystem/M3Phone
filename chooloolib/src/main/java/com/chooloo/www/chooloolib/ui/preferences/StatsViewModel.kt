package com.chooloo.www.chooloolib.ui.preferences

import androidx.lifecycle.ViewModel
import com.chooloo.www.chooloolib.domain.enum.RecentType
import com.chooloo.www.chooloolib.domain.repository.RecentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.first

data class CallStats(
    val total: Int,
    val incoming: Int,
    val outgoing: Int,
    val missed: Int,
    val talkSeconds: Long,
    val top: List<Pair<String, Int>>,
)

@HiltViewModel
class StatsViewModel @Inject constructor(private val recentRepository: RecentRepository) :
    ViewModel() {
    suspend fun load(): CallStats? = try {
        val recents = recentRepository.recents("").first()
        CallStats(
            total = recents.size,
            incoming = recents.count { it.type == RecentType.INCOMING },
            outgoing = recents.count { it.type == RecentType.OUTGOING },
            missed = recents.count { it.type == RecentType.MISSED },
            talkSeconds = recents.sumOf { it.durationSeconds },
            top = recents
                .filter { it.number.isNotEmpty() }
                .groupBy { it.number }
                .map { (number, calls) ->
                    val first = calls.first()
                    (first.name ?: first.label ?: number) to calls.size
                }
                .sortedByDescending { it.second }
                .take(TOP_SIZE),
        )
    } catch (error: SecurityException) {
        null
    }

    private companion object {
        const val TOP_SIZE = 5
    }
}
