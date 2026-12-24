package com.depositsaathi.presentation.screen.camera

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.depositsaathi.domain.model.PhotoArea
import com.depositsaathi.domain.model.PhotoPhase
import com.depositsaathi.domain.repository.PhotoRepository
import com.depositsaathi.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

data class CameraState(
    val phase: PhotoPhase,
    val area: PhotoArea = PhotoArea.LIVING,
    val counts: Map<PhotoArea, Int> = emptyMap(),
    val busy: Boolean = false,
    val failed: Boolean = false,
)

@HiltViewModel
class CameraViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val repository: PhotoRepository,
) : ViewModel() {
    private val rentalId: String = checkNotNull(savedState[Routes.RENTAL_ID])
    private val phase = PhotoPhase.valueOf(checkNotNull(savedState[Routes.PHASE]))

    private val _state = MutableStateFlow(CameraState(phase))
    val state: StateFlow<CameraState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observe(rentalId).collect { photos ->
                val counts = photos.filter { it.phase == phase }.groupingBy { it.area }.eachCount()
                _state.update { it.copy(counts = counts) }
            }
        }
    }

    fun selectArea(area: PhotoArea) = _state.update { it.copy(area = area) }

    /** [capture] writes a photo to the given file, and throws if it cannot. */
    fun take(capture: suspend (File) -> Unit) {
        val area = _state.value.area
        if (_state.value.busy) return
        _state.update { it.copy(busy = true, failed = false) }
        viewModelScope.launch {
            var file: File? = null
            try {
                file = repository.newFile(rentalId)
                capture(file)
                repository.add(rentalId, phase, area, file)
            } catch (e: Exception) {
                // Do not leave a file that no record points to, also when the screen is closed.
                withContext(NonCancellable) { file?.let { repository.discard(it) } }
                if (e is CancellationException) throw e
                _state.update { it.copy(failed = true) }
            } finally {
                _state.update { it.copy(busy = false) }
            }
        }
    }
}
