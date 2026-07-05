@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.component

import android.graphics.BitmapFactory
import android.graphics.Paint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tcm.casebook.data.entity.TonguePhotoAnnotation
import com.tcm.casebook.ui.theme.CinnabarRed
import com.tcm.casebook.ui.theme.Ochre
import kotlinx.coroutines.launch

enum class AnnotationTool { Circle, Arrow, Text }

@Composable
fun TongueImageViewerDialog(
    imagePath: String,
    existingAnnotations: List<TonguePhotoAnnotation>,
    onDismiss: () -> Unit,
    onSaveAnnotations: (List<TonguePhotoAnnotation>) -> Unit
) {
    val scope = rememberCoroutineScope()
    val bitmap = remember(imagePath) { BitmapFactory.decodeFile(imagePath)?.asImageBitmap() }

    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var imageSize by remember { mutableStateOf(IntSize.Zero) }

    var tool by remember { mutableStateOf<AnnotationTool?>(null) }
    var annotations by remember { mutableStateOf(existingAnnotations) }
    var draftText by remember { mutableStateOf("") }
    var showTextInput by remember { mutableStateOf(false) }
    var draftStart by remember { mutableStateOf<Offset?>(null) }
    var draftEnd by remember { mutableStateOf<Offset?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            bitmap?.let { bmp ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { imageSize = it }
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = {
                                    scale = 1f
                                    offset = Offset.Zero
                                }
                            )
                        }
                        .transformable(
                            state = rememberTransformableState { zoomChange, panChange, _ ->
                                scale = (scale * zoomChange).coerceIn(1f, 5f)
                                offset += panChange
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = bmp,
                        contentDescription = "舌象",
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                            .drawWithContent {
                                drawContent()
                                annotations.forEach { ann ->
                                    when (ann.type) {
                                        "circle" -> drawCircle(
                                            color = parseAnnotationColor(ann.color),
                                            radius = ann.radius * scale,
                                            center = Offset(
                                                ann.x * size.width * scale + offset.x,
                                                ann.y * size.height * scale + offset.y
                                            ),
                                            style = Stroke(width = 3f)
                                        )
                                        "arrow" -> {
                                            val start = Offset(
                                                ann.x * size.width * scale + offset.x,
                                                ann.y * size.height * scale + offset.y
                                            )
                                            val end = Offset(
                                                ann.endX * size.width * scale + offset.x,
                                                ann.endY * size.height * scale + offset.y
                                            )
                                            drawLine(
                                                color = parseAnnotationColor(ann.color),
                                                start = start,
                                                end = end,
                                                strokeWidth = 3f
                                            )
                                        }
                                        "text" -> drawIntoCanvas { canvas ->
                                            val paint = Paint().apply {
                                                color = android.graphics.Color.parseColor(ann.color)
                                                textSize = 36f
                                            }
                                            canvas.nativeCanvas.drawText(
                                                ann.text,
                                                ann.x * size.width * scale + offset.x,
                                                ann.y * size.height * scale + offset.y,
                                                paint
                                            )
                                        }
                                    }
                                }
                            }
                            .pointerInput(tool, scale) {
                                if (tool == null || tool == AnnotationTool.Text) return@pointerInput
                                detectDragGestures(
                                    onDragStart = { draftStart = it },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        draftEnd = change.position
                                    },
                                    onDragEnd = {
                                        val start = draftStart ?: return@detectDragGestures
                                        val end = draftEnd ?: start
                                        when (tool) {
                                            AnnotationTool.Circle -> {
                                                val radius = (end - start).getDistance() / 2f
                                                val center = (start + end) / 2f
                                                annotations = annotations + TonguePhotoAnnotation(
                                                    type = "circle",
                                                    x = center.x / (imageSize.width * scale),
                                                    y = center.y / (imageSize.height * scale),
                                                    radius = radius / scale
                                                )
                                            }
                                            AnnotationTool.Arrow -> {
                                                annotations = annotations + TonguePhotoAnnotation(
                                                    type = "arrow",
                                                    x = start.x / (imageSize.width * scale),
                                                    y = start.y / (imageSize.height * scale),
                                                    endX = end.x / (imageSize.width * scale),
                                                    endY = end.y / (imageSize.height * scale)
                                                )
                                            }
                                            else -> {}
                                        }
                                        draftStart = null
                                        draftEnd = null
                                    }
                                )
                            }
                            .pointerInput(tool, scale) {
                                if (tool != AnnotationTool.Text) return@pointerInput
                                detectTapGestures { offsetPos ->
                                    draftStart = offsetPos
                                    showTextInput = true
                                }
                            },
                        contentScale = ContentScale.Fit
                    )
                }
            } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("无法加载图片", color = Color.White)
            }

            // 顶部工具栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "关闭", tint = Color.White)
                }
                Row {
                    IconButton(onClick = { tool = if (tool == AnnotationTool.Circle) null else AnnotationTool.Circle }) {
                        Icon(
                            Icons.Default.RadioButtonUnchecked,
                            contentDescription = "画圈",
                            tint = if (tool == AnnotationTool.Circle) Ochre else Color.White
                        )
                    }
                    IconButton(onClick = { tool = if (tool == AnnotationTool.Arrow) null else AnnotationTool.Arrow }) {
                        Icon(
                            Icons.Default.ArrowForward,
                            contentDescription = "箭头",
                            tint = if (tool == AnnotationTool.Arrow) Ochre else Color.White
                        )
                    }
                    IconButton(onClick = { tool = if (tool == AnnotationTool.Text) null else AnnotationTool.Text }) {
                        Icon(
                            Icons.Default.TextFields,
                            contentDescription = "文字",
                            tint = if (tool == AnnotationTool.Text) Ochre else Color.White
                        )
                    }
                    IconButton(onClick = { annotations = emptyList() }) {
                        Icon(Icons.Default.Delete, contentDescription = "清空标注", tint = Color.White)
                    }
                }
                Button(
                    onClick = {
                        scope.launch {
                            onSaveAnnotations(annotations)
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                ) { Text("保存", color = Color.White) }
            }

            if (showTextInput) {
                AlertDialog(
                    onDismissRequest = { showTextInput = false },
                    title = { Text("标注文字") },
                    text = {
                        OutlinedTextField(
                            value = draftText,
                            onValueChange = { draftText = it },
                            label = { Text("输入文字") }
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val pos = draftStart ?: Offset(0.5f * imageSize.width * scale, 0.5f * imageSize.height * scale)
                                annotations = annotations + TonguePhotoAnnotation(
                                    type = "text",
                                    x = pos.x / (imageSize.width * scale),
                                    y = pos.y / (imageSize.height * scale),
                                    text = draftText
                                )
                                draftText = ""
                                showTextInput = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                        ) { Text("确定") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showTextInput = false }) { Text("取消") }
                    }
                )
            }
        }
    }
}

private fun parseAnnotationColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        CinnabarRed
    }
}
