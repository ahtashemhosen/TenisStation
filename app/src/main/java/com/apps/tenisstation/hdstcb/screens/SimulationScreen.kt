package com.apps.tenisstation.hdstcb.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apps.tenisstation.hdstcb.R
import com.apps.tenisstation.hdstcb.viewmodel.TennisViewModel
import kotlinx.coroutines.delay

@Composable
fun SimulationScreen(
    viewModel: TennisViewModel,
    onSetFinished: () -> Unit,
    onMatchFinished: () -> Unit
) {
    val match by viewModel.currentMatch.collectAsState()
    var ballOffsetDp by remember { mutableStateOf(0f) }
    var isBallVisible by remember { mutableStateOf(false) }
    val currentSetNumber = match?.currentSet ?: 0
    var gameCounter by remember(currentSetNumber) { mutableStateOf(0) }

    val animatedBallOffset by animateFloatAsState(
        targetValue = ballOffsetDp,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "ball_movement"
    )

    LaunchedEffect(gameCounter) {
        val currentMatch = viewModel.currentMatch.value
        if (currentMatch == null) return@LaunchedEffect
        
        val currentSet = currentMatch.sets.getOrNull(currentMatch.currentSet)
        if (currentSet == null) return@LaunchedEffect
        
        if (currentSet.player1Games >= 6 || currentSet.player2Games >= 6) {
            if (kotlin.math.abs(currentSet.player1Games - currentSet.player2Games) >= 2) {
                if (viewModel.isMatchFinished()) {
                    onMatchFinished()
                } else {
                    onSetFinished()
                }
                return@LaunchedEffect
            }
        }
        
        delay(800)
        
        val setFinished = viewModel.simulateGame()
        val winner = viewModel.getLastGameWinner()
        
        isBallVisible = true
        ballOffsetDp = 0f
        delay(200)
        
        ballOffsetDp = if (winner == 1) 250f else -250f
        delay(1000)
        
        isBallVisible = false
        ballOffsetDp = 0f

        if (setFinished) {
            delay(300)
            if (viewModel.isMatchFinished()) {
                onMatchFinished()
            } else {
                onSetFinished()
            }
        } else {
            delay(300)
            gameCounter++
        }
    }

    match?.let { currentMatch ->
        val currentSet = currentMatch.sets[currentMatch.currentSet]
        
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = R.drawable.stadium),
                contentDescription = "Tennis Court",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.45f)
                        .background(Color(0x66000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = currentMatch.player1.name,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = currentSet.player1Games.toString(),
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.1f)
                        .background(Color(0x88000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Set ${currentMatch.currentSet + 1}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Game ${currentMatch.currentGame}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.45f)
                        .background(Color(0x66000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = currentSet.player2Games.toString(),
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = currentMatch.player2.name,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            if (isBallVisible) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .wrapContentSize(Alignment.Center)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ball),
                        contentDescription = "Tennis Ball",
                        modifier = Modifier
                            .size(60.dp)
                            .offset(y = animatedBallOffset.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(16.dp)
            ) {
                currentMatch.sets.forEachIndexed { index, set ->
                    if (index <= currentMatch.currentSet) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = "Set ${index + 1}:",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${set.player1Games}-${set.player2Games}",
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

