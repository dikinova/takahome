package com.dkn.z_taka_etc1.p80ui_kmp.demo01.etc

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dkn.z_taka_etc1.p80ui_kmp.demo01.ItemRow
import com.dkn.z_taka_etc1.p80ui_kmp.demo01.ItemsRepository
import com.dkn.z_taka_etc1.p80ui_kmp.demo01.MyItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class PaginatedItemsState(
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val items: List<MyItem> = emptyList(),
    val error: String? = null,
    val page: Int = 0,
    val hasMorePages: Boolean = true,
    val isEmpty: Boolean = false
)

class PaginatedItemsViewModel(
    private val repository: ItemsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PaginatedItemsState(isLoading = true))
    val state: StateFlow<PaginatedItemsState> = _state.asStateFlow()

    init {
        loadFirstPage()
    }

    fun loadFirstPage() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, page = 0) }
            try {
                val items = repository.fetchItems() // 实际应该传 page=0
                _state.update {
                    it.copy(
                        isLoading = false,
                        items = items,
                        hasMorePages = items.isNotEmpty(),
                        page = 1
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "加载失败: ${e.message}"
                    )
                }
            }
        }
    }

    fun loadNextPage() {
        if (_state.value.isLoadingMore || !_state.value.hasMorePages) return

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }
            try {
                val newItems = repository.fetchItems() // 实际应该传 page = _state.value.page
                _state.update { currentState ->
                    currentState.copy(
                        isLoadingMore = false,
                        items = currentState.items + newItems,
                        hasMorePages = newItems.isNotEmpty(),
                        page = currentState.page + 1
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoadingMore = false,
                        error = "加载更多失败: ${e.message}"
                    )
                }
            }
        }
    }
}

@Composable
fun PaginatedItemsListScreen(
    viewModel: PaginatedItemsViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        // 显示列表项
        items(
            items = state.items,
            key = { it.id }
        ) { item ->
            ItemRow(
                item = item,
                onItemClick = {},
                onDeleteClick = {}
            )
        }

        // 加载更多指示器
        if (state.hasMorePages) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isLoadingMore) {
                        CircularProgressIndicator()
                    } else {
                        // 当用户滚动到这里时触发加载更多
                        LaunchedEffect(Unit) {
                            viewModel.loadNextPage()
                        }
                        Text("加载更多...")
                    }
                }
            }
        }
    }
}