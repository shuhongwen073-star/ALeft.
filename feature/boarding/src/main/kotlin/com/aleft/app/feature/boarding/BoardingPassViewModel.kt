package com.aleft.app.feature.boarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleft.app.core.common.model.BoardingPass
import com.aleft.app.core.data.repository.BoardingPassRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BoardingPassViewModel @Inject constructor(
    private val repository: BoardingPassRepository,
) : ViewModel() {

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    fun save(pass: BoardingPass) {
        viewModelScope.launch {
            repository.save(pass)
            _saved.value = true
        }
    }
}
