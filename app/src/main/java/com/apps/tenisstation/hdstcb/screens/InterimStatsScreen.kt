package com.apps.tenisstation.hdstcb.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apps.tenisstation.hdstcb.viewmodel.TennisViewModel
import kotlinx.coroutines.delay

@Composable
fun InterimStatsScreen(
    viewModel: TennisViewModel,
    onContinue: () -> Unit
) {
    val match by viewModel.currentMatch.collectAsState()
    val stats = remember { viewModel.generateSetStats() }
    var isButtonEnabled by remember { mutableStateOf(false) }
    var isNavigating by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        viewModel.finishSet()
        delay(2000)
        isButtonEnabled = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Set Statistics",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(24.dp))

            match?.let { currentMatch ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = currentMatch.player1.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Stats",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1.2f)
                    )
                    Text(
                        text = currentMatch.player2.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.weight(1f)
                    )
                }

                StatsRow("Aces", stats.first.aces.toString(), stats.second.aces.toString())
                StatsRow("Double Faults", stats.first.doubleFaults.toString(), stats.second.doubleFaults.toString())
                StatsRow("1st Serve %", "${stats.first.firstServePercentage}%", "${stats.second.firstServePercentage}%")
                StatsRow("Winners", stats.first.winnersCount.toString(), stats.second.winnersCount.toString())
                StatsRow("Unforced Errors", stats.first.unforcedErrors.toString(), stats.second.unforcedErrors.toString())
                StatsRow("Break Points", "${stats.first.breakPointsWon}/${stats.first.breakPointsTotal}", "${stats.second.breakPointsWon}/${stats.second.breakPointsTotal}")
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (isButtonEnabled && !isNavigating) {
                        isNavigating = true
                        isButtonEnabled = false
                        onContinue()
                    }
                },
                enabled = isButtonEnabled && !isNavigating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50),
                    disabledContainerColor = Color(0xFF757575)
                )
            ) {
                Text(
                    text = "Continue",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isButtonEnabled && !isNavigating) Color.White else Color(0xFFBDBDBD)
                )
            }
        }
    }
}

@Composable
fun StatsRow(label: String, player1Value: String, player2Value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = player1Value,
            fontSize = 18.sp,
            color = Color.White,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = label,
            fontSize = 17.sp,
            color = Color(0xFFFFEB3B),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1.2f)
        )
        Text(
            text = player2Value,
            fontSize = 18.sp,
            color = Color.White,
            textAlign = TextAlign.Start,
            modifier = Modifier.weight(1f)
        )
    }
}

