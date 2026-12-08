package com.writeandlearn.app.ui.components

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.writeandlearn.app.domain.parser.ImportedItem
import com.writeandlearn.app.domain.parser.TextImportParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.charset.Charset

/**
 * 通过 ContentResolver 的 OpenableColumns.DISPLAY_NAME 安全读取三星「我的文件」返回的真实文件名
 */
fun queryDisplayFileName(context: Context, uri: Uri): String {
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) {
                    val name = cursor.getString(idx)
                    if (!name.isNullOrBlank()) return name
                }
            }
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':') ?: "imported.txt"
}

/**
 * 安全读取本地文件字节并自动兼容 UTF-8 与 GB18030（国产双语词表常见编码）
 */
private fun readTextSmartEncoding(context: Context, uri: Uri): String {
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return ""
    if (bytes.isEmpty()) return ""
    val utf8 = String(bytes, Charsets.UTF_8)
    return if (utf8.contains('\uFFFD')) {
        runCatching { String(bytes, Charset.forName("GB18030")) }.getOrDefault(utf8)
    } else {
        utf8
    }
}

/**
 * 全局复用的学习库离线导入弹窗：
 * - 异步 IO 读取文件，不在文本框内塞入超大文本导致卡顿或崩溃；
 * - 实时解析并展示前 3 条词句预览，确认解析成功后再一键入库；
 * - 支持 .json / .txt / .csv / .srt / .lrc 及直接粘贴文本。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImportDeckDialog(
    initialCategory: String = "CUSTOM",
    onDismiss: () -> Unit,
    onConfirmImport: (rawText: String, title: String, category: String, fileName: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var importTitle by remember { mutableStateOf("") }
    var importCategory by remember { mutableStateOf(initialCategory) }
    var importedFileName by remember { mutableStateOf("") }
    // 从文件读取的完整原文（单独保存，避免大文件卡死 OutlinedTextField）
    var loadedFileRawText by remember { mutableStateOf<String?>(null) }
    // 手动粘贴区文本
    var pastedText by remember { mutableStateOf("") }
    var previewItems by remember { mutableStateOf<List<ImportedItem>>(emptyList()) }
    var isReading by remember { mutableStateOf(false) }
    var readError by remember { mutableStateOf<String?>(null) }

    val activeRawText = loadedFileRawText ?: pastedText

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            isReading = true
            readError = null
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val name = queryDisplayFileName(context, uri)
                        val text = readTextSmartEncoding(context, uri)
                        val parsed = TextImportParser.parseDetailed(text, name)
                        Triple(name, text, parsed)
                    }
                }
                isReading = false
                result.onSuccess { (name, rawText, parsed) ->
                    if (rawText.isBlank() || parsed.items.isEmpty()) {
                        readError = "已读取「$name」，但未解析到有效英文词句，请检查文件格式。"
                        loadedFileRawText = null
                        previewItems = emptyList()
                    } else {
                        importedFileName = name
                        loadedFileRawText = rawText
                        pastedText = ""
                        previewItems = parsed.items
                        importTitle = parsed.title.ifBlank { name.substringBeforeLast('.') }
                        if (!parsed.category.isNullOrBlank()) {
                            importCategory = parsed.category
                        }
                        readError = null
                    }
                }.onFailure { err ->
                    readError = "读取文件失败：${err.localizedMessage ?: "请检查文件权限"}"
                }
            }
        }
    }

    val categories = listOf(
        "BASIC" to "基础英语",
        "BUSINESS" to "商务英语",
        "NCE" to "新概念 1–4 册",
        "MOVIE_AND_READING" to "影视与阅读",
        "CUSTOM" to "自定义学习库"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(18.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "导入离线学习库",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "支持 .json / .txt 双语对照 / .csv / .srt / .lrc 本地文件，或直接粘贴文本",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // 文件选择快捷卡片
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    isReading -> "正在解析文件..."
                                    importedFileName.isNotBlank() -> "已载入：$importedFileName"
                                    else -> "从平板「我的文件」选择"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (loadedFileRawText != null) "已解析 ${previewItems.size} 条离线学习卡片"
                                else "支持 json_decks 与 txt_bilingual 全部文件",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            enabled = !isReading,
                            onClick = { filePicker.launch(arrayOf("*/*")) }
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("选择文件")
                        }
                    }
                }

                readError?.let { msg ->
                    Text(text = msg, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                }

                OutlinedTextField(
                    value = importTitle,
                    onValueChange = { importTitle = it },
                    label = { Text("学习库名称") },
                    placeholder = { Text("选文件后自动填入，也可自定义修改") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { (code, label) ->
                        FilterChip(
                            selected = importCategory == code,
                            onClick = { importCategory = code },
                            label = { Text(label) }
                        )
                    }
                }

                // 若已选中本地文件，展示前 3 条清晰预览（不把全文塞进输入框）；否则提供粘贴文本框
                if (loadedFileRawText != null && previewItems.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "解析预览（共 ${previewItems.size} 条，展示前 3 条）：",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                TextButton(
                                    onClick = {
                                        loadedFileRawText = null
                                        importedFileName = ""
                                        previewItems = emptyList()
                                    }
                                ) { Text("清除重选", fontSize = 11.sp) }
                            }
                            previewItems.take(3).forEachIndexed { idx, item ->
                                Text(
                                    text = "${idx + 1}. ${item.text}" +
                                        if (item.translation.isNotBlank()) " — ${item.translation}" else "",
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = pastedText,
                        onValueChange = { newText ->
                            pastedText = newText
                            previewItems = if (newText.isBlank()) emptyList()
                            else runCatching { TextImportParser.parseDetailed(newText, "").items }.getOrDefault(emptyList())
                        },
                        label = { Text("或者直接粘贴文本（English | 中文 / SRT / CSV / JSON）") },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isReading && activeRawText.isNotBlank() && previewItems.isNotEmpty(),
                onClick = {
                    onConfirmImport(activeRawText, importTitle, importCategory, importedFileName)
                    onDismiss()
                }
            ) {
                Text(if (previewItems.isNotEmpty()) "确认导入 (${previewItems.size} 条)" else "确认导入")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
