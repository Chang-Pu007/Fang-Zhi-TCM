@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.EmptyState
import com.tcm.casebook.ui.component.TongueImageViewerDialog
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.DateUtil
import kotlinx.coroutines.launch

@Composable
fun TongueHistoryScreen(
    navController: NavController,
    patientId: Long,
    viewModel: MainViewModel = viewModel()
) {
    val tongueImages by viewModel.getTongueImagesByPatient(patientId).collectAsState(initial = emptyList())
    var index by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    var selectedImage by remember { mutableStateOf<com.tcm.casebook.data.entity.TongueImage?>(null) }
    var selectedAnnotations by remember { mutableStateOf<List<com.tcm.casebook.data.entity.TonguePhotoAnnotation>>(emptyList()) }

    LaunchedEffect(tongueImages) {
        index = 0
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "舌象历史",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (tongueImages.isEmpty()) {
                EmptyState("暂无舌象记录")
            } else {
                val current = tongueImages.getOrNull(index)
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${index + 1} / ${tongueImages.size}", fontSize = 14.sp, color = Color.Gray)
                        Text(
                            current?.let { DateUtil.formatDate(it.captureTime) } ?: "",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .pointerInput(tongueImages.size) {
                                detectHorizontalDragGestures { change, dragAmount ->
                                    change.consume()
                                    if (kotlin.math.abs(dragAmount) > 20) {
                                        index = when {
                                            dragAmount < 0 && index < tongueImages.size - 1 -> index + 1
                                            dragAmount > 0 && index > 0 -> index - 1
                                            else -> index
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        current?.let { img ->
                            val bitmap = remember(img.filePath) {
                                BitmapFactory.decodeFile(img.filePath)?.asImageBitmap()
                            }
                            bitmap?.let {
                                Image(
                                    bitmap = it,
                                    contentDescription = "舌象",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable { selectedImage = img },
                                    contentScale = ContentScale.Fit
                                )
                            } ?: Text("无法加载图片", color = Color.Gray)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        IconButton(
                            onClick = { if (index > 0) index-- },
                            enabled = index > 0
                        ) { Icon(Icons.Default.ArrowBack, contentDescription = "上一张") }
                        IconButton(
                            onClick = { if (index < tongueImages.size - 1) index++ },
                            enabled = index < tongueImages.size - 1
                        ) { Icon(Icons.Default.ArrowForward, contentDescription = "下一张") }
                    }
                }
            }
        }
    }

    selectedImage?.let { img ->
        LaunchedEffect(img.imageId) {
            selectedAnnotations = viewModel.repo.getTonguePhotoAnnotationsByImageSync(img.imageId)
        }
        TongueImageViewerDialog(
            imagePath = img.filePath,
            existingAnnotations = selectedAnnotations,
            onDismiss = { selectedImage = null },
            onSaveAnnotations = { annotations ->
                scope.launch {
                    viewModel.repo.deleteTonguePhotoAnnotationsByImage(img.imageId)
                    viewModel.repo.saveTonguePhotoAnnotations(annotations.map { it.copy(imageId = img.imageId) })
                    selectedImage = null
                }
            }
        )
    }
}
