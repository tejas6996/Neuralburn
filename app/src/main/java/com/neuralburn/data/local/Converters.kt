package com.neuralburn.data.local

import androidx.room.TypeConverter
import com.neuralburn.data.local.json.DatasetItemJson
import com.neuralburn.data.local.json.QuestionResultJson
import org.json.JSONArray
import org.json.JSONObject

/**
 * Room [TypeConverter]s for the "complex types" embedded as JSON columns.
 *
 * Uses android's built-in `org.json` (no extra dependency, no compiler plugin),
 * so Room's annotation processor can always resolve every referenced type. All
 * parsing is defensive — a malformed/empty column yields an empty collection.
 */
class Converters {

    // ---- List<DatasetItemJson> ----
    @TypeConverter
    fun datasetItemsToJson(value: List<DatasetItemJson>): String {
        val arr = JSONArray()
        value.forEach { item ->
            arr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("content", item.content)
                    .put("type", item.type),
            )
        }
        return arr.toString()
    }

    @TypeConverter
    fun jsonToDatasetItems(value: String): List<DatasetItemJson> {
        if (value.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(value)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                DatasetItemJson(
                    id = o.optString("id"),
                    content = o.optString("content"),
                    type = o.optString("type"),
                )
            }
        }.getOrDefault(emptyList())
    }

    // ---- List<QuestionResultJson> ----
    @TypeConverter
    fun questionResultsToJson(value: List<QuestionResultJson>): String {
        val arr = JSONArray()
        value.forEach { r ->
            arr.put(
                JSONObject()
                    .put("questionId", r.questionId)
                    .put("userAnswer", r.userAnswer)
                    .put("isCorrect", r.isCorrect)
                    .put("responseTimeMs", r.responseTimeMs)
                    .put("pointsAwarded", r.pointsAwarded)
                    .put("comboAfter", r.comboAfter),
            )
        }
        return arr.toString()
    }

    @TypeConverter
    fun jsonToQuestionResults(value: String): List<QuestionResultJson> {
        if (value.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(value)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                QuestionResultJson(
                    questionId = o.optString("questionId"),
                    userAnswer = o.optString("userAnswer"),
                    isCorrect = o.optBoolean("isCorrect"),
                    responseTimeMs = o.optLong("responseTimeMs"),
                    pointsAwarded = o.optInt("pointsAwarded"),
                    comboAfter = o.optInt("comboAfter", 1),
                )
            }
        }.getOrDefault(emptyList())
    }

    // ---- List<String> ----
    @TypeConverter
    fun stringListToJson(value: List<String>): String {
        val arr = JSONArray()
        value.forEach { arr.put(it) }
        return arr.toString()
    }

    @TypeConverter
    fun jsonToStringList(value: String): List<String> {
        if (value.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(value)
            (0 until arr.length()).map { arr.getString(it) }
        }.getOrDefault(emptyList())
    }

    // ---- Map<String, Float> ----
    @TypeConverter
    fun stringFloatMapToJson(value: Map<String, Float>): String {
        val o = JSONObject()
        value.forEach { (k, v) -> o.put(k, v.toDouble()) }
        return o.toString()
    }

    @TypeConverter
    fun jsonToStringFloatMap(value: String): Map<String, Float> {
        if (value.isBlank()) return emptyMap()
        return runCatching {
            val o = JSONObject(value)
            o.keys().asSequence().associateWith { o.getDouble(it).toFloat() }
        }.getOrDefault(emptyMap())
    }

    // ---- Map<String, Int> ----
    @TypeConverter
    fun stringIntMapToJson(value: Map<String, Int>): String {
        val o = JSONObject()
        value.forEach { (k, v) -> o.put(k, v) }
        return o.toString()
    }

    @TypeConverter
    fun jsonToStringIntMap(value: String): Map<String, Int> {
        if (value.isBlank()) return emptyMap()
        return runCatching {
            val o = JSONObject(value)
            o.keys().asSequence().associateWith { o.getInt(it) }
        }.getOrDefault(emptyMap())
    }

    // ---- Map<String, String> ----
    @TypeConverter
    fun stringMapToJson(value: Map<String, String>): String {
        val o = JSONObject()
        value.forEach { (k, v) -> o.put(k, v) }
        return o.toString()
    }

    @TypeConverter
    fun jsonToStringMap(value: String): Map<String, String> {
        if (value.isBlank()) return emptyMap()
        return runCatching {
            val o = JSONObject(value)
            o.keys().asSequence().associateWith { o.getString(it) }
        }.getOrDefault(emptyMap())
    }
}
