package com.apps.tenisstation.hdstcb.data

enum class TournamentType(val displayName: String, val points: Int) {
    GRAND_SLAM("Grand Slam", 2000),
    ATP_1000("ATP/WTA 1000", 1000),
    ATP_500("ATP/WTA 500", 500),
    ATP_250("ATP/WTA 250", 250)
}

