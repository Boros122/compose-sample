package com.example.app.sampleFeature.domain.interactor

import com.example.app.sampleFeature.domain.model.Item
import com.example.app.sampleFeature.domain.repository.ItemRepository
import javax.inject.Inject

class ToggleFavoriteInteractor @Inject constructor(
    private val itemRepository: ItemRepository,
) {
    suspend fun invoke(id: String): Item? {
        return itemRepository.toggleItemFavoriteStatus(id)
    }
}
