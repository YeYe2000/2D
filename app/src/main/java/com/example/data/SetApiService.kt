package com.example.data

import com.example.calculator.SetCalculatorEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ApiSetResponse(
    val isSuccess: Boolean,
    val setIndex: String = "",
    val setValue: String = "",
    val timeSession: String = "",
    val twodResult: String = "",
    val modernNumber: String = "",
    val internetNumber: String = "",
    val twNumber: String = "",
    val errorMessage: String = ""
)

class SetApiService {

    private var simulateApiFailure: Boolean = false

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    fun setSimulateFailure(fail: Boolean) {
        simulateApiFailure = fail
    }

    fun isSimulatingFailure(): Boolean = simulateApiFailure

    /**
     * Attempts to fetch current live SET Index & Value from authentic public 2D APIs.
     */
    suspend fun fetchLiveSetData(): ApiSetResponse = withContext(Dispatchers.IO) {
        if (simulateApiFailure) {
            return@withContext ApiSetResponse(
                isSuccess = false,
                errorMessage = "API မှ Data မရပါ (Simulated Offline / Timeout). ကိုယ်တိုင်ရေးထည့်ပါ သို့မဟုတ် ပြန်လည် ကြိုးစားပါ။"
            )
        }

        val urls = listOf(
            "https://api.thaistock2d.com/2d_result",
            "https://api.thaistock2d.com/live",
            "https://live.2dmyanmar.com/api/v1/live",
            "https://response.2dmyanmar.com/api/v1/live"
        )

        for (url in urls) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android)")
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string() ?: ""
                        if (body.isNotBlank()) {
                            if (body.trim().startsWith("[")) {
                                // JSON Array response format (api.thaistock2d.com/2d_result)
                                val jsonArray = org.json.JSONArray(body)
                                if (jsonArray.length() > 0) {
                                    val firstObj = jsonArray.getJSONObject(0)
                                    val childArray = firstObj.optJSONArray("child")
                                    var liveSet = ""
                                    var liveVal = ""
                                    var live2d = ""
                                    var liveTime = ""

                                    if (childArray != null && childArray.length() > 0) {
                                        // Get latest session entry
                                        val latestSession = childArray.getJSONObject(childArray.length() - 1)
                                        liveSet = latestSession.optString("set", "")
                                        liveVal = latestSession.optString("value", "")
                                        live2d = latestSession.optString("twod", "")
                                        liveTime = latestSession.optString("time", "")
                                    }

                                    if (liveSet.isNotBlank() && liveVal.isNotBlank()) {
                                        return@withContext ApiSetResponse(
                                            isSuccess = true,
                                            setIndex = liveSet,
                                            setValue = liveVal,
                                            twodResult = live2d,
                                            timeSession = if (liveTime.isNotBlank()) liveTime else "16:30:00",
                                            modernNumber = SetCalculatorEngine.calculateModern(liveSet, liveVal),
                                            internetNumber = SetCalculatorEngine.calculateInternet(liveSet),
                                            twNumber = live2d
                                        )
                                    }
                                }
                            } else {
                                // JSON Object response format (api.thaistock2d.com/live)
                                val json = JSONObject(body)
                                val liveObj = json.optJSONObject("live")
                                val liveSet = liveObj?.optString("set", "") ?: json.optString("set", "")
                                val liveVal = liveObj?.optString("value", "") ?: json.optString("value", "")
                                val live2d = liveObj?.optString("twod", "") ?: json.optString("twod", "")
                                val liveTime = liveObj?.optString("time", "") ?: json.optString("time", "")
                                val modern = liveObj?.optString("modern", "") ?: json.optString("modern", "")
                                val internet = liveObj?.optString("internet", "") ?: json.optString("internet", "")
                                val tw = liveObj?.optString("tw", "") ?: json.optString("tw", "")

                                if (liveSet.isNotBlank() && liveVal.isNotBlank()) {
                                    return@withContext ApiSetResponse(
                                        isSuccess = true,
                                        setIndex = liveSet,
                                        setValue = liveVal,
                                        twodResult = live2d,
                                        timeSession = if (liveTime.isNotBlank()) liveTime else "Live Market",
                                        modernNumber = modern,
                                        internetNumber = internet,
                                        twNumber = tw
                                    )
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // If all live API endpoints fail/timeout
        return@withContext ApiSetResponse(
            isSuccess = false,
            errorMessage = "အင်တာနက် အချိတ်အဆက် မရပါ သို့မဟုတ် Live API မှ Response မလာသေးပါ (စတိုးစျေးကွက် ပိတ်ချိန် သို့မဟုတ် Network Error ဖြစ်နိုင်ပါသည်။) ကျေးဇူးပြု၍ ပြန်လည် ကြိုးစားပါ။"
        )
    }
}

