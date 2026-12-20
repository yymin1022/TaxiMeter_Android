package com.yong.taximeter.data.repository

import com.yong.taximeter.core.common.AppLogger
import com.yong.taximeter.data.datasource.FirestoreDataSource
import com.yong.taximeter.data.dto.NoticeDto
import com.yong.taximeter.data.mapper.NoticeMapper.toDomain
import com.yong.taximeter.domain.model.Notice
import com.yong.taximeter.domain.repository.NoticeRepository
import com.yong.taximeter.domain.usecase.notice.NoticeFilter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class NoticeRepositoryImpl @Inject constructor(
    // Inject Firestore DataSource
    private val firestoreDataSource: FirestoreDataSource,
    // Inject App Logger
    private val logger: AppLogger,
    // App Version Name
    private val currentAppVersion: String,
    // Debug Build Flag
    private val isDebugBuild: Boolean,
): NoticeRepository {
    companion object {
        private const val FIRESTORE_COLLECTION_KEY_NOTICES = "notices"
        private const val FETCH_TIMEOUT_MS = 5_000L
    }

    private val _notices = MutableStateFlow<List<Notice>>(emptyList())

    @Volatile
    private var hasFetched = false
    private val fetchMutex = Mutex()

    override suspend fun fetchNotices() {
        if (hasFetched) return

        fetchMutex.withLock {
            if (hasFetched) return

            try {
                val rawNotices = withTimeoutOrNull(FETCH_TIMEOUT_MS.milliseconds) {
                    firestoreDataSource.getCollectionObjects(
                        collection = FIRESTORE_COLLECTION_KEY_NOTICES,
                        clazz = NoticeDto::class.java,
                    )
                }

                if (rawNotices == null) {
                    logger.log("Notice fetch timed out after ${FETCH_TIMEOUT_MS}ms")
                    hasFetched = true
                    return
                }

                val filteredNotices = NoticeFilter.filterAndSort(
                    notices = rawNotices.mapNotNull { it.toDomain() },
                    currentVersion = currentAppVersion,
                    isDebugBuild = isDebugBuild,
                    currentTimeMillis = System.currentTimeMillis(),
                )
                _notices.value = filteredNotices
                hasFetched = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Keep empty or existing in-memory notices so startup flow is not blocked
                logger.recordException(e, "Failed to fetch notices")
                hasFetched = true
            }
        }
    }

    override fun observeNotices(): Flow<List<Notice>> {
        return _notices.asStateFlow()
    }

    override fun observeShowTabBadge(): Flow<Boolean> = emptyFlow()

    override fun observeReadNoticeIds(): Flow<Set<String>> = emptyFlow()

    override fun markNoticeTabOpened() = Unit

    override fun markNoticeAsRead(noticeId: String) = Unit
}
