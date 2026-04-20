package com.example.mediapicker.model

import android.net.Uri

enum class MediaType { IMAGE, VIDEO }

data class MediaItem(
    val id: Long,
    val uri: Uri,
    val name: String,
    val size: Long,
    val dateAdded: Long,
    val type: MediaType,
    val duration: Long? = null   // ms, only for VIDEO
)
