package com.aleft.app.feature.stats

import androidx.lifecycle.ViewModel
import com.aleft.app.core.common.model.StatSummary
import com.aleft.app.core.data.repository.CatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    catalog: CatalogRepository,
) : ViewModel() {
    val summary: StatSummary = catalog.statSummary()
}
