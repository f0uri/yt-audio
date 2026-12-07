package com.youssef.naghma.data

/**
 * A single entry in the local download history.
 */
data class HistoryItem(
    val id: Long,
    val title: String,
    val fileName: String,
    val filePath: String,
    val dateMillis: Long,
    val sizeBytes: Long,
    val favorite: Boolean = false
)
