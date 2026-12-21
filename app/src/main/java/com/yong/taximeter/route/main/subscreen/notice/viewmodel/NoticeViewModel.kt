package com.yong.taximeter.route.main.subscreen.notice.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yong.taximeter.BuildConfig
import com.yong.taximeter.domain.model.Notice
import com.yong.taximeter.domain.model.NoticeType
import com.yong.taximeter.domain.repository.NoticeRepository
import com.yong.taximeter.domain.usecase.notice.NoticeFilter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoticeViewModel @Inject constructor(
    // Inject Notice Repository
    private val noticeRepository: NoticeRepository,
): ViewModel() {
    // UI State
    private val _uiState: MutableStateFlow<NoticeUiState> = MutableStateFlow(NoticeUiState())
    val uiState: StateFlow<NoticeUiState> = _uiState.asStateFlow()

    init {
        observeNoticeData()
    }

    /**
     * Observe filtered notices and read notice IDs from repository
     */
    private fun observeNoticeData() {
        viewModelScope.launch {
            combine(
                noticeRepository.observeNotices(),
                noticeRepository.observeReadNoticeIds(),
            ) { notices, readIds ->
                notices to readIds
            }.collect { (notices, readIds) ->
                _uiState.update { state ->
                    state.copy(
                        notices = notices,
                        readNoticeIds = readIds,
                    )
                }
            }
        }
    }

    /**
     * Select notice item to mark it as read and show detail sheet
     */
    fun selectNotice(notice: Notice) {
        noticeRepository.markNoticeAsRead(notice.id)

        val showStoreShortcut = NoticeFilter.shouldShowStoreShortcut(
            notice = notice,
            currentVersion = BuildConfig.VERSION_NAME,
        )

        _uiState.update {
            it.copy(
                selectedNotice = notice,
                showStoreShortcut = showStoreShortcut,
            )
        }
    }

    /**
     * Dismiss notice detail sheet
     */
    fun dismissNoticeDetail() {
        _uiState.update {
            it.copy(
                selectedNotice = null,
                showStoreShortcut = false,
            )
        }
    }

    /**
     * Request opening Play Store URL for selected update notice
     */
    fun onClickStoreShortcut() {
        val selectedNotice = _uiState.value.selectedNotice ?: return
        val updateType = selectedNotice.type as? NoticeType.Update ?: return
        if (!NoticeFilter.shouldShowStoreShortcut(selectedNotice, BuildConfig.VERSION_NAME)) return

        _uiState.update {
            it.copy(
                openUrlRequest = updateType.storeUrl,
            )
        }
    }

    /**
     * Clear pending store URL open request
     */
    fun clearOpenUrlRequest() {
        _uiState.update {
            it.copy(
                openUrlRequest = null,
            )
        }
    }
}
