package com.tcm.casebook.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.ui.component.AppTopBar
import com.tcm.casebook.ui.component.StandardTerminologyDialog
import com.tcm.casebook.ui.theme.*
import com.tcm.casebook.ui.viewmodel.MainViewModel
import com.tcm.casebook.util.KnowledgeExportUtil
import kotlinx.coroutines.launch

private data class ClassicEntrance(
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val count: Int = -1,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassicScreen(navController: NavController, viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showStandardTermDialog by remember { mutableStateOf(false) }

    val herbs by viewModel.allHerbs.collectAsState()
    val herbalClassics by viewModel.allHerbalClassics.collectAsState()
    val drugs by viewModel.allDrugs.collectAsState()
    val formulas by viewModel.allFormulas.collectAsState()
    val patents by viewModel.allPatentMedicines.collectAsState()
    val proprietaryDrugs by viewModel.allProprietaryDrugs.collectAsState()
    val books by viewModel.allBooks.collectAsState()
    val booksV2 by viewModel.allBooksV2.collectAsState()
    val famousCases by viewModel.allFamousDoctorCases.collectAsState()
    val personalCases by viewModel.allCases.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }

    var importResult by remember { mutableStateOf<KnowledgeExportUtil.ImportResult?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val result = KnowledgeExportUtil.importKnowledge(context, viewModel.repo, uri)
            importResult = result
        }
    }

    val filteredResults = remember(searchQuery, herbs, herbalClassics, drugs, formulas, patents, proprietaryDrugs, books, booksV2) {
        if (searchQuery.isBlank()) emptyList()
        else {
            val q = searchQuery.trim()
            buildList {
                herbs.filter { !it.isDeleted && (it.name.contains(q) || it.efficacy.contains(q)) }
                    .forEach { add(SearchResult("中药", it.name, it.efficacy) { navController.navigate("herb_edit/${it.herbId}") }) }
                drugs.filter { !it.isDeleted && (it.name.contains(q) || it.efficacy.contains(q) || it.category.contains(q)) }
                    .forEach { add(SearchResult("本草", it.name, it.efficacy) { navController.navigate("drug_detail/${it.drugId}") }) }
                formulas.filter { !it.isDeleted && (it.name.contains(q) || it.efficacy.contains(q)) }
                    .forEach { add(SearchResult("方剂", it.name, it.efficacy) { navController.navigate("formula_edit/${it.formulaId}") }) }
                patents.filter { !it.isDeleted && (it.name.contains(q) || it.indication.contains(q)) }
                    .forEach { add(SearchResult("中成药", it.name, it.indication) { navController.navigate("patent_medicine_edit/${it.medicineId}") }) }
                books.filter { !it.isDeleted && it.name.contains(q) }
                    .forEach { add(SearchResult("典籍", it.name, "${it.dynasty} · ${it.author}") { navController.navigate("ebook_shelf") }) }
            }
        }
    }

    val entrances = listOf(
        ClassicEntrance(
            label = "名家医案",
            icon = Icons.Default.School,
            color = IndigoBlue,
            count = famousCases.size,
            onClick = { navController.navigate("classic_cases?initialTab=0") }
        ),
        ClassicEntrance(
            label = "个人医案",
            icon = Icons.Default.FolderShared,
            color = OcherBrown,
            count = personalCases.size,
            onClick = { navController.navigate("classic_cases?initialTab=1") }
        ),
        ClassicEntrance(
            label = "计量换算",
            icon = Icons.Default.SwapHoriz,
            color = CinnabarRed,
            onClick = { navController.navigate("unit_convert") }
        ),
        ClassicEntrance(
            label = "规范用语",
            icon = Icons.Default.Spellcheck,
            color = MedicineGreen,
            onClick = { showStandardTermDialog = true }
        ),
        ClassicEntrance(
            label = "本草库",
            icon = Icons.Default.Spa,
            color = Color(0xFF2E8B57),
            count = drugs.count { !it.isDeleted },
            onClick = { navController.navigate("drug_library") }
        ),
        ClassicEntrance(
            label = "中药饮片库",
            icon = Icons.Default.LocalFlorist,
            color = Color(0xFF6B8E23),
            count = herbs.count { !it.isDeleted },
            onClick = { navController.navigate("herb_library") }
        ),
        ClassicEntrance(
            label = "方剂库",
            icon = Icons.Default.Article,
            color = Color(0xFFB8860B),
            count = formulas.count { !it.isDeleted },
            onClick = { navController.navigate("formula_library") }
        ),
        ClassicEntrance(
            label = "中成药库",
            icon = Icons.Default.Medication,
            color = Color(0xFF5C5C5C),
            count = patents.count { !it.isDeleted } + proprietaryDrugs.count { !it.isDeleted },
            onClick = { navController.navigate("patent_medicines") }
        ),
        ClassicEntrance(
            label = "经络腧穴",
            icon = Icons.Default.Accessibility,
            color = Color(0xFF8B4513),
            count = -1,
            onClick = { navController.navigate("meridian_acupoint") }
        ),
        ClassicEntrance(
            label = "典籍库",
            icon = Icons.Default.MenuBook,
            color = Color(0xFF556B2F),
            count = books.count { !it.isDeleted } + booksV2.count { !it.isDeleted },
            onClick = { navController.navigate("ebook_shelf") }
        )
    )

    Scaffold(
        topBar = {
            AppTopBar(
                title = "经典",
                onBack = { navController.popBackStack() },
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "菜单")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("导出全部知识库") },
                                onClick = {
                                    menuExpanded = false
                                    scope.launch {
                                        val uri = KnowledgeExportUtil.exportAllKnowledge(context, viewModel.repo)
                                        uri?.let {
                                            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                                type = "application/zip"
                                                putExtra(android.content.Intent.EXTRA_STREAM, it)
                                                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(android.content.Intent.createChooser(intent, "导出知识库"))
                                        }
                                    }
                                },
                                leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text("导入知识库") },
                                onClick = {
                                    menuExpanded = false
                                    importLauncher.launch("*/*")
                                },
                                leadingIcon = { Icon(Icons.Default.Download, contentDescription = null) }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = { BottomNavigationBar(navController, "classic") }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 12.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("搜索药、方、穴位、医书等") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "清空")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                singleLine = true,
                shape = RoundedCornerShape(24.dp)
            )

            if (searchQuery.isNotBlank()) {
                if (filteredResults.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("无结果", color = Color.Gray)
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(filteredResults, key = { it.label + it.title + it.subtitle }) { result ->
                            SearchResultItem(result)
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(entrances, key = { it.label }) { entrance ->
                        ClassicGridItem(entrance)
                    }
                }
            }
        }
    }

    if (showStandardTermDialog) {
        StandardTerminologyDialog(
            termsFlow = viewModel.termDictionary,
            onDismiss = { showStandardTermDialog = false }
        )
    }

    importResult?.let { result ->
        AlertDialog(
            onDismissRequest = { importResult = null },
            title = { Text("导入完成") },
            text = {
                Text(
                    "中药 ${result.herbs}，方剂 ${result.formulas}，中成药 ${result.patents}，" +
                            "医书 ${result.books}，板块 ${result.modules}，笔记 ${result.notebooks}。" +
                            if (result.skipped > 0 || result.renamed > 0) "\n跳过 ${result.skipped}，重命名 ${result.renamed}。" else ""
                )
            },
            confirmButton = {
                TextButton(onClick = { importResult = null }) { Text("确定") }
            }
        )
    }
}

private data class SearchResult(
    val label: String,
    val title: String,
    val subtitle: String,
    val onClick: () -> Unit
)

@Composable
private fun SearchResultItem(result: SearchResult) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { result.onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(OchreLight, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(result.label, color = Ochre, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(result.title, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 16.sp)
                Text(
                    result.subtitle,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "展开")
        }
    }
}

@Composable
private fun ClassicGridItem(entrance: ClassicEntrance) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .clickable(onClick = entrance.onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, entrance.color.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(entrance.color.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    entrance.icon,
                    contentDescription = entrance.label,
                    tint = entrance.color,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                entrance.label,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (entrance.count >= 0) {
                Text(
                    "${entrance.count} 条",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
