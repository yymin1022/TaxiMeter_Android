package com.yong.taximeter.route.main.subscreen.notice.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.yong.taximeter.route.main.subscreen.notice.viewmodel.NoticeViewModel

/**
 * Notice Screen
 */
@Composable
fun NoticeScreen(
    modifier: Modifier = Modifier,
    viewModel: NoticeViewModel = hiltViewModel(),
) {
    Box(
        modifier = modifier
            .fillMaxSize(),
    )
}
