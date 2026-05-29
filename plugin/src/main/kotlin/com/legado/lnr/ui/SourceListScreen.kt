package com.legado.lnr.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legado.lnr.model.LegadoBookSource
import com.legado.lnr.utils.SourceManager

/**
 * 书源列表界面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceListScreen(
    sourceManager: SourceManager,
    onBack: () -> Unit,
    onSourceClick: (LegadoBookSource) -> Unit,
    onAddSource: () -> Unit
) {
    var sources by remember { mutableStateOf(sourceManager.getAllSources()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf<LegadoBookSource?>(null) }

    // 刷新列表
    fun refreshSources() {
        sources = if (searchQuery.isNotBlank()) {
            sourceManager.searchSources(searchQuery)
        } else if (selectedGroup != null) {
            sourceManager.getSourcesByGroup(selectedGroup!!)
        } else {
            sourceManager.getAllSources()
        }
    }

    // 获取所有分组
    val groups = remember(sources) {
        sourceManager.getSourceGroups()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("书源管理") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                },
                actions = {
                    // 统计信息
                    Text(
                        text = "${sources.size} 个",
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddSource) {
                Icon(Icons.Default.Add, "添加书源")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // 搜索栏
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    refreshSources()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("搜索书源...") },
                leadingIcon = { Icon(Icons.Default.Search, "搜索") },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            refreshSources()
                        }) {
                            Icon(Icons.Default.Clear, "清除")
                        }
                    }
                },
                singleLine = true
            )

            // 分组筛选
            if (groups.isNotEmpty()) {
                ScrollableTabRow(
                    selectedTabIndex = if (selectedGroup == null) 0 else groups.indexOf(selectedGroup) + 1,
                    modifier = Modifier.fillMaxWidth(),
                    edgePadding = 16.dp
                ) {
                    Tab(
                        selected = selectedGroup == null,
                        onClick = {
                            selectedGroup = null
                            refreshSources()
                        },
                        text = { Text("全部") }
                    )
                    groups.forEach { group ->
                        Tab(
                            selected = selectedGroup == group,
                            onClick = {
                                selectedGroup = group
                                refreshSources()
                            },
                            text = { Text(group) }
                        )
                    }
                }
            }

            // 书源列表
            if (sources.isEmpty()) {
                // 空状态
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "暂无书源",
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "点击右下角按钮添加书源",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(sources) { source ->
                        SourceListItem(
                            source = source,
                            onClick = { onSourceClick(source) },
                            onToggle = { enabled ->
                                sourceManager.toggleSource(source.bookSourceUrl, enabled)
                                refreshSources()
                            },
                            onDelete = {
                                showDeleteDialog = source
                            }
                        )
                    }
                }
            }
        }
    }

    // 删除确认对话框
    showDeleteDialog?.let { source ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("删除书源") },
            text = { Text("确定要删除书源 \"${source.bookSourceName}\" 吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        sourceManager.removeSource(source.bookSourceUrl)
                        showDeleteDialog = null
                        refreshSources()
                    }
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("取消")
                }
            }
        )
    }
}

/**
 * 书源列表项
 */
@Composable
fun SourceListItem(
    source: LegadoBookSource,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 启用开关
            Switch(
                checked = source.enabled,
                onCheckedChange = onToggle
            )

            Spacer(modifier = Modifier.width(12.dp))

            // 书源信息
            Column(
                modifier = Modifier.weight(1f)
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

            // 删除按钮
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
