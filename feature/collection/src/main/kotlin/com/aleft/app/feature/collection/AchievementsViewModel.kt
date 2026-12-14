package com.aleft.app.feature.collection

import androidx.lifecycle.ViewModel
import com.aleft.app.core.common.model.Achievement
import com.aleft.app.core.data.repository.CatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AchievementsViewModel @Inject constructor(
    catalog: CatalogRepository,
) : ViewModel() {
    val achievements: List<Achievement> = catalog.achievements()
}
