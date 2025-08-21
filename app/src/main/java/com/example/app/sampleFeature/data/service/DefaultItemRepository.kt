package com.example.app.sampleFeature.data.service

import com.example.app.core.domain.DataError
import com.example.app.core.domain.Result
import com.example.app.core.domain.map
import com.example.app.di.RepositoryScope
import com.example.app.sampleFeature.data.database.dao.ItemDao
import com.example.app.sampleFeature.data.mappers.toDomain
import com.example.app.sampleFeature.data.mappers.toEntity
import com.example.app.sampleFeature.data.network.ItemApi
import com.example.app.sampleFeature.domain.model.Item
import com.example.app.sampleFeature.domain.repository.ItemRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultItemRepository @Inject constructor(
    private val itemApi: ItemApi,
    private val itemDao: ItemDao,
    @RepositoryScope private val repositoryScope: CoroutineScope,
) : ItemRepository {

    override suspend fun fetchItemList(): Result<List<Item>, DataError.Remote> {
        return withContext(repositoryScope.coroutineContext + NonCancellable) {
            itemApi.fetchItemList()
                .map { result ->
                    val merged = result.results.map { dto ->
                        val local = itemDao.getById(dto.id)
                        dto.toEntity(local)
                    }
                    itemDao.upsertAll(merged)
                    merged.map { it.toDomain() }
                }
        }
    }

    override fun observeItemList(): Flow<List<Item>> {
        return itemDao.observeAll()
            .map { it.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)
    }

    override suspend fun toggleItemFavoriteStatus(id: String): Item? {
        return withContext(repositoryScope.coroutineContext + NonCancellable) {
            itemDao.toggleIsFavorite(id)
            itemDao.getById(id)?.toDomain()
        }
    }

    override suspend fun getItemById(id: String): Item? {
        return withContext(repositoryScope.coroutineContext) {
            itemDao.getById(id)?.toDomain()
        }
    }

    override suspend fun fetchItemDetail(name: String): Result<Item, DataError.Remote> {
        return withContext(repositoryScope.coroutineContext + NonCancellable) {
            itemApi.fetchItemDetail(name)
                .map { result ->
                    val local = itemDao.getById(result.id)
                    val new = result.toEntity(local)
                    itemDao.upsert(new)
                    new.toDomain()
                }
        }
    }
}
