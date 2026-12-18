package com.yong.taximeter.domain.repository

import com.yong.taximeter.domain.model.Notice
import kotlinx.coroutines.flow.Flow

/**
 * Notice Repository Interface
 * - Fetch and cache filtered in-app notices in memory
 * - Manage notice tab badge state and per-notice read IDs
 */
interface NoticeRepository {
    // Fetch notices once from remote source and update memory cache
    suspend fun fetchNotices()

    // Observe filtered and sorted notices in memory
    fun observeNotices(): Flow<List<Notice>>

    // Observe whether the notice tab badge should be shown
    fun observeShowTabBadge(): Flow<Boolean>

    // Observe whether each notice is read or not
    fun observeReadNoticeIds(): Flow<Set<String>>

    // Update last tab opened timestamp to clear tab badge
    fun markNoticeTabOpened()

    // Add notice ID to locally stored read notice set
    fun markNoticeAsRead(noticeId: String)
}
