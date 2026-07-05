@file:OptIn(ExperimentalMaterial3Api::class)

package com.tcm.casebook.ui.component

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tcm.casebook.data.entity.TermDictionary
import com.tcm.casebook.ui.theme.Ochre
import kotlinx.coroutines.flow.Flow

@Composable
fun StandardTerminologyDialog(
    termsFlow: Flow<List<TermDictionary>>,
    onDismiss: () -> Unit,
    onSaveAsCase: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val terms by termsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var input by remember { mutableStateOf("") }
    var converted by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("规范用语") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 300.dp, max = 500.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("输入口语化记录") },
                    placeholder = { Text("例如：病人说睡不好、心里烦、嘴里苦") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { converted = convertToStandardTerms(input, terms) },
                    colors = ButtonDefaults.buttonColors(containerColor = Ochre),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("转换为规范用语") }
                Spacer(modifier = Modifier.height(12.dp))
                if (converted.isNotBlank()) {
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("转换结果", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(converted)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row {
                TextButton(
                    onClick = {
                        if (converted.isNotBlank()) {
                            copyToClipboard(context, converted)
                        }
                    },
                    enabled = converted.isNotBlank()
                ) { Text("复制全文") }
                Spacer(modifier = Modifier.width(8.dp))
                if (onSaveAsCase != null) {
                    TextButton(
                        onClick = { onSaveAsCase(converted) },
                        enabled = converted.isNotBlank()
                    ) { Text("回填医案") }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Ochre)
                ) { Text("关闭") }
            }
        }
    )
}

private fun convertToStandardTerms(input: String, terms: List<TermDictionary>): String {
    if (input.isBlank()) return ""
    var result = input
    // 按术语长度降序，避免短词覆盖长词
    val sorted = terms.sortedByDescending { it.colloquial.length }
    sorted.forEach { term ->
        if (term.colloquial.isBlank() || term.standard.isBlank()) return@forEach
        result = result.replace(term.colloquial, term.standard, ignoreCase = true)
    }
    return result
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("规范用语", text))
}
