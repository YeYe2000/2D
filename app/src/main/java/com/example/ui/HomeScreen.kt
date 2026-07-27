package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.SetCalculatorEngine

@Composable
fun HomeScreen(
    uiState: Set2DUiState,
    viewModel: Set2DViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // API Status & Simulation Banner
        ApiStatusCard(
            uiState = uiState,
            onRefresh = { viewModel.fetchLiveApiData() },
            onToggleSimulation = { viewModel.toggleApiFailureSimulation() }
        )

        // Primary Result Display Badge Card
        ResultHeroCard(uiState = uiState)

        // Mode Selector: Live API vs Manual Entry
        ModeToggleSection(
            isManual = uiState.isManualMode,
            onToggleManual = { viewModel.toggleManualMode(it) }
        )

        // Manual Entry Form Card (When Manual Mode is active or API fails)
        AnimatedVisibility(visible = uiState.isManualMode || uiState.apiError != null) {
            ManualInputCard(
                uiState = uiState,
                viewModel = viewModel
            )
        }

        // Today's Predictions Quick Section Card
        HomePredictionsQuickCard(
            uiState = uiState,
            onViewAll = { viewModel.selectTab(1) }
        )

        // Quick Save Button
        Button(
            onClick = { viewModel.saveCurrentRecord() },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("save_record_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(imageVector = Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "မှတ်တမ်းသို့ သိမ်းဆည်းမည် (Save Record)",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ApiStatusCard(
    uiState: Set2DUiState,
    onRefresh: () -> Unit,
    onToggleSimulation: () -> Unit
) {
    val isError = uiState.apiError != null

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isError) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isError) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.secondary
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isError) Icons.Default.WifiOff else Icons.Default.Wifi,
                        contentDescription = null,
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = if (isError) "API Data မရရှိပါ (Offline)" else "Live API ချိတ်ဆက်ထားသည်",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isError) "Manual Mode ဖြင့် ထည့်သွင်းပါ" else "Stock Market Live Index",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (uiState.isApiLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("refresh_api_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh API"
                        )
                    }
                }
            }
        }

        // API Test Simulation Toggle Footer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "API ပျက်ကွက်မှု စမ်းသပ်ရန် (Simulate API Failure)",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Switch(
                checked = uiState.isSimulatingApiFailure,
                onCheckedChange = { onToggleSimulation() },
                modifier = Modifier.testTag("simulate_api_failure_switch"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.error
                )
            )
        }
    }
}

@Composable
fun ResultHeroCard(uiState: Set2DUiState) {
    val isManual = uiState.isManualMode || uiState.apiError != null
    val setVal = if (isManual) uiState.manualSetIndex else uiState.liveSetIndex
    val valueVal = if (isManual) uiState.manualSetValue else uiState.liveSetValue
    val result2D = if (isManual) {
        uiState.manual2dResult.ifEmpty { SetCalculatorEngine.calculate2D(setVal) }
    } else {
        uiState.live2dResult
    }

    val modern = SetCalculatorEngine.calculateModern(setVal, valueVal)
    val session = if (isManual) uiState.manualSession else uiState.liveSession

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.surface
        )
    )

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .background(gradientBrush)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Session & Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = session,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isManual) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.secondaryContainer
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isManual) Icons.Default.Edit else Icons.Default.Wifi,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (isManual) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isManual) "Manual (ကိုယ်တိုင်)" else "API (တိုက်ရိုက်)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isManual) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main 2D Display Box
            Text(
                text = "ထွက်ဂဏန်း (2D Result)",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(32.dp)
                    )
                    .padding(horizontal = 36.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = result2D,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 4.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // SET & Value Breakdown Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "SET Index", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = setVal, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Value", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = valueVal, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Modern", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = modern, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ModeToggleSection(
    isManual: Boolean,
    onToggleManual: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Manual Mode (ကိုယ်တိုင် ရေးထည့်ရန်)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "API Data မရပါက Set / Value ကို ကိုယ်တိုင်ပြင်ဆင်နိုင်သည်",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(
                checked = isManual,
                onCheckedChange = onToggleManual,
                modifier = Modifier.testTag("manual_mode_switch")
            )
        }
    }
}

@Composable
fun ManualInputCard(
    uiState: Set2DUiState,
    viewModel: Set2DViewModel
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Set / Value ကိုယ်တိုင် ပြင်ဆင်ရေးထည့်ရန် (Manual Input)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            // Session Selector Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val sessions = listOf("12:01 PM", "4:30 PM")
                sessions.forEach { session ->
                    val isSelected = uiState.manualSession.contains(session)
                    OutlinedButton(
                        onClick = { viewModel.updateManualSession(session) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("session_${session.replace(":", "_").replace(" ", "_")}"),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        )
                    ) {
                        Text(text = session, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }

            // SET Index Input Field
            OutlinedTextField(
                value = uiState.manualSetIndex,
                onValueChange = { viewModel.updateManualSetIndex(it) },
                label = { Text("SET Index (ဥပမာ - 1384.52)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_set_index_input"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )

            // SET Value Input Field
            OutlinedTextField(
                value = uiState.manualSetValue,
                onValueChange = { viewModel.updateManualSetValue(it) },
                label = { Text("Value (ဥပမာ - 52381.18)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_set_value_input"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp)
            )

            // 2D Result Direct Override Input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.manual2dResult,
                    onValueChange = { viewModel.updateManual2DResult(it, isManualOverride = true) },
                    label = { Text("ထွက်ဂဏန်း 2D Override (ဥပမာ - 42)") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("manual_2d_result_input"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp)
                )

                IconButton(
                    onClick = {
                        val auto = SetCalculatorEngine.calculate2D(uiState.manualSetIndex)
                        viewModel.updateManual2DResult(auto, isManualOverride = false)
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .testTag("auto_recalculate_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Auto Calculate",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // Note / Remark Input Field
            OutlinedTextField(
                value = uiState.manualNote,
                onValueChange = { viewModel.updateManualNote(it) },
                label = { Text("မှတ်ချက် (Note/Remark)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_note_input"),
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
fun HomePredictionsQuickCard(
    uiState: Set2DUiState,
    onViewAll: () -> Unit
) {
    val morningTips = uiState.pmCombinations.take(3).joinToString(", ").ifEmpty { "94, 95, 93" }
    val eveningTips = uiState.eveCombinations.take(3).joinToString(", ").ifEmpty { "39, 40, 38" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ဒီနေ့ ခန့်မှန်းချက်များ (Today's 2D Tips)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                OutlinedButton(
                    onClick = onViewAll,
                    modifier = Modifier.testTag("home_view_all_predictions_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "အားလုံးကြည့်ရန်", fontSize = 12.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("မနက်ခန့်မှန်း (12:01)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(morningTips, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ညနေခန့်မှန်း (4:30)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(eveningTips, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

