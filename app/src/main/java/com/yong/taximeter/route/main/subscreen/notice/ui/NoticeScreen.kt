package com.yong.taximeter.route.main.subscreen.notice.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yong.taximeter.R
import com.yong.taximeter.common.ui.sheet.CommonBottomSheet
import com.yong.taximeter.common.ui.theme.Typography
import com.yong.taximeter.domain.model.Notice
import com.yong.taximeter.domain.model.NoticeType
import com.yong.taximeter.route.main.subscreen.notice.viewmodel.NoticeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Notice Screen
 */
@Composable
fun NoticeScreen(
    modifier: Modifier = Modifier,
    viewModel: NoticeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val openUrlRequest = uiState.openUrlRequest
    LaunchedEffect(openUrlRequest) {
        openUrlRequest?.let { url ->
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            runCatching { context.startActivity(intent) }
            viewModel.clearOpenUrlRequest()
        }
    }

    uiState.selectedNotice?.let { selectedNotice ->
        NoticeDetailBottomSheet(
            notice = selectedNotice,
            showStoreShortcut = uiState.showStoreShortcut,
            onDismiss = viewModel::dismissNoticeDetail,
            onClickStoreShortcut = viewModel::onClickStoreShortcut,
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
    ) {
        if (uiState.notices.isEmpty()) {
            NoticeEmptyView(
                modifier = Modifier.align(Alignment.Center),
            )
        } else {
            NoticeContent(
                modifier = Modifier.fillMaxSize(),
                notices = uiState.notices,
                readNoticeIds = uiState.readNoticeIds,
                onClickNotice = viewModel::selectNotice,
            )
        }
    }
}

/**
 * Empty View when no notices are available
 */
@Composable
private fun NoticeEmptyView(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            modifier = Modifier.size(64.dp),
            imageVector = Icons.Outlined.Notifications,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.notice_empty),
            style = Typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        )
    }
}

/**
 * Notice List Content
 */
@Composable
private fun NoticeContent(
    modifier: Modifier = Modifier,
    notices: List<Notice>,
    readNoticeIds: Set<String>,
    onClickNotice: (Notice) -> Unit,
) {
    LazyColumn(
        modifier = modifier
            .padding(16.dp),
    ) {
        items(
            items = notices,
            key = { it.id },
        ) { notice ->
            val isRead = notice.id in readNoticeIds
            NoticeItemCard(
                modifier = Modifier.fillMaxWidth(),
                notice = notice,
                isRead = isRead,
                onClick = { onClickNotice(notice) },
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/**
 * Card representing a single notice item
 */
@Composable
private fun NoticeItemCard(
    modifier: Modifier = Modifier,
    notice: Notice,
    isRead: Boolean,
    onClick: () -> Unit,
) {
    val dateText = rememberNoticeDateText(notice.createdAt)
    val borderColor = if (isRead) {
        MaterialTheme.colorScheme.outline
    } else {
        MaterialTheme.colorScheme.primary
    }
    val titleColor = if (isRead) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
            width = 1.dp,
            color = borderColor,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NoticeTypeLabel(type = notice.type)

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = dateText,
                    style = Typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.weight(1f))

                if (!isRead) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape,
                            ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = notice.title,
                style = Typography.titleMedium.copy(
                    fontWeight = if (isRead) FontWeight.Normal else FontWeight.Bold,
                ),
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (notice.content.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = notice.content,
                    style = Typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Type Badge Label for [NoticeType]
 */
@Composable
private fun NoticeTypeLabel(
    modifier: Modifier = Modifier,
    type: NoticeType,
) {
    val labelRes = when (type) {
        is NoticeType.Update -> R.string.notice_type_update
        is NoticeType.Notice -> R.string.notice_type_notice
    }
    val containerColor = when (type) {
        is NoticeType.Update -> MaterialTheme.colorScheme.primaryContainer
        is NoticeType.Notice -> MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = when (type) {
        is NoticeType.Update -> MaterialTheme.colorScheme.onPrimaryContainer
        is NoticeType.Notice -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    Surface(
        modifier = modifier,
        color = containerColor,
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            text = stringResource(labelRes),
            style = Typography.labelSmall,
            color = contentColor,
        )
    }
}

/**
 * System Modal Bottom Sheet displaying full notice details
 */
@Composable
private fun NoticeDetailBottomSheet(
    notice: Notice,
    showStoreShortcut: Boolean,
    onDismiss: () -> Unit,
    onClickStoreShortcut: () -> Unit,
) {
    val dateText = rememberNoticeDateText(notice.createdAt)

    CommonBottomSheet(
        onDismiss = onDismiss,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NoticeTypeLabel(type = notice.type)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = dateText,
                style = Typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = notice.title,
            style = Typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(weight = 1f, fill = false)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = notice.content,
                style = Typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (showStoreShortcut) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onClickStoreShortcut,
            ) {
                Text(text = stringResource(R.string.notice_btn_update_store))
            }
        }
    }
}

@Composable
private fun rememberNoticeDateText(timestampMillis: Long): String {
    return remember(timestampMillis) {
        SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault()).format(Date(timestampMillis))
    }
}
