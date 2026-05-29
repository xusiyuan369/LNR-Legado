package com.legado.lnr.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.legado.lnr.model.LegadoBookSource

/**
 * 书源详情界面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceDetailScreen(
    source: LegadoBookSource,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("书源详情") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, "编辑")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // 基本信息
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "基本信息",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    DetailItem("书源名称", source.bookSourceName)
                    DetailItem("书源分组", source.bookSourceGroup)
                    DetailItem("书源地址", source.bookSourceUrl)
                    DetailItem("启用状态", if (source.enabled) "已启用" else "已禁用")
                    DetailItem("探索页", if (source.enabledExplore) "已启用" else "已禁用")
                    DetailItem("排序权重", source.bookSourceOrder.toString())
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 搜索规则
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "搜索规则",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    DetailItem("搜索地址", source.searchUrl)
                    DetailItem("书籍列表", source.ruleSearch.bookList)
                    DetailItem("书名规则", source.ruleSearch.name)
                    DetailItem("作者规则", source.ruleSearch.author)
                    DetailItem("封面规则", source.ruleSearch.coverUrl)
                    DetailItem("简介规则", source.ruleSearch.intro)
                    DetailItem("分类规则", source.ruleSearch.kind)
                    DetailItem("最新章节", source.ruleSearch.lastChapter)
                    DetailItem("字数规则", source.ruleSearch.wordCount)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 探索规则
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "探索规则",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    DetailItem("探索地址", source.exploreUrl)
                    DetailItem("书籍列表", source.ruleExplore.bookList)
                    DetailItem("书名规则", source.ruleExplore.name)
                    DetailItem("作者规则", source.ruleExplore.author)
                    DetailItem("封面规则", source.ruleExplore.coverUrl)
                    DetailItem("简介规则", source.ruleExplore.intro)
                    DetailItem("分类规则", source.ruleExplore.kind)
                    DetailItem("最新章节", source.ruleExplore.lastChapter)
                    DetailItem("字数规则", source.ruleExplore.wordCount)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 书籍信息规则
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "书籍信息规则",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    DetailItem("初始化规则", source.ruleBookInfo.init)
                    DetailItem("书名规则", source.ruleBookInfo.name)
                    DetailItem("作者规则", source.ruleBookInfo.author)
                    DetailItem("封面规则", source.ruleBookInfo.coverUrl)
                    DetailItem("简介规则", source.ruleBookInfo.intro)
                    DetailItem("分类规则", source.ruleBookInfo.kind)
                    DetailItem("最新章节", source.ruleBookInfo.lastChapter)
                    DetailItem("更新时间", source.ruleBookInfo.updateTime)
                    DetailItem("字数规则", source.ruleBookInfo.wordCount)
                    DetailItem("目录地址", source.ruleBookInfo.tocUrl)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 目录规则
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "目录规则",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    DetailItem("初始化规则", source.ruleToc.init)
                    DetailItem("章节列表", source.ruleToc.list)
                    DetailItem("章节名称", source.ruleToc.name)
                    DetailItem("封面规则", source.ruleToc.coverUrl)
                    DetailItem("字数规则", source.ruleToc.wordCount)
                    DetailItem("更新时间", source.ruleToc.updateTime)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 正文规则
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "正文规则",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    DetailItem("正文规则", source.ruleContent.content)
                    DetailItem("标题规则", source.ruleContent.title)
                    DetailItem("替换规则", source.ruleContent.replaceRegex)
                    DetailItem("图片样式", source.ruleContent.imageStyle)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 备注信息
            if (source.bookSourceComment.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "备注信息",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = source.bookSourceComment,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * 详情项
 */
@Composable
fun DetailItem(label: String, value: String) {
    if (value.isNotBlank()) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontSize = 14.sp
            )
        }
    }
}
