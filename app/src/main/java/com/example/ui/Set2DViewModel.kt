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
    val liveSetIndex: String = "1384.52",
    val liveSetValue: String = "52381.18",
    val live2dResult: String = "42",
    val liveSession: String = "12:01 PM (မနက်)",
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

        // Seed sample records if empty
        viewModelScope.launch {
            repository.allRecords.collect { list ->
                if (list.isEmpty()) {
                    seedSampleRecords()
                }
            }
        }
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
            SetRecord(
                date = "2026-07-25",
                timeSession = "12:01 PM",
                setIndex = "1382.41",
                setValue = "42109.15",
                twodResult = "21",
                modernNumber = "85",
                internetNumber = "84",
                isManual = false,
                note = "API Data"
            ),
            SetRecord(
                date = "2026-07-25",
                timeSession = "4:30 PM",
                setIndex = "1386.93",
                setValue = "48920.12",
                twodResult = "63",
                modernNumber = "72",
                internetNumber = "89",
                isManual = true,
                note = "API Offline - Manual Entry / ကိုယ်တိုင်ရေးထည့်"
            ),
            SetRecord(
                date = "2026-07-24",
                timeSession = "12:01 PM",
                setIndex = "1379.18",
                setValue = "41052.88",
                twodResult = "98",
                modernNumber = "18",
                internetNumber = "71",
                isManual = false,
                note = "API Data"
            )
        )
        samples.forEach { repository.insertRecord(it) }
    }
}
