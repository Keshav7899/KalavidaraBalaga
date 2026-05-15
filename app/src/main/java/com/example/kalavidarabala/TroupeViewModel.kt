package com.example.kalavidarabala

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TroupeViewModel : ViewModel() {
    private val repository = TroupeRepository()

    private val _troupes = MutableStateFlow<List<Troupe>>(emptyList())
    val troupes: StateFlow<List<Troupe>> = _troupes

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadTroupes()
    }

    fun loadTroupes(district: String? = null, artType: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            // In a real app with Firebase set up:
            // _troupes.value = repository.getTroupes(district, artType)
            
            // For demo purposes since Firebase might not be configured yet:
            val mockData = repository.getMockTroupes().filter {
                (district == null || district == "All" || it.district == district) &&
                (artType == null || artType == "All" || it.artForm == artType)
            }
            _troupes.value = mockData
            _isLoading.value = false
        }
    }
}
