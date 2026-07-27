package com.example.data

import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class ApiSetResponse(
    val isSuccess: Boolean,
    val setIndex: String = "",
    val setValue: String = "",
    val timeSession: String = "",
    val errorMessage: String = ""
)

class SetApiService {

    private var simulateApiFailure: Boolean = false

    fun setSimulateFailure(fail: Boolean) {
        simulateApiFailure = fail
    }

    fun isSimulatingFailure(): Boolean = simulateApiFailure

    /**
     * Attempts to fetch current live SET Index & Value.
     * If simulateApiFailure is true or network fails, returns ApiSetResponse with isSuccess = false
     */
    suspend fun fetchLiveSetData(): ApiSetResponse {
        delay(1000) // Simulate network request delay

        if (simulateApiFailure) {
            return ApiSetResponse(
                isSuccess = false,
                errorMessage = "API မှ Data မရပါ (Server Offline / Network Timeout). အောက်ပါ Set / Value ကို မူလ သို့မဟုတ် manual ထည့်သွင်းပါ။"
            )
        }

        // Generate realistic simulated live market data
        val baseSet = 1380.0 + Random.nextDouble(1.0, 15.0)
        val baseVal = 45000.0 + Random.nextDouble(100.0, 8000.0)

        val setStr = String.format(Locale.US, "%.2f", baseSet)
        val valStr = String.format(Locale.US, "%.2f", baseVal)

        val currentHour = SimpleDateFormat("HH", Locale.US).format(Date()).toIntOrNull() ?: 12
        val sessionStr = if (currentHour < 13) "12:01 PM (မနက်)" else "4:30 PM (ညနေ)"

        return ApiSetResponse(
            isSuccess = true,
            setIndex = setStr,
            setValue = valStr,
            timeSession = sessionStr
        )
    }
}
