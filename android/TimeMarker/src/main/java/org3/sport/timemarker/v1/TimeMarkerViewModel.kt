package org3.sport.timemarker.v1

import android.app.Application
import android.content.Context
import android.location.LocationManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TimeMarkerViewModel(app: Application) : AndroidViewModel(app) {

    private val store = ItemsStore(app)
    private val settingsRepo = SettingsRepository(app)
    private val sounds = Sounds(app)

    val engine = ClockEngine(app.getSystemService(Context.LOCATION_SERVICE) as? LocationManager)

    val settings: StateFlow<AppSettings> = settingsRepo.settings

    private val _markers = MutableStateFlow<List<Marker>>(emptyList())
    /** Newest first. */
    val markers: StateFlow<List<Marker>> = _markers.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val stored = store.queryAll()
            _markers.update { current -> (current + stored).distinctBy { it.timestamp } }
        }
    }

    fun mark() {
        val marker = engine.mark(settings.value.clockSync)
        _markers.update { listOf(marker) + it }
        if (settings.value.markSound) sounds.playPin()
        viewModelScope.launch(Dispatchers.IO) { store.insert(marker) }
    }

    fun onSecondChanged() {
        if (settings.value.tickSound) sounds.playTick()
    }

    fun setFlag(marker: Marker, flag: Flag) {
        _markers.update { list -> list.map { if (it.timestamp == marker.timestamp) it.copy(flag = flag) else it } }
        viewModelScope.launch(Dispatchers.IO) { store.updateFlag(marker, flag) }
    }

    fun delete(marker: Marker) {
        _markers.update { list -> list.filterNot { it.timestamp == marker.timestamp } }
        viewModelScope.launch(Dispatchers.IO) { store.delete(marker) }
    }

    fun clearAll() {
        _markers.value = emptyList()
        viewModelScope.launch(Dispatchers.IO) { store.clear() }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) = settingsRepo.update(transform)

    fun shareText(all: List<Marker>): String = buildString {
        all.forEach { append(it.formatForSharing()) }
        append('\n')
        append("Total: ").append(all.size)
    }

    override fun onCleared() {
        engine.stop()
        sounds.release()
        store.close()
    }
}
