package com.example.app.sampleFeature.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.core.domain.onError
import com.example.app.core.presentation.toUiText
import com.example.app.sampleFeature.domain.interactor.FetchItemListInteractor
import com.example.app.sampleFeature.domain.interactor.ObserveItemListInteractor
import com.example.app.sampleFeature.domain.interactor.ToggleFavoriteInteractor
import com.example.app.sampleFeature.domain.model.Item
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ItemListViewModel @Inject constructor(
    private val fetchItemListInteractor: FetchItemListInteractor,
    private val observeItemListInteractor: ObserveItemListInteractor,
    private val toggleFavoriteInteractor: ToggleFavoriteInteractor,
) : ViewModel() {

    private val _state = MutableStateFlow(ItemListUIState())
    val state = _state.asStateFlow()

    private val _events = Channel<ItemListEvents>()
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            fetchItemList()
        }
        observeItemListInteractor
            .invoke()
            .onEach { itemList ->
                _state.update {
                    it.copy(
                        itemListState = ItemListState.ListLoaded(itemList)
                    )
                } }
            .launchIn(viewModelScope)
    }

    fun onAction(action: ItemListAction) {
        when (action) {
            is ItemListAction.OnToggleFavorite -> {
                toggleFavorite(action.item)
            }

            else -> {}
        }
    }

    private fun fetchItemList() {
        viewModelScope.launch {
            startLoading()
            fetchItemListInteractor
                .invoke()
                .onError { error ->
                    _events.send(ItemListEvents.Error(error.toUiText()))
                }
            endLoading()
        }
    }

    private fun toggleFavorite(item: Item) {
        viewModelScope.launch {
            toggleFavoriteInteractor.invoke(item.id)
        }
    }

    private fun startLoading() {
        _state.update {
            it.copy(isLoading = true)
        }
    }

    private fun endLoading() {
        _state.update {
            it.copy(isLoading = false)
        }
    }

}
