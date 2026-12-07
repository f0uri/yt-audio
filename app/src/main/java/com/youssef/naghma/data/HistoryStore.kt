package com.youssef.naghma.data

/**
 * Persists and reads the download history using SharedPreferences (built-in,
 * no extra dependency). Items are stored as a JSON array, newest first.
 */
object HistoryStore {

    private const val KEY = "history_json"

    fun save(context: android.content.Context, items: List<HistoryItem>) {
        val prefs = context.getSharedPreferences("naghma", android.content.Context.MODE_PRIVATE)
        prefs.edit().putString(KEY, toJson(items)).apply()
    }

    fun load(context: android.content.Context): List<HistoryItem> {
        val prefs = context.getSharedPreferences("naghma", android.content.Context.MODE_PRIVATE)
        return fromJson(prefs.getString(KEY, null) ?: "")
    }

    fun toJson(items: List<HistoryItem>): String {
        val sb = StringBuilder("[")
        items.forEachIndexed { i, item ->
            if (i > 0) sb.append(",")
            sb.append(
                "{\"id\":${item.id}," +
                    "\"title\":${jsonString(item.title)}," +
                    "\"fileName\":${jsonString(item.fileName)}," +
                    "\"filePath\":${jsonString(item.filePath)}," +
                    "\"dateMillis\":${item.dateMillis}," +
                    "\"sizeBytes\":${item.sizeBytes}," +
                    "\"favorite\":${item.favorite}}"
            )
        }
        sb.append("]")
        return sb.toString()
    }

    fun fromJson(json: String): List<HistoryItem> {
        if (json.isBlank()) return emptyList()
        return try {
            val arr = org.json.JSONArray(json)
            val list = mutableListOf<HistoryItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    HistoryItem(
                        id = obj.getLong("id"),
                        title = obj.optString("title", ""),
                        fileName = obj.optString("fileName", ""),
                        filePath = obj.optString("filePath", ""),
                        dateMillis = obj.optLong("dateMillis", 0L),
                        sizeBytes = obj.optLong("sizeBytes", 0L),
                        favorite = obj.optBoolean("favorite", false)
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun jsonString(s: String): String {
        val sb = StringBuilder("\"")
        for (c in s) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (c < ' ') {
                    sb.append(String.format(java.util.Locale.US, "\\u%04x", c.code))
                } else {
                    sb.append(c)
                }
            }
        }
        sb.append("\"")
        return sb.toString()
    }
}
