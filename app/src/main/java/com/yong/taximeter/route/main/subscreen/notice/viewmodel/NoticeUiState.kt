package com.yong.taximeter.route.main.subscreen.notice.viewmodel

import com.yong.taximeter.domain.model.Notice

/**
 * UI State for [NoticeViewModel]
 */
data class NoticeUiState(
    val notices: List<Notice> = emptyList(),
    val readNoticeIds: Set<String> = emptySet(),
    val selectedNotice: Notice? = null,
    val showStoreShortcut: Boolean = false,
    val openUrlRequest: String? = null,
)
