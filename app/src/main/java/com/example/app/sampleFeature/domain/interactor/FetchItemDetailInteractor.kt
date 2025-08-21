package com.example.app.sampleFeature.domain.interactor

import com.example.app.core.domain.DataError
import com.example.app.core.domain.Result
import com.example.app.sampleFeature.domain.model.Item
import com.example.app.sampleFeature.domain.repository.ItemRepository
import javax.inject.Inject

class FetchItemDetailInteractor @Inject constructor(
    private val itemRepository: ItemRepository,
) {
    suspend fun invoke(id: String): Result<Item, DataError.Remote> {
        return itemRepository.fetchItemDetail(id)
    }
}
