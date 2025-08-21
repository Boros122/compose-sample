package com.example.app.sampleFeature.domain.interactor

import com.example.app.core.domain.DataError
import com.example.app.core.domain.Result
import com.example.app.sampleFeature.domain.model.Item
import com.example.app.sampleFeature.domain.repository.ItemRepository
import javax.inject.Inject

class FetchItemListInteractor @Inject constructor(
    private val itemRepository: ItemRepository
) {
    suspend fun invoke(): Result<List<Item>, DataError.Remote> {
        return itemRepository.fetchItemList()
    }
}
