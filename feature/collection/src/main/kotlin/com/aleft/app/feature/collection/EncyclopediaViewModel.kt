package com.aleft.app.feature.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.data.mapper.toDomain
import com.aleft.app.core.data.repository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EncyclopediaViewModel @Inject constructor(
    private val collection: CollectionRepository,
) : ViewModel() {

    private val _collected = MutableStateFlow<List<Airport>>(emptyList())
    val collected: StateFlow<List<Airport>> = _collected.asStateFlow()

    private val _total = MutableStateFlow(0)
    val totalCount: StateFlow<Int> = _total.asStateFlow()

    init {
        viewModelScope.launch {
            val visited = collection.visitedAirports()
            val unvisited = collection.unvisitedAirports()
            _collected.value = visited.map { it.toDomain() }
            _total.value = visited.size + unvisited.size
        }
    }
}
