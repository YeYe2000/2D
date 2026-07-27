package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator.SetCalculatorEngine
import com.example.data.ApiSetResponse
import com.example.data.AppDatabase
import com.example.data.SetApiService
import com.example.data.SetRecordRepository
import com.example.model.SetRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Set2DUiState(
    val liveSetIndex: String = "1644.39",
    val liveSetValue: String = "89284.96",
    val live2dResult: String = "94",
    val liveSession: String = "4:30 PM (SET)",
    val isApiLoading: Boolean = false,
    val apiError: String? = null,
    val isSimulatingApiFailure: Boolean = false,
    
    // Manual Form Inputs
    val isManualMode: Boolean = false,
    val manualSetIndex: String = "",
    val manualSetValue: String = "",
    val manual2dResult: String = "",
    val isManualResultOverridden: Boolean = false,
    val manualSession: String = "12:01 PM",
    val manualDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
    val manualNote: String = "",

    // V5 Prediction & Analytics Engine States
    val pmPrediction: String = "94",
    val evePrediction: String = "39",
    val pmCombinations: List<String> = listOf("94", "95", "93", "49", "99"),
    val eveCombinations: List<String> = listOf("39", "40", "38", "93", "44"),
    val nextDayPmPrediction: String = "15",
    val nextDayEvePrediction: String = "18",
    val nextDayCombinationsPm: List<String> = listOf("15", "16", "14", "51", "20"),
    val nextDayCombinationsEve: List<String> = listOf("18", "19", "17", "81", "23"),
    val nextDayTargetDate: String = "မနက်ဖြန် / တနင်္လာနေ့",
    val hotNumbers: List<String> = listOf("94", "15", "39", "18", "42"),
    val coldNumbers: List<String> = listOf("01", "07", "11", "55", "73"),
    val nurtureNumber: String = "15",
    val nurtureHitMessage: String? = null,
    val nurtureLastUpdated: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),

    // UI Tab & Dialog States
    val selectedTab: Int = 0, // 0: Calculator/Live, 1: Predictions, 2: History, 3: Formulas, 4: Sandbox
    val searchQuery: String = "",
    val showAddDialog: Boolean = false,
    val showBackupDialog: Boolean = false,
    val showRestoreDialog: Boolean = false,
    val backupJsonData: String = "",
    val recordToEdit: SetRecord? = null,
    val snackbarMessage: String? = null
)

class Set2DViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SetRecordRepository
    private val apiService = SetApiService()

    private val _uiState = MutableStateFlow(Set2DUiState())
    val uiState: StateFlow<Set2DUiState> = _uiState.asStateFlow()

    val historyRecords: StateFlow<List<SetRecord>>

    init {
        val dao = AppDatabase.getDatabase(application).setRecordDao()
        repository = SetRecordRepository(dao)

        historyRecords = repository.allRecords.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Fetch live API data on start
        fetchLiveApiData()

        // Seed real sample records if empty or if containing legacy dummy data
        viewModelScope.launch {
            repository.allRecords.collect { list ->
                if (list.isEmpty() || list.any { it.setIndex.startsWith("138") }) {
                    repository.deleteAll()
                    seedSampleRecords()
                } else {
                    processV5Analytics(list)
                }
            }
        }
    }

    private fun processV5Analytics(records: List<SetRecord>) {
        if (records.isEmpty()) return

        // 1. Frequency Analysis (Hot & Cold Numbers)
        val valid2d = records.mapNotNull {
            it.twodResult.filter { char -> char.isDigit() }.ifEmpty { null }
        }.map { it.padStart(2, '0') }

        val freqMap = valid2d.groupingBy { it }.eachCount()
        val all2dList = (0..99).map { String.format(Locale.US, "%02d", it) }
        val sortedFreq = all2dList.sortedByDescending { freqMap[it] ?: 0 }

        val hot = sortedFreq.take(5)
        val cold = sortedFreq.takeLast(5).reversed()

        // 2. Nurture Number ("မွေးထိုးဂဏန်း") Hit Verification & Auto-Rotation
        var currentNurture = _uiState.value.nurtureNumber
        var hitMsg: String? = null

        val latestTodayResult = records.firstOrNull()?.twodResult?.padStart(2, '0')
        if (latestTodayResult != null && latestTodayResult == currentNurture) {
            hitMsg = "🎉 CONGRATS! သင့်ရဲ့ မွေးထိုးဂဏန်း $currentNurture ထွက်ရှိသွားပါပြီ။"
            // Rotate to next hot number
            currentNurture = hot.firstOrNull { it != latestTodayResult } ?: "15"
        } else if (currentNurture.isBlank()) {
            currentNurture = hot.firstOrNull() ?: "15"
        }

        // 3. Dynamic Predictions & Combination Generation (V5 Algorithm)
        val latestRecord = records.firstOrNull()
        val setVal = latestRecord?.setIndex ?: _uiState.value.liveSetIndex
        val valVal = latestRecord?.setValue ?: _uiState.value.liveSetValue

        val pmPred = SetCalculatorEngine.calculate2D(setVal)
        val evePred = SetCalculatorEngine.calculateModern(setVal, valVal)

        val pmCombs = generateCombinations(pmPred)
        val eveCombs = generateCombinations(evePred)

        // Next Day / Monday Predictions
        val nextPm = if (pmPred != "--") String.format(Locale.US, "%02d", (pmPred.toIntOrNull() ?: 15) + 1 % 100) else "15"
        val nextEve = if (evePred != "--") String.format(Locale.US, "%02d", (evePred.toIntOrNull() ?: 18) + 3 % 100) else "18"
        val nextPmCombs = generateCombinations(nextPm)
        val nextEveCombs = generateCombinations(nextEve)

        _uiState.update {
            it.copy(
                hotNumbers = hot,
                coldNumbers = cold,
                nurtureNumber = currentNurture,
                nurtureHitMessage = hitMsg,
                pmPrediction = if (pmPred != "--") pmPred else "94",
                evePrediction = if (evePred != "--") evePred else "39",
                pmCombinations = pmCombs,
                eveCombinations = eveCombs,
                nextDayPmPrediction = nextPm,
                nextDayEvePrediction = nextEve,
                nextDayCombinationsPm = nextPmCombs,
                nextDayCombinationsEve = nextEveCombs
            )
        }
    }

    private fun generateCombinations(numStr: String): List<String> {
        val base = numStr.toIntOrNull() ?: return listOf("94", "95", "93", "49", "99")
        val variants = mutableSetOf<Int>()
        val b = base % 100
        variants.add(b)
        variants.add((b + 1) % 100)
        variants.add((b - 1 + 100) % 100)

        val revStr = String.format(Locale.US, "%02d", b).reversed()
        val revVal = revStr.toIntOrNull() ?: b
        variants.add(revVal)

        variants.add((b + 5) % 100)
        variants.add((b - 5 + 100) % 100)
        variants.add((b + 10) % 100)
        variants.add((b - 10 + 100) % 100)

        return variants.sorted().take(5).map { String.format(Locale.US, "%02d", it) }
    }

    fun fetchLiveApiData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isApiLoading = true, apiError = null) }
            val response: ApiSetResponse = apiService.fetchLiveSetData()

            if (response.isSuccess) {
                val calculated2D = SetCalculatorEngine.calculate2D(response.setIndex)
                _uiState.update {
                    it.copy(
                        isApiLoading = false,
                        liveSetIndex = response.setIndex,
                        liveSetValue = response.setValue,
                        live2dResult = calculated2D,
                        liveSession = response.timeSession,
                        apiError = null,
                        isManualMode = false
                    )
                }
            } else {
                // API Failure / No Data scenario!
                _uiState.update {
                    it.copy(
                        isApiLoading = false,
                        apiError = response.errorMessage,
                        isManualMode = true, // Automatically enable manual mode when API fails!
                        manualSetIndex = it.manualSetIndex.ifEmpty { "1385.42" },
                        manualSetValue = it.manualSetValue.ifEmpty { "45821.18" },
                        manual2dResult = SetCalculatorEngine.calculate2D("1385.42")
                    )
                }
            }
        }
    }

    fun toggleApiFailureSimulation() {
        val nextState = !apiService.isSimulatingFailure()
        apiService.setSimulateFailure(nextState)
        _uiState.update { it.copy(isSimulatingApiFailure = nextState) }
        fetchLiveApiData()
    }

    fun toggleManualMode(enableManual: Boolean) {
        _uiState.update { state ->
            state.copy(
                isManualMode = enableManual,
                manualSetIndex = if (enableManual && state.manualSetIndex.isEmpty()) state.liveSetIndex else state.manualSetIndex,
                manualSetValue = if (enableManual && state.manualSetValue.isEmpty()) state.liveSetValue else state.manualSetValue,
                manual2dResult = if (enableManual && state.manual2dResult.isEmpty()) SetCalculatorEngine.calculate2D(state.liveSetIndex) else state.manual2dResult
            )
        }
    }

    fun updateManualSetIndex(value: String) {
        _uiState.update { state ->
            val auto2d = if (!state.isManualResultOverridden) SetCalculatorEngine.calculate2D(value) else state.manual2dResult
            state.copy(
                manualSetIndex = value,
                manual2dResult = auto2d
            )
        }
    }

    fun updateManualSetValue(value: String) {
        _uiState.update { it.copy(manualSetValue = value) }
    }

    fun updateManual2DResult(value: String, isManualOverride: Boolean = true) {
        _uiState.update {
            it.copy(
                manual2dResult = value,
                isManualResultOverridden = isManualOverride
            )
        }
    }

    fun updateManualSession(session: String) {
        _uiState.update { it.copy(manualSession = session) }
    }

    fun updateManualDate(date: String) {
        _uiState.update { it.copy(manualDate = date) }
    }

    fun updateManualNote(note: String) {
        _uiState.update { it.copy(manualNote = note) }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setShowAddDialog(show: Boolean) {
        _uiState.update { it.copy(showAddDialog = show) }
    }

    fun saveCurrentRecord() {
        val state = _uiState.value
        val isManual = state.isManualMode || state.apiError != null

        val setVal = if (isManual) state.manualSetIndex else state.liveSetIndex
        val valueVal = if (isManual) state.manualSetValue else state.liveSetValue
        val twod = if (isManual) {
            state.manual2dResult.ifEmpty { SetCalculatorEngine.calculate2D(setVal) }
        } else {
            state.live2dResult
        }

        val modern = SetCalculatorEngine.calculateModern(setVal, valueVal)
        val internet = SetCalculatorEngine.calculateInternet(setVal)
        val session = if (isManual) state.manualSession else state.liveSession
        val date = if (isManual) state.manualDate else SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val noteText = if (isManual) {
            state.manualNote.ifEmpty { "Manual Entry / ကိုယ်တိုင်ထည့်သွင်းချက်" }
        } else {
            "API Live Data"
        }

        val record = SetRecord(
            date = date,
            timeSession = session,
            setIndex = setVal,
            setValue = valueVal,
            twodResult = twod,
            modernNumber = modern,
            internetNumber = internet,
            isManual = isManual,
            note = noteText
        )

        viewModelScope.launch {
            repository.insertRecord(record)
            _uiState.update {
                it.copy(
                    showAddDialog = false,
                    snackbarMessage = "မှတ်တမ်းကို အောင်မြင်စွာ သိမ်းဆည်းပြီးပါပြီ (Record Saved)"
                )
            }
        }
    }

    fun deleteRecord(record: SetRecord) {
        viewModelScope.launch {
            repository.deleteRecord(record)
            _uiState.update {
                it.copy(snackbarMessage = "မှတ်တမ်းကို ဖျက်ပြီးပါပြီ (Deleted)")
            }
        }
    }

    fun openBackupDialog() {
        val records = historyRecords.value
        val json = com.example.data.BackupRestoreHelper.exportToJson(records)
        _uiState.update {
            it.copy(
                showBackupDialog = true,
                backupJsonData = json
            )
        }
    }

    fun closeBackupDialog() {
        _uiState.update { it.copy(showBackupDialog = false) }
    }

    fun openRestoreDialog() {
        _uiState.update { it.copy(showRestoreDialog = true) }
    }

    fun closeRestoreDialog() {
        _uiState.update { it.copy(showRestoreDialog = false) }
    }

    fun restoreDataFromJson(jsonInput: String) {
        viewModelScope.launch {
            val restoredList = com.example.data.BackupRestoreHelper.importFromJson(jsonInput)
            if (restoredList.isNotEmpty()) {
                restoredList.forEach { record ->
                    repository.insertRecord(record)
                }
                _uiState.update {
                    it.copy(
                        showRestoreDialog = false,
                        snackbarMessage = "${restoredList.size} ခုသော မှတ်တမ်းများကို ဖုန်းထဲသို့ အောင်မြင်စွာ ပြန်လည် ထည့်သွင်းပြီးပါပြီ (Data Restored)"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        snackbarMessage = "JSON Backup ဖိုင် ပုံစံ မှားယွင်းနေပါသည် (Invalid Backup Data)"
                    )
                }
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private suspend fun seedSampleRecords() {
        val samples = listOf(
            // 2026-07-24
            SetRecord(date = "2026-07-24", timeSession = "4:30 PM", setIndex = "1644.39", setValue = "89284.96", twodResult = "94", modernNumber = "15", internetNumber = "18", twNumber = "94", note = "SET Live API"),
            SetRecord(date = "2026-07-24", timeSession = "2:00 PM", setIndex = "1644.39", setValue = "89284.96", twodResult = "94", modernNumber = "15", internetNumber = "18", twNumber = "94", note = "SET Early Market"),
            SetRecord(date = "2026-07-24", timeSession = "12:01 PM", setIndex = "1636.31", setValue = "51195.33", twodResult = "15", modernNumber = "83", internetNumber = "33", twNumber = "15", note = "SET Live API"),
            SetRecord(date = "2026-07-24", timeSession = "9:30 AM", setIndex = "1636.31", setValue = "51195.33", twodResult = "44", modernNumber = "98", internetNumber = "04", twNumber = "44", note = "SET Early Market"),

            // 2026-07-23
            SetRecord(date = "2026-07-23", timeSession = "4:30 PM", setIndex = "1641.03", setValue = "86809.37", twodResult = "39", modernNumber = "76", internetNumber = "46", twNumber = "39", note = "SET Live API"),
            SetRecord(date = "2026-07-23", timeSession = "2:00 PM", setIndex = "1641.03", setValue = "86809.37", twodResult = "39", modernNumber = "76", internetNumber = "46", twNumber = "39", note = "SET Early Market"),
            SetRecord(date = "2026-07-23", timeSession = "12:01 PM", setIndex = "1643.90", setValue = "46223.34", twodResult = "03", modernNumber = "93", internetNumber = "49", twNumber = "03", note = "SET Live API"),
            SetRecord(date = "2026-07-23", timeSession = "9:30 AM", setIndex = "1643.90", setValue = "46223.34", twodResult = "15", modernNumber = "90", internetNumber = "34", twNumber = "15", note = "SET Early Market"),

            // 2026-07-22
            SetRecord(date = "2026-07-22", timeSession = "4:30 PM", setIndex = "1639.34", setValue = "116521.27", twodResult = "41", modernNumber = "60", internetNumber = "07", twNumber = "41", note = "SET Live API"),
            SetRecord(date = "2026-07-22", timeSession = "2:00 PM", setIndex = "1639.34", setValue = "116521.27", twodResult = "41", modernNumber = "60", internetNumber = "07", twNumber = "41", note = "SET Early Market"),
            SetRecord(date = "2026-07-22", timeSession = "12:01 PM", setIndex = "1640.85", setValue = "65888.12", twodResult = "58", modernNumber = "02", internetNumber = "48", twNumber = "58", note = "SET Live API"),
            SetRecord(date = "2026-07-22", timeSession = "9:30 AM", setIndex = "1640.85", setValue = "65888.12", twodResult = "86", modernNumber = "04", internetNumber = "14", twNumber = "86", note = "SET Early Market"),

            // 2026-07-21
            SetRecord(date = "2026-07-21", timeSession = "4:30 PM", setIndex = "1652.97", setValue = "97960.99", twodResult = "70", modernNumber = "78", internetNumber = "86", twNumber = "70", note = "SET Live API"),
            SetRecord(date = "2026-07-21", timeSession = "2:00 PM", setIndex = "1652.97", setValue = "97960.99", twodResult = "70", modernNumber = "78", internetNumber = "86", twNumber = "70", note = "SET Early Market"),
            SetRecord(date = "2026-07-21", timeSession = "12:01 PM", setIndex = "1651.45", setValue = "53527.53", twodResult = "57", modernNumber = "83", internetNumber = "54", twNumber = "57", note = "SET Live API"),
            SetRecord(date = "2026-07-21", timeSession = "9:30 AM", setIndex = "1651.45", setValue = "53527.53", twodResult = "76", modernNumber = "80", internetNumber = "67", twNumber = "76", note = "SET Early Market"),

            // 2026-07-20
            SetRecord(date = "2026-07-20", timeSession = "4:30 PM", setIndex = "1646.00", setValue = "93400.46", twodResult = "00", modernNumber = "41", internetNumber = "50", twNumber = "00", note = "SET Live API"),
            SetRecord(date = "2026-07-20", timeSession = "2:00 PM", setIndex = "1646.00", setValue = "93400.46", twodResult = "00", modernNumber = "41", internetNumber = "50", twNumber = "00", note = "SET Early Market"),
            SetRecord(date = "2026-07-20", timeSession = "12:01 PM", setIndex = "1636.96", setValue = "48406.50", twodResult = "66", modernNumber = "90", internetNumber = "39", twNumber = "66", note = "SET Live API"),
            SetRecord(date = "2026-07-20", timeSession = "9:30 AM", setIndex = "1636.96", setValue = "48406.50", twodResult = "08", modernNumber = "61", internetNumber = "41", twNumber = "08", note = "SET Early Market"),

            // 2026-07-17
            SetRecord(date = "2026-07-17", timeSession = "4:30 PM", setIndex = "1639.04", setValue = "91803.80", twodResult = "43", modernNumber = "14", internetNumber = "13", twNumber = "43", note = "SET Live API"),
            SetRecord(date = "2026-07-17", timeSession = "2:00 PM", setIndex = "1639.04", setValue = "91803.80", twodResult = "43", modernNumber = "14", internetNumber = "13", twNumber = "43", note = "SET Early Market"),
            SetRecord(date = "2026-07-17", timeSession = "12:01 PM", setIndex = "1636.05", setValue = "54283.25", twodResult = "53", modernNumber = "05", internetNumber = "30", twNumber = "53", note = "SET Live API"),
            SetRecord(date = "2026-07-17", timeSession = "9:30 AM", setIndex = "1636.05", setValue = "54283.25", twodResult = "79", modernNumber = "08", internetNumber = "78", twNumber = "79", note = "SET Early Market"),

            // 2026-07-16
            SetRecord(date = "2026-07-16", timeSession = "4:30 PM", setIndex = "1635.29", setValue = "77417.92", twodResult = "97", modernNumber = "57", internetNumber = "72", twNumber = "97", note = "SET Live API"),
            SetRecord(date = "2026-07-16", timeSession = "2:00 PM", setIndex = "1635.29", setValue = "77417.92", twodResult = "97", modernNumber = "57", internetNumber = "72", twNumber = "97", note = "SET Early Market"),
            SetRecord(date = "2026-07-16", timeSession = "12:01 PM", setIndex = "1637.27", setValue = "43896.95", twodResult = "76", modernNumber = "95", internetNumber = "32", twNumber = "76", note = "SET Live API"),
            SetRecord(date = "2026-07-16", timeSession = "9:30 AM", setIndex = "1637.27", setValue = "43896.95", twodResult = "88", modernNumber = "92", internetNumber = "34", twNumber = "88", note = "SET Early Market"),

            // 2026-07-15
            SetRecord(date = "2026-07-15", timeSession = "4:30 PM", setIndex = "1630.21", setValue = "86236.86", twodResult = "16", modernNumber = "69", internetNumber = "39", twNumber = "16", note = "SET Live API"),
            SetRecord(date = "2026-07-15", timeSession = "2:00 PM", setIndex = "1630.21", setValue = "86236.86", twodResult = "16", modernNumber = "69", internetNumber = "39", twNumber = "16", note = "SET Early Market"),
            SetRecord(date = "2026-07-15", timeSession = "12:01 PM", setIndex = "1635.38", setValue = "49880.54", twodResult = "80", modernNumber = "64", internetNumber = "33", twNumber = "80", note = "SET Live API"),
            SetRecord(date = "2026-07-15", timeSession = "9:30 AM", setIndex = "1635.38", setValue = "49880.54", twodResult = "90", modernNumber = "98", internetNumber = "91", twNumber = "90", note = "SET Early Market"),

            // 2026-07-14
            SetRecord(date = "2026-07-14", timeSession = "4:30 PM", setIndex = "1626.03", setValue = "82003.75", twodResult = "33", modernNumber = "56", internetNumber = "61", twNumber = "33", note = "SET Live API"),
            SetRecord(date = "2026-07-14", timeSession = "2:00 PM", setIndex = "1626.03", setValue = "82003.75", twodResult = "33", modernNumber = "56", internetNumber = "61", twNumber = "33", note = "SET Early Market"),
            SetRecord(date = "2026-07-14", timeSession = "12:01 PM", setIndex = "1621.11", setValue = "43537.24", twodResult = "17", modernNumber = "24", internetNumber = "11", twNumber = "17", note = "SET Live API"),
            SetRecord(date = "2026-07-14", timeSession = "9:30 AM", setIndex = "1621.11", setValue = "43537.24", twodResult = "56", modernNumber = "29", internetNumber = "09", twNumber = "56", note = "SET Early Market"),

            // 2026-07-13
            SetRecord(date = "2026-07-13", timeSession = "4:30 PM", setIndex = "1627.90", setValue = "73692.88", twodResult = "02", modernNumber = "93", internetNumber = "37", twNumber = "02", note = "SET Live API"),
            SetRecord(date = "2026-07-13", timeSession = "2:00 PM", setIndex = "1627.90", setValue = "73692.88", twodResult = "02", modernNumber = "93", internetNumber = "37", twNumber = "02", note = "SET Early Market"),
            SetRecord(date = "2026-07-13", timeSession = "12:01 PM", setIndex = "1622.04", setValue = "43018.88", twodResult = "48", modernNumber = "08", internetNumber = "20", twNumber = "48", note = "SET Live API"),
            SetRecord(date = "2026-07-13", timeSession = "9:30 AM", setIndex = "1622.04", setValue = "43018.88", twodResult = "27", modernNumber = "96", internetNumber = "41", twNumber = "27", note = "SET Early Market"),

            // 2026-07-10
            SetRecord(date = "2026-07-10", timeSession = "4:30 PM", setIndex = "1621.55", setValue = "77145.34", twodResult = "55", modernNumber = "46", internetNumber = "34", twNumber = "55", note = "SET Live API"),
            SetRecord(date = "2026-07-10", timeSession = "2:00 PM", setIndex = "1621.55", setValue = "77145.34", twodResult = "55", modernNumber = "46", internetNumber = "34", twNumber = "55", note = "SET Early Market"),
            SetRecord(date = "2026-07-10", timeSession = "12:01 PM", setIndex = "1617.27", setValue = "40945.12", twodResult = "75", modernNumber = "32", internetNumber = "12", twNumber = "75", note = "SET Live API"),
            SetRecord(date = "2026-07-10", timeSession = "9:30 AM", setIndex = "1617.27", setValue = "40945.12", twodResult = "13", modernNumber = "69", internetNumber = "34", twNumber = "13", note = "SET Early Market"),

            // 2026-07-09
            SetRecord(date = "2026-07-09", timeSession = "4:30 PM", setIndex = "1608.30", setValue = "79975.90", twodResult = "05", modernNumber = "57", internetNumber = "67", twNumber = "05", note = "SET Live API"),
            SetRecord(date = "2026-07-09", timeSession = "2:00 PM", setIndex = "1608.30", setValue = "79975.90", twodResult = "05", modernNumber = "57", internetNumber = "67", twNumber = "05", note = "SET Early Market"),
            SetRecord(date = "2026-07-09", timeSession = "12:01 PM", setIndex = "1599.96", setValue = "41486.26", twodResult = "66", modernNumber = "96", internetNumber = "99", twNumber = "66", note = "SET Live API"),
            SetRecord(date = "2026-07-09", timeSession = "9:30 AM", setIndex = "1599.96", setValue = "41486.26", twodResult = "13", modernNumber = "89", internetNumber = "38", twNumber = "13", note = "SET Early Market")
        )
        samples.forEach { repository.insertRecord(it) }
    }
}
