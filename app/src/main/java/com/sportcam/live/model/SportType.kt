package com.sportcam.live.model

enum class SportType(val displayName: String, val hasSets: Boolean, val timerDuration: Long) {
    SOCCER("Soccer", false, 2700000),
    VOLLEYBALL("Volleyball", true, 0),
    HORSEBALL("Horseball", false, 600000);
}
