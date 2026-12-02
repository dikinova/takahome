package com.dkn.z_taka_etc1.p80ui_kmp.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun <T> ScrollableLazyColumnWithDraggableScrollbar(
    items: List<T>,
    modifier: Modifier = Modifier.Companion,
    scrollbarWidth: Dp = 6.dp,
    scrollbarColor: Color = Color.Companion.Gray,
    scrollbarAlpha: Float = 0.6f,
    scrollbarCornerRadius: Dp = 3.dp,
    itemContent: @Composable (T) -> Unit,
) {
    val listState = rememberLazyListState()

    Box(modifier = modifier) {
        LazyColumn(
            state = listState,
            modifier = Modifier.Companion
                .fillMaxSize()
                .padding(end = scrollbarWidth)
        ) {
            items(items) { item ->
                itemContent(item)
            }
        }

        DraggableScrollbar(
            modifier = Modifier.Companion
                .align(Alignment.Companion.CenterEnd)
                .fillMaxHeight(),
            listState = listState,
            color = scrollbarColor,
            alpha = scrollbarAlpha,
            width = scrollbarWidth,
            cornerRadius = scrollbarCornerRadius
        )
    }
}

@Composable
fun DraggableScrollbar(
    modifier: Modifier,
    listState: LazyListState,
    color: Color = Color.Companion.Gray,
    alpha: Float = 0.5f,
    width: Dp = 6.dp,
    cornerRadius: Dp = 3.dp,
) {
    val layoutInfo = listState.layoutInfo
    val coroutineScope = rememberCoroutineScope()
    val totalItems = layoutInfo.totalItemsCount
    val visibleItems = layoutInfo.visibleItemsInfo.size

    if (totalItems == 0 || visibleItems == 0) return

    val firstVisibleIndex = listState.firstVisibleItemIndex
    val proportion = visibleItems.toFloat() / totalItems
    val scrollProgress = firstVisibleIndex.toFloat() / totalItems

    Box(
        modifier = modifier
            .width(width)
            .background(Color.Companion.Transparent)
            .pointerInput(totalItems) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val dragFraction = dragAmount.y / size.height
                    val targetIndexDelta = (dragFraction * totalItems).toInt()
                    val targetIndex = (listState.firstVisibleItemIndex + targetIndexDelta)
                        .coerceIn(0, totalItems - 1)

                    coroutineScope.launch {
                        listState.scrollToItem(targetIndex)
                    }
                }
            }
            .drawBehind {
                val scrollbarHeight = (size.height * proportion).coerceAtLeast(55f)
                val scrollbarOffset = (size.height * scrollProgress)
                drawRoundRect(
                    color = color.copy(alpha = alpha),
                    topLeft = Offset(0f, scrollbarOffset),
                    size = Size(size.width, scrollbarHeight),
                    cornerRadius = CornerRadius(cornerRadius.toPx())
                )
            }
    )
}