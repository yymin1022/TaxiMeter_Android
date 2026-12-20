package com.yong.taximeter.domain.usecase.notice

import com.yong.taximeter.domain.model.Notice
import com.yong.taximeter.domain.model.NoticeType

/**
 * Filter, sort, and evaluate action visibility for [Notice] items
 * based on build mode, expiration time, and dot-separated numeric app version.
 */
object NoticeFilter {
    /**
     * Filter [notices] by visibility rules and sort by [Notice.createdAt] descending.
     */
    fun filterAndSort(
        notices: List<Notice>,
        currentVersion: String,
        isDebugBuild: Boolean,
        currentTimeMillis: Long,
    ): List<Notice> {
        return notices
            .filter { notice ->
                matches(
                    notice = notice,
                    currentVersion = currentVersion,
                    isDebugBuild = isDebugBuild,
                    currentTimeMillis = currentTimeMillis,
                )
            }
            .sortedByDescending { it.createdAt }
    }

    /**
     * Check whether [notice] satisfies build, expiration, and app version range rules.
     */
    fun matches(
        notice: Notice,
        currentVersion: String,
        isDebugBuild: Boolean,
        currentTimeMillis: Long,
    ): Boolean {
        if (notice.isForDebug && !isDebugBuild) {
            return false
        }

        val validUntil = notice.validUntil
        if (validUntil != null && validUntil <= currentTimeMillis) {
            return false
        }

        val minAppVersion = notice.minAppVersion?.takeIf { it.isNotBlank() }
        if (minAppVersion != null) {
            val compared = compareVersion(currentVersion, minAppVersion) ?: return false
            if (compared < 0) {
                return false
            }
        }

        val maxAppVersion = notice.maxAppVersion?.takeIf { it.isNotBlank() }
        if (maxAppVersion != null) {
            val compared = compareVersion(currentVersion, maxAppVersion) ?: return false
            if (compared > 0) {
                return false
            }
        }

        return true
    }

    /**
     * Check whether the store shortcut should be shown for [notice] on [currentVersion].
     * - Shown for [NoticeType.Update] when targetAppVersion is unset or strictly newer than [currentVersion].
     */
    fun shouldShowStoreShortcut(
        notice: Notice,
        currentVersion: String,
    ): Boolean {
        return when (val type = notice.type) {
            is NoticeType.Notice -> false
            is NoticeType.Update -> {
                val targetVersion = type.targetAppVersion?.takeIf { it.isNotBlank() } ?: return true
                val compared = compareVersion(currentVersion, targetVersion) ?: return false
                compared < 0
            }
        }
    }

    /**
     * Compare two dot-separated version strings numerically by segment.
     * Returns negative if [versionA] < [versionB], 0 if equal, positive if [versionA] > [versionB],
     * or null if either string cannot be parsed as numeric segments.
     */
    fun compareVersion(
        versionA: String,
        versionB: String,
    ): Int? {
        val partsA = parseVersionSegments(versionA) ?: return null
        val partsB = parseVersionSegments(versionB) ?: return null

        val maxLength = maxOf(partsA.size, partsB.size)
        for (i in 0 until maxLength) {
            val segA = partsA.getOrElse(i) { 0 }
            val segB = partsB.getOrElse(i) { 0 }
            if (segA != segB) {
                return segA.compareTo(segB)
            }
        }
        return 0
    }

    private fun parseVersionSegments(version: String): List<Int>? {
        val trimmed = version.trim()
        if (trimmed.isEmpty()) {
            return null
        }

        val rawSegments = trimmed.split('.')
        val parsed = ArrayList<Int>(rawSegments.size)
        for (segment in rawSegments) {
            val numericPrefix = segment.trim().takeWhile { it.isDigit() }
            val value = numericPrefix.toIntOrNull() ?: return null
            parsed.add(value)
        }
        return parsed
    }
}
