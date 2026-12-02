package com.dkn.z_taka_etc1.p80ui_kmp.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// 定义 UI 状态类
data class TextViewUiState(
    val isLoading: Boolean = false,
    val text: String = "",
    val error: String? = null
)

class LongTextViewModel : ViewModel() {
    // 私有 MutableStateFlow
    private val _uiState = MutableStateFlow(TextViewUiState())

    // 对外暴露不可变的 StateFlow
    val uiState: StateFlow<TextViewUiState> = _uiState.asStateFlow()

    init {
        loadText()
    }

    fun loadText() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = fetchLongText()
                _uiState.update { it.copy(isLoading = false, text = result) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = "加载失败: ${e.message}")
                }
            }
        }
    }

    // 模拟网络请求
    private suspend fun fetchLongText(): String {
        kotlinx.coroutines.delay(1500)
        return """这是一段通过网络获取的多行文本。
            |
            |它可以包含多个段落。
            |
            |这是第三行内容，用来展示多行文本的效果。
        """.trimMargin()
    }
}