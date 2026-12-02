package com.dkn.z_taka_etc1.p80ui_kmp.demo01

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ItemsListScreen(
    viewModel: ItemsViewModel = viewModel(),
    onItemClick: (MyItem) -> Unit = {}
) {
    // 收集状态
    val state by viewModel.listState.collectAsState()

    // 或者使用密封类方式
    // val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("项目列表 ${state.items.size}") },
                actions = {
                    IconButton(onClick = { viewModel.refreshItems() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "刷新"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading -> {
                    // 加载状态
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("正在加载列表...")
                    }
                }

                state.error != null -> {
                    // 错误状态
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.error!!,
                            color = MaterialTheme.colors.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.refreshItems() }) {
                            Text("重试")
                        }
                    }
                }

                state.items.isEmpty() -> {
                    // 空状态
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("暂无数据")
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.refreshItems() }) {
                            Text("刷新")
                        }
                    }
                }

                else -> {
                    // 成功状态：显示列表
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(
                            items = state.items,
                            key = { item -> item.id } // 使用 id 作为 key
                        ) { item ->
                            ItemRow(
                                item = item,
                                onItemClick = onItemClick,
                                onDeleteClick = { viewModel.removeItem(it.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}