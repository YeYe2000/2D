package com.example.data

import com.example.model.SetRecord
import org.json.JSONArray
import org.json.JSONObject

object BackupRestoreHelper {

    fun exportToJson(records: List<SetRecord>): String {
        val jsonArray = JSONArray()
        records.forEach { record ->
            val obj = JSONObject().apply {
                put("id", record.id)
                put("date", record.date)
                put("timeSession", record.timeSession)
                put("setIndex", record.setIndex)
                put("setValue", record.setValue)
                put("twodResult", record.twodResult)
                put("modernNumber", record.modernNumber)
                put("internetNumber", record.internetNumber)
                put("twNumber", record.twNumber)
                put("isManual", record.isManual)
                put("note", record.note)
            }
            jsonArray.put(obj)
        }
        return jsonArray.toString(2)
    }

    fun importFromJson(jsonString: String): List<SetRecord> {
        val list = mutableListOf<SetRecord>()
        if (jsonString.isBlank()) return list
        try {
            val jsonArray = JSONArray(jsonString.trim())
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val record = SetRecord(
                    id = 0, // Auto-generate ID on import to avoid conflict
                    date = obj.optString("date", ""),
                    timeSession = obj.optString("timeSession", ""),
                    setIndex = obj.optString("setIndex", ""),
                    setValue = obj.optString("setValue", ""),
                    twodResult = obj.optString("twodResult", ""),
                    modernNumber = obj.optString("modernNumber", ""),
                    internetNumber = obj.optString("internetNumber", ""),
                    twNumber = obj.optString("twNumber", ""),
                    isManual = obj.optBoolean("isManual", false),
                    note = obj.optString("note", "")
                )
                list.add(record)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}
