package com.legado.lnr.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legado.lnr.model.LegadoBookSource
import com.legado.lnr.utils.SourceManager

/**
 * 书源导入界面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceImportScreen(
    sourceManager: SourceManager,
    onBack: () -> Unit,
    onImportComplete: (Int) -> Unit
) {
    val context = LocalContext.current
    var importStatus by remember { mutableStateOf<ImportStatus>(ImportStatus.Idle) }
    var previewSources by remember { mutableStateOf<List<LegadoBookSource>>(emptyList()) }
    var showPreview by remember { mutableStateOf(false) }

    // 文件选择器
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            importStatus = ImportStatus.Loading
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val json = inputStream?.bufferedReader()?.use { it.readText() } ?: ""
                inputStream?.close()

                if (json.isNotBlank()) {
                    val sources = parseSourcesFromJson(json)
                    previewSources = sources
                    showPreview = true
                    importStatus = ImportStatus.Idle
                } else {
                    importStatus = ImportStatus.Error("文件为空")
                }
            } catch (e: Exception) {
                importStatus = ImportStatus.Error("读取文件失败: ${e.message}")
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("导入书源") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                },
                actions = {
                    if (showPreview && previewSources.isNotEmpty()) {
                        IconButton(onClick = {
                            importStatus = ImportStatus.Loading
                            val count = importSources(sourceManager, previewSources)
                            importStatus = ImportStatus.Success(count)
                            showPreview = false
                            previewSources = emptyList()
                            onImportComplete(count)
                        }) {
                            Icon(Icons.Default.Check, "确认导入")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // 导入状态显示
            when (val status = importStatus) {
                is ImportStatus.Loading -> {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("正在处理...")
                }
                is ImportStatus.Success -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            text = "成功导入 ${status.count} 个书源",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                is ImportStatus.Error -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = status.message,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                is ImportStatus.Idle -> {}
            }

            // 书源预览列表
            if (showPreview && previewSources.isNotEmpty()) {
                Text(
                    text = "预览 (${previewSources.size} 个书源)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(previewSources) { source ->
                        SourcePreviewItem(source = source)
                    }
                }
            } else if (!showPreview) {
                // 导入选项
                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = { filePickerLauncher.launch("application/json") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("选择 JSON 文件")
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = {
                        // 从剪贴板导入
                        val clipboard = context.getSystemService(android.content.ClipboardManager::class.java)
                        val clipData = clipboard?.primaryClip
                        if (clipData != null && clipData.itemCount > 0) {
                            val text = clipData.getItemAt(0).text?.toString() ?: ""
                            if (text.isNotBlank()) {
                                importStatus = ImportStatus.Loading
                                val sources = parseSourcesFromJson(text)
                                if (sources.isNotEmpty()) {
                                    previewSources = sources
                                    showPreview = true
                                    importStatus = ImportStatus.Idle
                                } else {
                                    importStatus = ImportStatus.Error("剪贴板中没有有效的书源数据")
                                }
                            }
                        } else {
                            importStatus = ImportStatus.Error("剪贴板为空")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("从剪贴板导入")
                }
            }
        }
    }
}

/**
 * 书源预览项
 */
@Composable
fun SourcePreviewItem(source: LegadoBookSource) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = source.bookSourceName,
                fontWeight = FontWeight.Bold
            )
            if (source.bookSourceGroup.isNotBlank()) {
                Text(
                    text = source.bookSourceGroup,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = source.bookSourceUrl,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * 解析书源 JSON
 */
private fun parseSourcesFromJson(json: String): List<LegadoBookSource> {
    return try {
        val mapper = com.fasterxml.jackson.databind.ObjectMapper().apply {
            configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            registerModule(com.fasterxml.jackson.module.kotlin.KotlinModule.Builder().build())
        }

        try {
            mapper.readValue<List<LegadoBookSource>>(json)
        } catch (e: Exception) {
            try {
                listOf(mapper.readValue<LegadoBookSource>(json))
            } catch (e: Exception) {
                emptyList()
            }
        }
    } catch (e: Exception) {
        emptyList()
    }
}

/**
 * 导入书源
 */
private fun importSources(sourceManager: SourceManager, sources: List<LegadoBookSource>): Int {
    val mapper = com.fasterxml.jackson.databind.ObjectMapper().apply {
        configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        registerModule(com.fasterxml.jackson.module.kotlin.KotlinModule.Builder().build())
    }
    // 一次性序列化整个列表，避免逐个序列化导致的性能问题和重复解析
    val json = mapper.writeValueAsString(sources)
    return sourceManager.importFromJson(json)
}

/**
 * 导入状态
 */
sealed class ImportStatus {
    object Idle : ImportStatus()
    object Loading : ImportStatus()
    data class Success(val count: Int) : ImportStatus()
    data class Error(val message: String) : ImportStatus()
}
