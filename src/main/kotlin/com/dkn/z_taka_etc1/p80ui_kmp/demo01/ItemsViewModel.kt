package com.dkn.z_taka_etc1.p80ui_kmp.demo01

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ItemsViewModel(
    private val repository: ItemsRepository = ItemsRepository()
) : ViewModel() {

    // 方式2：使用 data class 作为状态（更常用）
    private val _listState = MutableStateFlow(ItemsListState(isLoading = true))
    val listState: StateFlow<ItemsListState> = _listState.asStateFlow()

    init {
        loadItems()
    }

    fun loadItems() {
        viewModelScope.launch {
            // 更新状态为加载中
            _listState.update { it.copy(isLoading = true, error = null) }

            delay(1000)

            try {
                val items = repository.fetchItems()

                // 更新状态为成功
                _listState.update {
                    it.copy(
                        isLoading = false,
                        items = items,
                        isEmpty = items.isEmpty()
                    )
                }

            } catch (e: Exception) {
                // 更新状态为错误
                val errorMessage = "加载失败: ${e.message}"
                _listState.update {
                    it.copy(
                        isLoading = false,
                        error = errorMessage
                    )
                }
            }
        }
    }

    // 刷新列表
    fun refreshItems() {
        loadItems()
    }

    // 删除某个 item（示例操作）
    fun removeItem(itemId: String) {
        _listState.update { currentState ->
            currentState.copy(
                items = currentState.items.filter { it.id != itemId }
            )
        }
    }
}