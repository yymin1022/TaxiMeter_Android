package com.yong.taximeter.data.mapper

import com.google.firebase.Timestamp
import com.yong.taximeter.data.dto.NoticeDto
import com.yong.taximeter.domain.model.Notice
import com.yong.taximeter.domain.model.NoticeType

/**
 * Notice Mapper
 * - DTO -> Domain Model
 */
object NoticeMapper {
    /**
     * Map [NoticeDto] -> [Notice], returning null if required fields are missing or invalid.
     */
    fun NoticeDto.toDomain(): Notice? {
        val resolvedId = id.ifBlank { documentId }
        if (resolvedId.isBlank() || title.isBlank()) {
            return null
        }

        val resolvedCreatedAt = createdAt.toEpochMillis() ?: return null
        val resolvedValidUntil = if (validUntil != null) {
            validUntil.toEpochMillis() ?: return null
        } else {
            null
        }

        val resolvedTargetAppVersion = targetAppVersion?.takeIf { it.isNotBlank() }
        val resolvedType = NoticeType.fromValue(
            value = type,
            targetAppVersion = resolvedTargetAppVersion,
        ) ?: return null

        return Notice(
            id = resolvedId,
            title = title,
            content = content,
            type = resolvedType,
            minAppVersion = minAppVersion?.takeIf { it.isNotBlank() },
            maxAppVersion = maxAppVersion?.takeIf { it.isNotBlank() },
            createdAt = resolvedCreatedAt,
            validUntil = resolvedValidUntil,
            isForDebug = isForDebug,
        )
    }

    private fun Any?.toEpochMillis(): Long? {
        return when (this) {
            is Timestamp -> seconds * 1_000L + nanoseconds / 1_000_000L
            is Number -> toLong()
            else -> null
        }
    }
}
