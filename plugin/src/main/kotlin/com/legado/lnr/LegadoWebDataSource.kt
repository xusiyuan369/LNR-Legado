package com.legado.lnr

import com.legado.lnr.adapter.ExploreAdapter
import com.legado.lnr.adapter.SearchAdapter
import com.legado.lnr.adapter.BookInfoAdapter
import com.legado.lnr.adapter.TocAdapter
import com.legado.lnr.adapter.ContentAdapter
import com.legado.lnr.model.LegadoBookSource
import com.legado.lnr.utils.SourceManager
import cxhttp.CxHttpHelper
import io.nightfish.lightnovelreader.api.book.BookInformation
import io.nightfish.lightnovelreader.api.book.BookVolumes
import io.nightfish.lightnovelreader.api.book.ChapterContent
import io.nightfish.lightnovelreader.api.web.WebBookDataSource
import io.nightfish.lightnovelreader.api.web.WebDataSource
import io.nightfish.lightnovelreader.api.web.explore.ExploreExpandedPageDataSource
import io.nightfish.lightnovelreader.api.web.explore.ExplorePageProvider
import io.nightfish.lightnovelreader.api.web.explore.ExploreTapPageDataSource
import io.nightfish.lightnovelreader.api.web.search.SearchProvider
import io.nightfish.lightnovelreader.api.web.search.SearchResult
import io.nightfish.lightnovelreader.api.web.search.SearchType
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow

/**
 * Legado Web 数据源
 */
@Suppress("unused")
@WebDataSource(
    name = "LegadoWebDataSource",
    provider = "legado.source"
)
class LegadoWebDataSource : WebBookDataSource {

    private val scope = MainScope()
    private val sourceManager = SourceManager()
    private var currentSource: LegadoBookSource? = null

    init {
        @Suppress("OPT_IN_USAGE")
        CxHttpHelper.init(scope = scope, debugLog = true)
    }

    override val id: Int = "legado".hashCode()

    override suspend fun isOffLine(): Boolean = currentSource == null

    override val offLine: Boolean
        get() = currentSource == null

    override val isOffLineFlow: StateFlow<Boolean> = MutableStateFlow(currentSource == null)

    override val explorePageProvider: ExplorePageProvider = object : ExplorePageProvider.DefaultExplorePageProvider {
        override val explorePageIdList: List<String>
            get() = currentSource?.exploreUrlList?.map { it.first } ?: emptyList()

        override val exploreTapPageDataSourceMap: Map<String, ExploreTapPageDataSource>
            get() = currentSource?.let { source ->
                ExploreAdapter.createTapPageDataSources(source, scope)
            } ?: emptyMap()

        override val exploreExpandedPageDataSourceMap: Map<String, ExploreExpandedPageDataSource>
            get() = currentSource?.let { source ->
                ExploreAdapter.createExpandedPageDataSources(source, scope)
            } ?: emptyMap()
    }

    override val searchProvider: SearchProvider = object : SearchProvider {
        override val searchTypes: List<SearchType>
            get() = listOf(
                SearchType("default", "默认搜索")
            )

        override fun search(
            searchType: SearchType,
            keyword: String
        ): Flow<SearchResult> = flow {
            currentSource?.let { source ->
                SearchAdapter.search(source, keyword).collect { result ->
                    emit(result)
                }
            }
        }
    }

    override suspend fun getBookInformation(id: String): BookInformation {
        return currentSource?.let { source ->
            BookInfoAdapter.getBookInformation(source, id)
        } ?: BookInformation.empty()
    }

    override suspend fun getBookVolumes(id: String): BookVolumes {
        return currentSource?.let { source ->
            TocAdapter.getBookVolumes(source, id)
        } ?: BookVolumes.empty("")
    }

    override suspend fun getChapterContent(chapterId: String, bookId: String): ChapterContent {
        return currentSource?.let { source ->
            ContentAdapter.getChapterContent(source, chapterId, bookId)
        } ?: ChapterContent.empty()
    }

    /**
     * 设置当前书源
     */
    fun setCurrentSource(source: LegadoBookSource) {
        currentSource = source
    }

    /**
     * 获取书源管理器
     */
    fun getSourceManager(): SourceManager = sourceManager
}
