package com.aristide.number_guess_game.domain

enum class Hint { TOO_LOW, TOO_HIGH, CORRECT }
data class Guess(val value: Int, val hint: Hint)
