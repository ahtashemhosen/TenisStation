package com.apps.tenisstation.hdstcb.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apps.tenisstation.hdstcb.data.TournamentType

@Composable
fun MatchSetupScreen(
    onStartSimulation: (String, String, TournamentType) -> Unit,
    onBack: () -> Unit
) {
    var player1Name by remember { mutableStateOf("") }
    var player2Name by remember { mutableStateOf("") }
    var selectedTournament by remember { mutableStateOf<TournamentType?>(null) }
    var expandedTournament by remember { mutableStateOf(false) }
    var isStarting by remember { mutableStateOf(false) }
    
    val areNamesIdentical = player1Name.trim().isNotEmpty() && 
                           player1Name.trim().equals(player2Name.trim(), ignoreCase = true)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Match Setup",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = player1Name,
                onValueChange = { player1Name = it },
                label = { Text("Player 1 Name") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = Color.White,
                    unfocusedLabelColor = Color.Gray
                )
            )

            OutlinedTextField(
                value = player2Name,
                onValueChange = { player2Name = it },
                label = { Text("Player 2 Name") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = Color.White,
                    unfocusedLabelColor = Color.Gray
                )
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF424242), RoundedCornerShape(4.dp))
                        .clickable { expandedTournament = !expandedTournament }
                        .padding(16.dp)
                ) {
                    Text(
                        text = selectedTournament?.displayName ?: "Select Tournament Type",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }

                DropdownMenu(
                    expanded = expandedTournament,
                    onDismissRequest = { expandedTournament = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TournamentType.entries.forEach { tournament ->
                        DropdownMenuItem(
                            text = { Text(tournament.displayName) },
                            onClick = {
                                selectedTournament = tournament
                                expandedTournament = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            if (areNamesIdentical) {
                Text(
                    text = "⚠️ Player names must be different",
                    color = Color(0xFFFF6B6B),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = {
                    if (player1Name.isNotEmpty() && player2Name.isNotEmpty() && 
                        selectedTournament != null && !areNamesIdentical && !isStarting) {
                        isStarting = true
                        onStartSimulation(player1Name, player2Name, selectedTournament!!)
                    }
                },
                enabled = player1Name.isNotEmpty() && player2Name.isNotEmpty() && 
                         selectedTournament != null && !areNamesIdentical && !isStarting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50),
                    disabledContainerColor = Color(0xFF757575)
                )
            ) {
                Text(
                    text = "Start Simulation",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF757575)
                )
            ) {
                Text(
                    text = "Back",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

