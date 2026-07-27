package com.example.data

import com.example.model.SetRecord
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupRestoreHelper {

    fun exportToJson(records: List<SetRecord>): String {
        val dataArray = JSONArray()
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
            dataArray.put(obj)
        }

        val jsonStr = dataArray.toString()
        val md = MessageDigest.getInstance("MD5")
        val digest = md.digest(jsonStr.toByteArray(Charsets.UTF_8))
        val checksum = digest.joinToString("") { "%02x".format(it) }

        val rootObj = JSONObject().apply {
            put("metadata", JSONObject().apply {
                put("version", "5.0")
                put("saved_at", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))
                put("records", records.size)
                put("checksum", checksum)
            })
            put("data", dataArray)
        }

        return rootObj.toString(2)
    }

    fun importFromJson(jsonString: String): List<SetRecord> {
        val list = mutableListOf<SetRecord>()
        if (jsonString.isBlank()) return list
        try {
            val trimmed = jsonString.trim()
            val dataArray: JSONArray = if (trimmed.startsWith("{")) {
                val root = JSONObject(trimmed)
                root.optJSONArray("data") ?: JSONArray()
            } else {
                JSONArray(trimmed)
            }

            for (i in 0 until dataArray.length()) {
                val obj = dataArray.getJSONObject(i)

                // Handle nested child array from API / python format if present
                val childArray = obj.optJSONArray("child")
                if (childArray != null && childArray.length() > 0) {
                    val dateVal = obj.optString("date", "")
                    for (c in 0 until childArray.length()) {
                        val childObj = childArray.getJSONObject(c)
                        val timeStr = childObj.optString("time", "12:01:00")
                        val setStr = childObj.optString("set", "")
                        val valStr = childObj.optString("value", "")
                        val twodStr = childObj.optString("twod", "")

                        list.add(
                            SetRecord(
                                id = 0,
                                date = dateVal,
                                timeSession = if (timeStr.contains("12")) "12:01 PM" else "4:30 PM",
                                setIndex = setStr,
                                setValue = valStr,
                                twodResult = twodStr,
                                modernNumber = "",
                                internetNumber = "",
                                twNumber = twodStr,
                                isManual = false,
                                note = "V5 Import"
                            )
                        )
                    }
                } else {
                    val record = SetRecord(
                        id = 0, // Auto-generate ID on import
                        date = obj.optString("date", ""),
                        timeSession = obj.optString("timeSession", ""),
                        setIndex = obj.optString("setIndex", obj.optString("set", "")),
                        setValue = obj.optString("setValue", obj.optString("value", "")),
                        twodResult = obj.optString("twodResult", obj.optString("twod", "")),
                        modernNumber = obj.optString("modernNumber", ""),
                        internetNumber = obj.optString("internetNumber", ""),
                        twNumber = obj.optString("twNumber", ""),
                        isManual = obj.optBoolean("isManual", false),
                        note = obj.optString("note", "Imported Record")
                    )
                    list.add(record)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}
