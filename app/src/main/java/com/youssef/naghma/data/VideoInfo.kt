package com.youssef.naghma.data

/**
 * Immutable snapshot of the information extracted for a single YouTube video.
 */
data class VideoInfo(
    val title: String,
    val thumbnailUrl: String,
    val durationSeconds: Long,
    val audioUrl: String
)
