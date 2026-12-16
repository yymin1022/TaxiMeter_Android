package com.yong.taximeter.domain.model

/**
 * Notice Type
 * - [Notice]: General or new-feature announcement notice
 * - [Update]: App update prompt notice with optional target app version and fixed Play Store URL
 */
sealed interface NoticeType {
    data object Notice: NoticeType

    data class Update(
        val targetAppVersion: String? = null,
    ): NoticeType {
        val storeUrl: String
            get() = STORE_URL

        companion object {
            private const val STORE_URL = "https://play.google.com/store/apps/details?id=com.yong.taximeter"
        }
    }

    companion object {
        fun fromValue(
            value: String,
            targetAppVersion: String? = null,
        ): NoticeType? {
            return when (value.trim().uppercase()) {
                "UPDATE" -> Update(targetAppVersion = targetAppVersion)
                "NOTICE" -> Notice
                else -> null
            }
        }
    }
}

/**
 * In-app Notice Domain Model
 */
data class Notice(
    val id: String,
    val title: String,
    val content: String,
    val type: NoticeType,
    val minAppVersion: String? = null,
    val maxAppVersion: String? = null,
    val createdAt: Long,
    val validUntil: Long? = null,
    val isForDebug: Boolean = false,
)
