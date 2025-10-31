package com.apps.tenisstation.hdstcb.data

import kotlinx.serialization.Serializable

@Serializable
data class Player(
    val name: String,
    var totalPoints: Int = 0,
    var matchesWon: Int = 0
)

