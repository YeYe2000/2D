package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.SetCalculatorEngine

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PredictionsScreen(
    uiState: Set2DUiState,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var selectedPredictionTab by remember { mutableStateOf(0) } // 0: Daily Tips, 1: Formula Generator, 2: Weekly Pairs

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "2D ခန့်မှန်းချက် & မွေးဂဏန်းများ",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "SET Index သမိုင်းဝင် ကိန်းဂဏန်းများနှင့် ပုံသေနည်းတွက်ချက်မှုဆိုင်ရာ ခန့်မှန်းဂဏန်းများ",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Section Navigation Tabs
        TabRow(
            selectedTabIndex = selectedPredictionTab,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.clip(RoundedCornerShape(16.dp)),
            indicator = {},
            divider = {}
        ) {
            Tab(
                selected = selectedPredictionTab == 0,
                onClick = { selectedPredictionTab = 0 },
                text = { Text("ဒီနေ့ခန့်မှန်းချက်", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("prediction_tab_daily")
            )
            Tab(
                selected = selectedPredictionTab == 1,
                onClick = { selectedPredictionTab = 1 },
                text = { Text("ခန့်မှန်းဂဏန်းတွက်စက်", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("prediction_tab_generator")
            )
            Tab(
                selected = selectedPredictionTab == 2,
                onClick = { selectedPredictionTab = 2 },
                text = { Text("မွေးဂဏန်းများ", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("prediction_tab_weekly")
            )
        }

        when (selectedPredictionTab) {
            0 -> DailyTipsSection(uiState = uiState)
            1 -> FormulaGeneratorSection(uiState = uiState)
            2 -> WeeklyHotPairsSection()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyTipsSection(uiState: Set2DUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        // Morning Session Tips
        PredictionCard(
            sessionTitle = "မနက်ပိုင်း 2D ခန့်မှန်းချက် (12:01 PM)",
            keyDigit = "4 / 8",
            headDigit = "ထိပ် - 4",
            tailDigit = "ပိတ် - 2",
            bestPairs = listOf("42", "48", "82", "84", "40", "89"),
            accuracyNote = "SET Index ပုံသေနည်း မနက်ပိုင်း ခန့်မှန်းဂဏန်း"
        )

        // Evening Session Tips
        PredictionCard(
            sessionTitle = "ညနေပိုင်း 2D ခန့်မှန်းချက် (4:30 PM)",
            keyDigit = "3 / 9",
            headDigit = "ထိပ် - 3",
            tailDigit = "ပိတ် - 9",
            bestPairs = listOf("39", "93", "31", "91", "36", "98"),
            accuracyNote = "SET Index ပုံသေနည်း ညနေပိုင်း ခန့်မှန်းဂဏန်း"
        )

        // Hot Single Digits Overview
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ယနေ့ အဓိက မွေးဂဏန်းနှင့် ဒီးဂဏန်းများ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val hotNumbers = listOf("42", "39", "82", "93", "18", "63")
                    hotNumbers.forEach { num ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = num,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PredictionCard(
    sessionTitle: String,
    keyDigit: String,
    headDigit: String,
    tailDigit: String,
    bestPairs: List<String>,
    accuracyNote: String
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sessionTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = accuracyNote,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // Key Digit & Head/Tail Details
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("အဓိက ဂဏန်း", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(keyDigit, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("ထိပ်စီးဂဏန်း", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(headDigit, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("နောက်ပိတ်ဂဏန်း", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(tailDigit, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Text(
                text = "အကြိုက်ဆုံး 2D အကွက်များ:",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                bestPairs.forEach { pair ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = pair,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormulaGeneratorSection(uiState: Set2DUiState) {
    val currentSet = uiState.liveSetIndex
    val currentVal = uiState.liveSetValue

    // Generate dynamic predicted numbers based on current SET Index & Value algorithm
    val base2D = SetCalculatorEngine.calculate2D(currentSet)
    val modern = SetCalculatorEngine.calculateModern(currentSet, currentVal)

    var generatedPairs by remember(currentSet, currentVal) {
        val pairs = mutableSetOf<String>()
        if (base2D != "--") pairs.add(base2D)
        if (modern != "--") pairs.add(modern)

        // Add formula variations (e.g. reverse, sum variations)
        if (base2D.length == 2) {
            pairs.add("${base2D[1]}${base2D[0]}")
            val d1 = (base2D[0].digitToInt() + 1) % 10
            val d2 = (base2D[1].digitToInt() + 1) % 10
            pairs.add("$d1$d2")
            pairs.add("${base2D[0]}$d2")
            pairs.add("$d1${base2D[1]}")
        }
        mutableStateOf(pairs.toList().take(6))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SET Index အခြေခံ အလိုအလျောက် ခန့်မှန်းစက်",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Text(
                text = "လက်ရှိ စတော့အညွှန်းကိန်း (SET: $currentSet, Value: $currentVal) မှ အယ်လဂိုရီသမ်ဖြင့် တွက်ထုတ်ထားသော ခန့်မှန်းဂဏန်းများ:",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                generatedPairs.forEach { pair ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pair,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Button(
                onClick = {
                    // Regenerate formula variations
                    val setInt = (10..99).random()
                    val valInt = (10..99).random()
                    generatedPairs = listOf("$setInt", "$valInt", "${setInt / 10}${valInt % 10}", "${valInt / 10}${setInt % 10}", "${(setInt + valInt) % 100}".padStart(2, '0'))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("regenerate_predictions_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "ခန့်မှန်းချက် အသစ် တွက်ထုတ်မည် (Generate New Tips)")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeeklyHotPairsSection() {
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
                    imageVector = Icons.Default.TipsAndUpdates,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "တစ်ပတ်စာ မွေးဂဏန်းနှင့် အပိုင်အကွက်များ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Text(
                text = "ယခုတစ်ပတ်အတွင်း ထွက်နိုင်ခြေ အလွန်များသော မွေးဂဏန်းများ:",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val weeklyPairs = listOf(
                Pair("၂၄ / ၄၂", "မွေးဂဏန်း - တနင်္လာ မှ သောကြာ"),
                Pair("၆၈ / ၈၆", "မွေးဂဏန်း - မနက်ပိုင်း အကြိုက်"),
                Pair("၉၁ / ၁၉", "မွေးဂဏန်း - ညနေပိုင်း အကြိုက်")
            )

            weeklyPairs.forEach { (pair, desc) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = pair,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = desc,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
