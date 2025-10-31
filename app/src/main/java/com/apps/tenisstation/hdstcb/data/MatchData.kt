package com.apps.tenisstation.hdstcb.data

import kotlinx.serialization.Serializable

@Serializable
data class SetScore(
    var player1Games: Int = 0,
    var player2Games: Int = 0
)

@Serializable
data class MatchResult(
    val player1Name: String,
    val player2Name: String,
    val sets: List<SetScore>,
    val tournamentType: String,
    val winner: String
)

data class MatchStats(
    val aces: Int,
    val doubleFaults: Int,
    val firstServePercentage: Int,
    val winnersCount: Int,
    val unforcedErrors: Int,
    val breakPointsWon: Int,
    val breakPointsTotal: Int
)

data class CurrentMatch(
    val player1: Player,
    val player2: Player,
    val tournamentType: TournamentType,
    val sets: MutableList<SetScore> = mutableListOf(SetScore()),
    var currentSet: Int = 0,
    var currentGame: Int = 0,
    var player1Stats: MatchStats = MatchStats(0, 0, 0, 0, 0, 0, 0),
    var player2Stats: MatchStats = MatchStats(0, 0, 0, 0, 0, 0, 0)
)

