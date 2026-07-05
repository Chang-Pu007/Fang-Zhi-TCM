@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.Tag
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.LabeledTextField
import com.tcm.casebook.ui.theme.Ochre
import com.tcm.casebook.ui.theme.WarningRed
import com.tcm.casebook.ui.viewmodel.MainViewModel
import java.util.*

private data class TagCategoryMeta(
    val category: String,
    val name: String,
    val color: String = "#E8B86D"
)

private val topGroups = listOf(
    "主诉" to listOf(
        TagCategoryMeta("chief_complaint", "主诉标签")
    ),
    "辨证" to listOf(
        TagCategoryMeta("syndrome_bagang", "八纲辨证", "#E8B86D"),
        TagCategoryMeta("syndrome_zangfu", "五脏六腑辨证", "#8FBC8F"),
        TagCategoryMeta("syndrome_shanghan", "伤寒六经辨证", "#87CEEB"),
        TagCategoryMeta("syndrome_sanjiao", "三焦辨证", "#DDA0DD"),
        TagCategoryMeta("syndrome", "通用辨证", "#E8B86D")
    ),
    "治法" to listOf(
        TagCategoryMeta("treatment", "治法", "#87CEEB")
    ),
    "望诊" to listOf(
        TagCategoryMeta("inspection_faceColor", "面色"),
        TagCategoryMeta("inspection_tongueColor", "舌质/舌色"),
        TagCategoryMeta("inspection_tongueCoating", "舌苔"),
        TagCategoryMeta("inspection_tongueMoisture", "津液"),
        TagCategoryMeta("inspection_specialInspection", "特殊望诊")
    ),
    "问诊" to listOf(
        TagCategoryMeta("inquiry_coldHeat", "寒热"),
        TagCategoryMeta("inquiry_coldHeatDetail", "热型"),
        TagCategoryMeta("inquiry_sweat", "汗"),
        TagCategoryMeta("inquiry_painLocation", "疼痛部位"),
        TagCategoryMeta("inquiry_painNature", "疼痛性质"),
        TagCategoryMeta("inquiry_painPress", "喜按/拒按"),
        TagCategoryMeta("inquiry_painTemp", "得温/得凉"),
        TagCategoryMeta("inquiry_painTime", "昼甚/夜甚"),
        TagCategoryMeta("inquiry_thirst", "口渴"),
        TagCategoryMeta("inquiry_temperaturePref", "喜冷/喜热"),
        TagCategoryMeta("inquiry_appetite", "食欲"),
        TagCategoryMeta("inquiry_taste", "口味"),
        TagCategoryMeta("inquiry_sleep", "睡眠"),
        TagCategoryMeta("inquiry_stool", "大便"),
        TagCategoryMeta("inquiry_urine", "小便"),
        TagCategoryMeta("inquiry_chestAbdomen", "胸腹"),
        TagCategoryMeta("inquiry_earsEyes", "耳目"),
        TagCategoryMeta("inquiry_menstruation", "经带"),
        TagCategoryMeta("inquiry_emotionState", "情志状态"),
        TagCategoryMeta("inquiry_symptomRhythm", "症状节律"),
        TagCategoryMeta("inquiry_reliefFactors", "缓解因素"),
        TagCategoryMeta("inquiry_dietPreference", "饮食偏好"),
        TagCategoryMeta("inquiry_stoolDetail", "二便详细"),
        TagCategoryMeta("inquiry_bodyAreaSymptoms", "身体区域症状"),
        TagCategoryMeta("inquiry_skinSymptoms", "皮肤"),
        TagCategoryMeta("inquiry_muscleBone", "肌肉骨骼")
    ),
    "饮片处理" to listOf(
        TagCategoryMeta("herb_special", "特殊处理", "#87CEFA")
    ),
    "女性专区" to listOf(
        TagCategoryMeta("female_custom", "女性相关标签", "#FFB6C1")
    ),
    "自定义" to listOf(
        TagCategoryMeta("custom", "自定义标签")
    )
)

private val presetColors = listOf(
    "#E8B86D", "#8FBC8F", "#87CEEB", "#FFB6C1", "#DDA0DD",
    "#F0E68C", "#98FB98", "#FFA07A", "#87CEFA", "#D2B48C"
)

@Composable
fun TagManagerScreen(
    navController: NavController,
    type: String,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val allTags by viewModel.allTags.collectAsState()

    val initialGroupIndex = remember(type) {
        when (type) {
            "chief" -> 0
            "syndrome" -> 1
            "treatment" -> 2
            "inspection" -> 3
            "inquiry" -> 4
            else -> 1
        }
    }
    var selectedGroup by remember { mutableIntStateOf(initialGroupIndex) }

    var showAddDialog by remember { mutableStateOf<TagCategoryMeta?>(null) }
    var editTarget by remember { mutableStateOf<Tag?>(null) }
    var deleteTarget by remember { mutableStateOf<Tag?>(null) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "全局标签中心",
                subtitle = "长按标签可编辑/删除",
                onBack = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .fillMaxSize()
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedGroup,
                edgePadding = 0.dp,
                containerColor = Color.Transparent,
                contentColor = Ochre
            ) {
                topGroups.forEachIndexed { index, pair ->
                    Tab(
                        selected = selectedGroup == index,
                        onClick = { selectedGroup = index },
                        text = { Text(pair.first, fontSize = 14.sp) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            val categories = topGroups[selectedGroup].second
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { meta ->
                    val tags = allTags.filter { it.category == meta.category && !it.isDeleted }
                    item(key = meta.category) {
                        TagCategoryCard(
                            meta = meta,
                            tags = tags,
                            onAdd = { showAddDialog = meta },
                            onEdit = { editTarget = it },
                            onDelete = { deleteTarget = it }
                        )
                    }
                }
            }
        }
    }

    showAddDialog?.let { meta ->
        TagEditDialog(
            title = "新增${meta.name}标签",
            initialName = "",
            initialColor = meta.color,
            onDismiss = { showAddDialog = null },
            onSave = { name, color ->
                viewModel.saveTag(
                    Tag(
                        name = name,
                        category = meta.category,
                        color = color,
                        sourceType = "自定义",
                        sortOrder = allTags.count { it.category == meta.category }
                    )
                )
                showAddDialog = null
            }
        )
    }

    editTarget?.let { tag ->
        TagEditDialog(
            title = "编辑标签",
            initialName = tag.name,
            initialColor = tag.color,
            onDismiss = { editTarget = null },
            onSave = { name, color ->
                viewModel.updateTag(tag.copy(name = name, color = color))
                editTarget = null
            }
        )
    }

    deleteTarget?.let { tag ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("确认删除标签") },
            text = { Text("删除“${tag.name}”？") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTagToRecycleBin(tag)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningRed)
                ) { Text("删除") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("取消") } }
        )
    }
}

@Composable
private fun TagCategoryCard(
    meta: TagCategoryMeta,
    tags: List<Tag>,
    onAdd: () -> Unit,
    onEdit: (Tag) -> Unit,
    onDelete: (Tag) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(parseTagColor(meta.color))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(meta.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                IconButton(onClick = onAdd) {
                    Icon(Icons.Default.AddCircle, contentDescription = "新增", tint = Ochre)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (tags.isEmpty()) {
                Text("暂无标签，点击 + 添加", fontSize = 13.sp, color = Color.Gray)
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tags.forEach { tag ->
                        TagChip(
                            tag = tag,
                            onClick = { },
                            onLongClick = { onEdit(tag) },
                            onDelete = { onDelete(tag) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TagChip(
    tag: Tag,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDelete: () -> Unit
) {
    val background = parseTagColor(tag.color)
    Box(
        modifier = Modifier
            .height(36.dp)
            .defaultMinSize(minWidth = 64.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(background.copy(alpha = 0.15f))
            .border(1.dp, background, RoundedCornerShape(18.dp))
            .combinedClickableCompat(onClick = onClick, onLongClick = onLongClick)
            .padding(start = 12.dp, end = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = tag.name,
                fontSize = 14.sp,
                color = Color.DarkGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (tag.sourceType != "预置") {
                Spacer(modifier = Modifier.width(2.dp))
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "删除",
                        tint = WarningRed,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TagEditDialog(
    title: String,
    initialName: String,
    initialColor: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var color by remember { mutableStateOf(initialColor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                LabeledTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "标签名称"
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("颜色", fontSize = 14.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetColors.forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(parseTagColor(c))
                                .clickable { color = c }
                                .then(
                                    if (color == c) Modifier.border(2.dp, Color.DarkGray, CircleShape)
                                    else Modifier
                                )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim(), color) },
                colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                enabled = name.trim().isNotBlank()
            ) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

private fun parseTagColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        Ochre
    }
}

private fun Modifier.combinedClickableCompat(
    onClick: () -> Unit,
    onLongClick: () -> Unit
): Modifier {
    return this.then(
        Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick
        )
    )
}
