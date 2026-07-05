@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tcm.casebook.data.entity.FamousDoctorCase
import com.tcm.casebook.ui.viewmodel.MainViewModel

@Composable
fun CaseSearchScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel()
) {
    val cases by viewModel.allFamousDoctorCases.collectAsState()
    var query by remember { mutableStateOf("") }

    val results = remember(query, cases) {
        if (query.isBlank()) emptyList()
        else cases.filter {
            it.title.contains(query) ||
                    it.doctorName.contains(query) ||
                    it.caseText.contains(query) ||
                    it.prescriptionName.contains(query) ||
                    it.tags.contains(query) ||
                    it.symptoms.contains(query)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("搜病名、证型、症状、医家、方剂") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF5A9E8F),
                            unfocusedBorderColor = Color.LightGray
                        ),
                        shape = RoundedCornerShape(4.dp)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            if (query.isBlank()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("输入关键词开始搜索", color = Color.Gray, fontSize = 14.sp)
                }
            } else if (results.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("未找到相关医案", color = Color.Gray, fontSize = 14.sp)
                }
            } else {
                Text("共 ${results.size} 条结果", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(results, key = { it.caseId }) { case ->
                        SearchResultItem(case = case, keyword = query) {
                            navController.navigate("famous_case_detail/${case.caseId}?highlight=$query")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultItem(case: FamousDoctorCase, keyword: String, onClick: () -> Unit) {
    val snippet = remember(case.caseText, keyword) {
        val idx = case.caseText.indexOf(keyword)
        when {
            idx >= 0 -> {
                val start = (idx - 20).coerceAtLeast(0)
                val end = (idx + keyword.length + 30).coerceAtMost(case.caseText.length)
                "...${case.caseText.substring(start, end)}..."
            }
            case.prescriptionName.contains(keyword) -> "处方：${case.prescriptionName}"
            case.symptoms.contains(keyword) -> "症状：${case.symptoms}"
            else -> case.caseText.take(50) + "..."
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(4.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.LightGray)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = case.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF333333)
                )
                Text(
                    text = "${case.doctorName} · ${case.dynasty}",
                    fontSize = 12.sp,
                    color = Color(0xFF999999)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            HighlightText(text = snippet, keyword = keyword, fontSize = 13.sp)
        }
    }
}

@Composable
fun HighlightText(text: String, keyword: String, fontSize: androidx.compose.ui.unit.TextUnit = 14.sp) {
    val annotated = buildAnnotatedString {
        var current = 0
        val lowerText = text.lowercase()
        val lowerKeyword = keyword.lowercase()
        while (true) {
            val idx = lowerText.indexOf(lowerKeyword, current)
            if (idx < 0) {
                append(text.substring(current))
                break
            }
            append(text.substring(current, idx))
            withStyle(
                androidx.compose.ui.text.SpanStyle(
                    color = Color(0xFF5A9E8F),
                    fontWeight = FontWeight.Bold,
                    background = Color(0xFFE8F5F2)
                )
            ) {
                append(text.substring(idx, idx + keyword.length))
            }
            current = idx + keyword.length
        }
    }
    Text(text = annotated, fontSize = fontSize, color = Color(0xFF666666))
}
