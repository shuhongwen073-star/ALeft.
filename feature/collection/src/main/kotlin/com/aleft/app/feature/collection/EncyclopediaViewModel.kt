package com.aleft.app.feature.collection

import androidx.lifecycle.ViewModel
import com.aleft.app.core.common.model.Airport
import com.aleft.app.core.data.repository.CatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EncyclopediaViewModel @Inject constructor(
    catalog: CatalogRepository,
) : ViewModel() {
    val collected: List<Airport> = catalog.collectedAirports()
    val totalCount: Int = catalog.allAirports().size
}
