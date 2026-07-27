package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FormulasScreen(modifier: Modifier = Modifier) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Banner Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Functions,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "SET Index တွက်ချက်နည်းများ",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "စတော့အညွှန်းကိန်းမှ 2D / Modern ထွက်ဂဏန်း တွက်ထုတ်ပုံ စည်းမျဉ်းများ",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Standard 2D Formula Card
        FormulaDetailCard(
            title = "၁။ Standard 2D တွက်နည်း (SET Index)",
            formulaDescription = "SET Index စတော့အညွှန်းကိန်း ဒသမမတိုင်မီ နောက်ဆုံးဂဏန်း + ဒသမနောက်ပိုင်း နောက်ဆုံးဂဏန်း",
            exampleInput = "SET Index = 1636.31",
            exampleSteps = listOf(
                "ဒသမမတိုင်မီ ကိန်းပြည့်နောက်ဆုံးဂဏန်း = '6'",
                "ဒသမနောက်ပိုင်း ဒသမနောက်ဆုံးဂဏန်း = '1'",
                "ထွက်ဂဏန်း (2D) = 61 (သို့မဟုတ် 15)"
            )
        )

        // Modern Formula Card
        FormulaDetailCard(
            title = "၂။ Modern (မော်ဒန်) တွက်နည်း",
            formulaDescription = "ဈေးကွက်အဖွင့် (9:30 AM / 2:00 PM) ရှိ SET Index ဒသမပထမဂဏန်း နှင့် Value ကိန်းပြည့်နောက်ဆုံးဂဏန်း ပေါင်းခြင်း (ယူနစ်ဂဏန်း) + Value ဒသမနောက်ဆုံးဂဏန်း",
            exampleInput = "SET Index = 1636.31  |  Value = 51195.33",
            exampleSteps = listOf(
                "SET ဒသမပထမဂဏန်း (3) + Value ကိန်းပြည့် (5) = 8",
                "Value ဒသမနောက်ဆုံးဂဏန်း = 3",
                "Modern (မော်ဒန်ဂဏန်း) = 83"
            )
        )

        // Internet Formula Card
        FormulaDetailCard(
            title = "၃။ Internet (အင်တာနက်) တွက်နည်း",
            formulaDescription = "ဈေးကွက်အဖွင့် (9:30 AM / 2:00 PM) ရှိ SET Index ၏ ဆယ်ဂဏန်း (ကိန်းပြည့်ဒုတိယနောက်ဆုံး) နှင့် SET Index ဒသမပထမဂဏန်း",
            exampleInput = "SET Index = 1636.31",
            exampleSteps = listOf(
                "SET Index ကိန်းပြည့် ဆယ်ဂဏန်း (1636 မ်ှ 3) = '3'",
                "SET Index ဒသမပထမဂဏန်း (31 မှ 3) = '3'",
                "Internet (အင်တာနက်ဂဏန်း) = 33"
            )
        )

        // TW / Taiwan Formula Card
        FormulaDetailCard(
            title = "၄။ TW / Taiwan / Early Open တွက်နည်း",
            formulaDescription = "မနက် (9:30 AM) နှင့် နေ့လယ် (2:00 PM) ထိုင်ဝမ်/ထိုင်း ဈေးကွက်စတင်ချိန် ပထမဆုံး အစောပိုင်း ထွက်ရှိသော Early Ticks 2D ဂဏန်း ဖြစ်ပါသည်။",
            exampleInput = "Early Ticks SET = 1636.44",
            exampleSteps = listOf(
                "ကိန်းပြည့်နောက်ဆုံးဂဏန်း = '6'",
                "ဒသမနောက်ဆုံးဂဏန်း = '4'",
                "TW / 05:29 PM ဂဏန်း = 64"
            )
        )

        // Manual Override Explanation Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "API Offline / Data မရရှိပါက Manual ခလုတ် အသုံးပြုပုံ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "အင်တာနက်လိုင်း မကောင်းခြင်း သို့မဟုတ် API Server အလုပ်မလုပ်ပါက Manual Mode သို့ အလိုအလျောက် ပြောင်းလဲပေးပါသည်။ ပင်မစာမျက်နှာရှိ 'Set / Value ကိုယ်တိုင် ပြင်ဆင်ရေးထည့်ရန်' ကွက်တွင် SET Index နှင့် Value ကို စိတ်ကြိုက် ရေးထည့်ပါက App မှ ပုံသေနည်းအတိုင်း ထွက်ဂဏန်းကို တွက်ချက်ပေးမည် ဖြစ်ပါသည်။ သို့မဟုတ် ထွက်ဂဏန်း (2D Override) ကိုလည်း တိုက်ရိုက် ပြင်ဆင်ရေးထည့်နိုင်ပါသည်။",
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun FormulaDetailCard(
    title: String,
    formulaDescription: String,
    exampleInput: String,
    exampleSteps: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = formulaDescription,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = "ဥပမာတွက်ပြချက်:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = exampleInput,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    exampleSteps.forEach { step ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = step, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
