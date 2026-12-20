package com.yong.taximeter.route.main.subscreen.notice.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class NoticeViewModel @Inject constructor(
    // Inject Dependencies
): ViewModel() {
    // UI State
    private val _uiState: MutableStateFlow<NoticeUiState> = MutableStateFlow(NoticeUiState)
    val uiState: StateFlow<NoticeUiState> = _uiState.asStateFlow()
}
