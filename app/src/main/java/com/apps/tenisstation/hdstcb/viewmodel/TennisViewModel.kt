package com.apps.tenisstation.hdstcb.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apps.tenisstation.hdstcb.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class TennisViewModel(private val repository: TennisRepository) : ViewModel() {
    
    private val _currentMatch = MutableStateFlow<CurrentMatch?>(null)
    val currentMatch: StateFlow<CurrentMatch?> = _currentMatch.asStateFlow()
    
    private val _players = MutableStateFlow<List<Player>>(emptyList())
    val players: StateFlow<List<Player>> = _players.asStateFlow()
    
    private val _matchResults = MutableStateFlow<List<MatchResult>>(emptyList())
    val matchResults: StateFlow<List<MatchResult>> = _matchResults.asStateFlow()
    
    init {
        viewModelScope.launch {
            repository.getPlayers().collect { playersList ->
                _players.value = playersList.sortedByDescending { it.totalPoints }
            }
        }
        viewModelScope.launch {
            repository.getMatchResults().collect { results ->
                _matchResults.value = results
            }
        }
    }
    
    fun startMatch(player1Name: String, player2Name: String, tournamentType: TournamentType) {
        val player1 = _players.value.find { it.name == player1Name } ?: Player(player1Name)
        val player2 = _players.value.find { it.name == player2Name } ?: Player(player2Name)
        _currentMatch.value = CurrentMatch(player1, player2, tournamentType)
    }
    
    private var lastGameWinner: Int = 0
    
    fun simulateGame(): Boolean {
        val match = _currentMatch.value ?: return false
        val currentSetIndex = match.currentSet
        
        if (currentSetIndex >= 5) return true
        
        val currentSet = match.sets[currentSetIndex]
        val winner = if (Random.nextBoolean()) 1 else 2
        lastGameWinner = winner
        
        if (winner == 1) {
            currentSet.player1Games++
        } else {
            currentSet.player2Games++
        }
        
        match.currentGame++
        
        if (currentSet.player1Games >= 6 || currentSet.player2Games >= 6) {
            if (kotlin.math.abs(currentSet.player1Games - currentSet.player2Games) >= 2) {
                return true
            }
        }
        
        _currentMatch.value = match.copy()
        return false
    }
    
    fun getLastGameWinner(): Int = lastGameWinner
    
    fun finishSet() {
        val match = _currentMatch.value ?: return
        match.currentSet++
        
        var player1Sets = 0
        var player2Sets = 0
        match.sets.forEach { set ->
            if (set.player1Games > set.player2Games) player1Sets++
            else if (set.player2Games > set.player1Games) player2Sets++
        }
        
        if (player1Sets < 3 && player2Sets < 3 && match.currentSet < 5) {
            match.sets.add(SetScore())
        }
        _currentMatch.value = match.copy()
    }
    
    fun isMatchFinished(): Boolean {
        val match = _currentMatch.value ?: return false
        var player1Sets = 0
        var player2Sets = 0
        
        match.sets.forEach { set ->
            if (set.player1Games > set.player2Games) player1Sets++
            else if (set.player2Games > set.player1Games) player2Sets++
        }
        
        return player1Sets >= 3 || player2Sets >= 3
    }
    
    fun generateSetStats(): Pair<MatchStats, MatchStats> {
        val baseAces = Random.nextInt(3, 6)
        val baseDoubleFaults = Random.nextInt(1, 3)
        val baseFirstServe = Random.nextInt(65, 75)
        val baseWinners = Random.nextInt(8, 12)
        val baseErrors = Random.nextInt(6, 9)
        val baseBreakPoints = Random.nextInt(2, 4)
        
        val player1Stats = MatchStats(
            aces = baseAces + Random.nextInt(-1, 2),
            doubleFaults = baseDoubleFaults + Random.nextInt(-1, 2).coerceAtLeast(0),
            firstServePercentage = baseFirstServe + Random.nextInt(-5, 6),
            winnersCount = baseWinners + Random.nextInt(-2, 3),
            unforcedErrors = baseErrors + Random.nextInt(-2, 3),
            breakPointsWon = baseBreakPoints - Random.nextInt(0, 2),
            breakPointsTotal = baseBreakPoints + Random.nextInt(0, 2)
        )
        
        val player2Stats = MatchStats(
            aces = baseAces + Random.nextInt(-1, 2),
            doubleFaults = baseDoubleFaults + Random.nextInt(-1, 2).coerceAtLeast(0),
            firstServePercentage = baseFirstServe + Random.nextInt(-5, 6),
            winnersCount = baseWinners + Random.nextInt(-2, 3),
            unforcedErrors = baseErrors + Random.nextInt(-2, 3),
            breakPointsWon = baseBreakPoints - Random.nextInt(0, 2),
            breakPointsTotal = baseBreakPoints + Random.nextInt(0, 2)
        )
        
        return Pair(player1Stats, player2Stats)
    }
    
    fun getMatchWinner(): String {
        val match = _currentMatch.value ?: return ""
        var player1Sets = 0
        var player2Sets = 0
        
        match.sets.forEach { set ->
            if (set.player1Games > set.player2Games) player1Sets++
            else if (set.player2Games > set.player1Games) player2Sets++
        }
        
        return if (player1Sets > player2Sets) match.player1.name else match.player2.name
    }
    
    fun saveMatchResult() {
        val match = _currentMatch.value ?: return
        val winner = getMatchWinner()
        
        viewModelScope.launch {
            val matchResult = MatchResult(
                player1Name = match.player1.name,
                player2Name = match.player2.name,
                sets = match.sets.toList(),
                tournamentType = match.tournamentType.displayName,
                winner = winner
            )
            repository.saveMatchResult(matchResult)
            repository.updatePlayerPoints(winner, match.tournamentType.points)
        }
    }
    
    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
        }
    }
    
    fun resetMatch() {
        _currentMatch.value = null
    }
}

