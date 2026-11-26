package com.aristide.number_guess_game.domain

enum class GuessError { EMPTY, NOT_A_NUMBER, OUT_OF_RANGE, ALREADY_TRIED }

sealed interface Validation {
    data class Valid(val value: Int) : Validation
    data class Invalid(val error: GuessError) : Validation
}

object GuessValidator {

    fun validate(text: String, game: Game): Validation {
        val input = text.trim()
        if (input.isEmpty()) return Validation.Invalid(GuessError.EMPTY)

        val value = input.toIntOrNull()
            ?: return Validation.Invalid(GuessError.NOT_A_NUMBER)

        return when {
            value !in game.difficulty.range -> Validation.Invalid(GuessError.OUT_OF_RANGE)
            game.hasTried(value) -> Validation.Invalid(GuessError.ALREADY_TRIED)
            else -> Validation.Valid(value)
        }
    }
}
