package dev.mousex.android.service

import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.atomic.AtomicLong

object BridgeBus {

    data class Entry(
        val id: Long,
        val time: Long,
        val kind: String,
        val detail: String
    )

    val connected = MutableStateFlow(false)
    val events = MutableStateFlow<List<Entry>>(emptyList())

    private val counter = AtomicLong(0)

    fun push(kind: String, detail: String) {
        val entry = Entry(
            id = counter.incrementAndGet(),
            time = System.currentTimeMillis(),
            kind = kind,
            detail = detail
        )
        events.value = (listOf(entry) + events.value).take(80)
    }

    fun clear() {
        events.value = emptyList()
    }
}
