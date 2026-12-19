package com.yong.taximeter.data.repository

import com.yong.taximeter.domain.model.Notice
import com.yong.taximeter.domain.repository.NoticeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoticeRepositoryImpl @Inject constructor(
    // Inject instances
): NoticeRepository {
    override suspend fun fetchNotices() = Unit

    override fun observeNotices(): Flow<List<Notice>> = emptyFlow()

    override fun observeShowTabBadge(): Flow<Boolean> = emptyFlow()

    override fun observeReadNoticeIds(): Flow<Set<String>> = emptyFlow()

    override fun markNoticeTabOpened() = Unit

    override fun markNoticeAsRead(noticeId: String) = Unit
}
