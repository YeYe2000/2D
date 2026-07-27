package com.example.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.SetRecord

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: Set2DViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val historyRecords by viewModel.historyRecords.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    // Show snackbar when ViewModel emits a message
    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "SET & 2D Manual Calc",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.fetchLiveApiData() },
                        modifier = Modifier.testTag("appbar_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Live API"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.testTag("bottom_navigation_bar")
            ) {
                val navItems = listOf(
                    Triple(0, "ပင်မ/တွက်ချက်", Icons.Default.Calculate),
                    Triple(1, "ခန့်မှန်းချက်", Icons.Default.Psychology),
                    Triple(2, "မှတ်တမ်း", Icons.Default.History),
                    Triple(3, "တွက်နည်းများ", Icons.Default.Functions),
                    Triple(4, "စမ်းသပ်ရန်", Icons.Default.AutoAwesome)
                )

                navItems.forEach { (index, label, icon) ->
                    val isSelected = uiState.selectedTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.selectTab(index) },
                        icon = { Icon(imageVector = icon, contentDescription = label) },
                        label = { Text(text = label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_tab_$index")
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (uiState.selectedTab) {
            0 -> HomeScreen(
                uiState = uiState,
                viewModel = viewModel,
                modifier = contentModifier
            )
            1 -> PredictionsScreen(
                uiState = uiState,
                modifier = contentModifier
            )
            2 -> HistoryScreen(
                records = historyRecords,
                viewModel = viewModel,
                modifier = contentModifier
            )
            3 -> FormulasScreen(
                modifier = contentModifier
            )
            4 -> SandboxVerificationScreen(
                modifier = contentModifier
            )
        }

        // Backup Dialog
        if (uiState.showBackupDialog) {
            BackupDialog(
                jsonData = uiState.backupJsonData,
                onDismiss = { viewModel.closeBackupDialog() }
            )
        }

        // Restore Dialog
        if (uiState.showRestoreDialog) {
            RestoreDialog(
                onDismiss = { viewModel.closeRestoreDialog() },
                onRestore = { jsonInput -> viewModel.restoreDataFromJson(jsonInput) }
            )
        }
    }
}
