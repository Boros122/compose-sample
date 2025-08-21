package com.example.app.sampleFeature.domain.interactor

import com.example.app.sampleFeature.domain.model.Item
import com.example.app.sampleFeature.domain.repository.ItemRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveItemListInteractor @Inject constructor(
    private val itemRepository: ItemRepository,
) {
    fun invoke(): Flow<List<Item>> {
        return itemRepository.observeItemList()
    }
}
