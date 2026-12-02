package com.dkn.z_taka_etc1.p80ui_kmp.demo01

// 定义列表的三种状态
sealed class ItemsUiState {
    object Loading : ItemsUiState()
    data class Success(val items: List<MyItem>) : ItemsUiState()
    data class Error(val message: String) : ItemsUiState()
}

// 或者使用更详细的 state 类（包含更多信息）
data class ItemsListState(
    val isLoading: Boolean = false,
    val items: List<MyItem> = emptyList(),
    val error: String? = null,
    val isEmpty: Boolean = false
) {
    val isSuccess: Boolean = !isLoading && error == null && items.isNotEmpty()
    val isError: Boolean = error != null
}