package com.hash3.hash3robotclicker.data

import com.google.gson.JsonObject

data class RecordItem(
    val id: String,
    val data: JsonObject
)

fun parseRecords(json: JsonObject): List<RecordItem> {
    val result = mutableListOf<RecordItem>()
    val recordsElement = json.get("records")
    if (recordsElement == null || !recordsElement.isJsonArray) return result
    val recordsArray = recordsElement.asJsonArray
    for (element in recordsArray) {
        if (element.isJsonObject) {
            val obj = element.asJsonObject
            val id = obj.get("id")?.asString ?: ""
            val data = if (obj.has("data") && obj.get("data").isJsonObject) {
                obj.getAsJsonObject("data")
            } else {
                JsonObject()
            }
            result.add(RecordItem(id, data))
        }
    }
    return result
}
