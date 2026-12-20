package com.yong.taximeter.data.dto

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName

/**
 * Notice DTO
 * - Firebase Firestore -> DTO
 */
data class NoticeDto(
    @DocumentId
    val documentId: String = "",

    @get:PropertyName("id")
    @PropertyName("id")
    val id: String = "",

    @get:PropertyName("title")
    @PropertyName("title")
    val title: String = "",

    @get:PropertyName("content")
    @PropertyName("content")
    val content: String = "",

    @get:PropertyName("type")
    @PropertyName("type")
    val type: String = "",

    @get:PropertyName("minAppVersion")
    @PropertyName("minAppVersion")
    val minAppVersion: String? = null,

    @get:PropertyName("maxAppVersion")
    @PropertyName("maxAppVersion")
    val maxAppVersion: String? = null,

    @get:PropertyName("targetAppVersion")
    @PropertyName("targetAppVersion")
    val targetAppVersion: String? = null,

    @get:PropertyName("createdAt")
    @PropertyName("createdAt")
    val createdAt: Any? = null,

    @get:PropertyName("validUntil")
    @PropertyName("validUntil")
    val validUntil: Any? = null,

    @get:PropertyName("isForDebug")
    @PropertyName("isForDebug")
    val isForDebug: Boolean = false,
)
