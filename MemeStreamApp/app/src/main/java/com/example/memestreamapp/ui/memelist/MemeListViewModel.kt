package com.example.memestreamapp.ui.memelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.memestreamapp.data.remote.model.MemeDto
import com.example.memestreamapp.data.repository.MemeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MemeListViewModel(private val repository: MemeRepository) : ViewModel() {

    private val _memes = MutableStateFlow<List<MemeDto>>(emptyList())
    val memes: StateFlow<List<MemeDto>> = _memes.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        fetchMemes()
    }

    fun fetchMemes(userId: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            repository.getMemes(userId)
                .collect {
                    _memes.value = it
                    _isLoading.value = false
                }
        }
    }

    fun postMeme(meme: MemeDto) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.postMeme(meme)
                fetchMemes() // Refresh list after posting
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}

class MemeListViewModelFactory(private val repository: MemeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MemeListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MemeListViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}