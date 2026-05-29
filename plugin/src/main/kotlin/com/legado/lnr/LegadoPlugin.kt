package com.legado.lnr

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.legado.lnr.ui.SourceDetailScreen
import com.legado.lnr.ui.SourceImportScreen
import com.legado.lnr.ui.SourceListScreen
import com.legado.lnr.utils.SourceManager
import io.nightfish.lightnovelreader.api.plugin.LightNovelReaderPlugin
import io.nightfish.lightnovelreader.api.plugin.Plugin
import io.nightfish.lightnovelreader.api.ui.components.SettingsClickableEntry
import io.nightfish.lightnovelreader.api.userdata.UserDataRepositoryApi

/**
 * LNR-Legado 插件入口
 */
@Suppress("unused")
@Plugin(
    version = BuildConfig.VERSION_CODE,
    name = "Legado",
    versionName = BuildConfig.VERSION_NAME,
    author = "LNR-Legado",
    description = "支持 Legado (lyc486版) JSON 书源的 LNR 插件",
    updateUrl = "",
    apiVersion = 4
)
class LegadoPlugin(
    val userDataRepositoryApi: UserDataRepositoryApi
) : LightNovelReaderPlugin {

    companion object {
        const val TAG = "LegadoPlugin"
    }

    private val sourceManager = SourceManager()
    private var currentScreen by mutableStateOf<Screen>(Screen.Home)

    override fun onLoad() {
        android.util.Log.i(TAG, "Legado Plugin loaded!")
    }

    @Composable
    override fun PageContent(paddingValues: PaddingValues) {
        when (val screen = currentScreen) {
            is Screen.Home -> HomeScreen(paddingValues)
            is Screen.Import -> SourceImportScreen(
                sourceManager = sourceManager,
                onBack = { currentScreen = Screen.Home },
                onImportComplete = { count ->
                    android.util.Log.i(TAG, "Imported $count sources")
                }
            )
            is Screen.List -> SourceListScreen(
                sourceManager = sourceManager,
                onBack = { currentScreen = Screen.Home },
                onSourceClick = { source ->
                    currentScreen = Screen.Detail(source)
                },
                onAddSource = { currentScreen = Screen.Import }
            )
            is Screen.Detail -> SourceDetailScreen(
                source = screen.source,
                onBack = { currentScreen = Screen.List },
                onEdit = { /* TODO: 编辑功能 */ }
            )
        }
    }

    @Composable
    private fun HomeScreen(paddingValues: PaddingValues) {
        val context = LocalContext.current
        val scrollState = rememberScrollState()
        val sourceCount = remember { sourceManager.getSourceCount() }

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .clip(RoundedCornerShape(16.dp)),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // 书源导入
            SettingsClickableEntry(
                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainer),
                title = "导入书源",
                description = "从 JSON 文件导入 Legado 书源",
                onClick = { currentScreen = Screen.Import }
            )

            // 书源管理
            SettingsClickableEntry(
                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainer),
                title = "书源管理",
                description = if (sourceCount > 0) "已加载 $sourceCount 个书源" else "点击查看和管理书源",
                onClick = { currentScreen = Screen.List }
            )

            // 关于
            SettingsClickableEntry(
                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainer),
                title = "关于插件",
                description = "LNR-Legado v${BuildConfig.VERSION_NAME} - 支持 Legado JSON 书源",
                onClick = {
                    android.widget.Toast.makeText(
                        context,
                        "LNR-Legado Plugin v${BuildConfig.VERSION_NAME}",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }

    /**
     * 页面路由
     */
    sealed class Screen {
        object Home : Screen()
        object Import : Screen()
        object List : Screen()
        data class Detail(val source: com.legado.lnr.model.LegadoBookSource) : Screen()
    }
}
