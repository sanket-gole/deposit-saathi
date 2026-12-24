package com.depositsaathi.presentation.screen.photo

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.depositsaathi.domain.model.Photo
import com.depositsaathi.domain.repository.PhotoRepository
import com.depositsaathi.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PhotoState(val photo: Photo, val unchanged: Boolean)

@HiltViewModel
class PhotoViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val repository: PhotoRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<PhotoState?>(null)
    val state: StateFlow<PhotoState?> = _state.asStateFlow()

    init {
        val id: String = checkNotNull(savedState[Routes.PHOTO_ID])
        viewModelScope.launch {
            repository.get(id)?.let { _state.value = PhotoState(it, repository.isUnchanged(it)) }
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val photo = _state.value?.photo ?: return
        viewModelScope.launch {
            repository.delete(photo)
            onDeleted()
        }
    }
}
