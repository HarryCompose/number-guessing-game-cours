package com.aristide.number_guess_game.domain

enum class Difficulty(val range: IntRange, val maxAttempts: Int) {
    EASY(range = 1..50, maxAttempts = 10),
    MEDIUM(range = 1..100, maxAttempts = 7),
    HARD(range = 1..500, maxAttempts = 9),
}