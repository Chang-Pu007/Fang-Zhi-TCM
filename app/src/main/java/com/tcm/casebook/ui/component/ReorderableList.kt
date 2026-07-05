@file:OptIn(ExperimentalFoundationApi::class)

package com.tcm.casebook.ui.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/**
 * 支持长按拖拽排序的 LazyColumn。
 *
 * @param items 数据列表
 * @param onMove 交换回调 (fromIndex, toIndex)
 * @param itemContent 条目内容，接收当前是否被拖拽以及拖拽手柄修饰符
 */
@Composable
fun <T> ReorderableLazyColumn(
    items: List<T>,
    onMove: (from: Int, to: Int) -> Unit,
    modifier: Modifier = Modifier,
    itemContent: @Composable LazyItemScope.(item: T, isDragging: Boolean, dragHandle: Modifier) -> Unit
) {
    val listState = rememberLazyListState()
    var draggingItemIndex by remember { mutableStateOf<Int?>(null) }
    var draggingItemOffset by remember { mutableStateOf(0f) }
    val itemHeights = remember { mutableStateMapOf<Int, Float>() }
    val itemOffsets = remember { mutableStateMapOf<Int, Float>() }

    Box(modifier = modifier) {
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
            itemsIndexed(items, key = { index, _ -> index }) { index, item ->
                val isDragging = draggingItemIndex == index
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coordinates ->
                            itemHeights[index] = coordinates.size.height.toFloat()
                            itemOffsets[index] = coordinates.boundsInWindow().top
                        }
                        .then(
                            if (isDragging) {
                                Modifier
                                    .zIndex(1f)
                                    .graphicsLayer { translationY = draggingItemOffset }
                            } else Modifier
                        )
                ) {
                    val dragHandle = Modifier.pointerInput(Unit) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                draggingItemIndex = index
                                draggingItemOffset = 0f
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                draggingItemOffset += dragAmount.y

                                val currentIndex = draggingItemIndex ?: return@detectDragGesturesAfterLongPress
                                val currentHeight = itemHeights[currentIndex] ?: return@detectDragGesturesAfterLongPress
                                val currentCenter = (itemOffsets[currentIndex] ?: 0f) + currentHeight / 2 + draggingItemOffset

                                // 向下拖拽：与下方条目中心比较
                                val nextIndex = currentIndex + 1
                                if (dragAmount.y > 0 && nextIndex < items.size) {
                                    val nextHeight = itemHeights[nextIndex] ?: return@detectDragGesturesAfterLongPress
                                    val nextCenter = (itemOffsets[nextIndex] ?: 0f) + nextHeight / 2
                                    if (currentCenter > nextCenter) {
                                        onMove(currentIndex, nextIndex)
                                        draggingItemIndex = nextIndex
                                        draggingItemOffset -= currentHeight
                                    }
                                }

                                // 向上拖拽
                                val prevIndex = currentIndex - 1
                                if (dragAmount.y < 0 && prevIndex >= 0) {
                                    val prevHeight = itemHeights[prevIndex] ?: return@detectDragGesturesAfterLongPress
                                    val prevCenter = (itemOffsets[prevIndex] ?: 0f) + prevHeight / 2
                                    if (currentCenter < prevCenter) {
                                        onMove(currentIndex, prevIndex)
                                        draggingItemIndex = prevIndex
                                        draggingItemOffset += prevHeight
                                    }
                                }
                            },
                            onDragEnd = {
                                draggingItemIndex = null
                                draggingItemOffset = 0f
                            },
                            onDragCancel = {
                                draggingItemIndex = null
                                draggingItemOffset = 0f
                            }
                        )
                    }
                    itemContent(item, isDragging, dragHandle)
                }
            }
        }
    }
}

/**
 * 默认的拖拽手柄图标。
 */
@Composable
fun DragHandle(modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Default.DragHandle,
        contentDescription = "长按拖拽排序",
        tint = Color.Gray,
        modifier = modifier.padding(8.dp)
    )
}
