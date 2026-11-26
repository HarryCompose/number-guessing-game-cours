package com.aristide.number_guess_game.ui


import com.aristide.number_guess_game.domain.Game
import com.aristide.number_guess_game.domain.GameStatus
import com.aristide.number_guess_game.domain.GuessError
import com.aristide.number_guess_game.domain.GuessValidator
import com.aristide.number_guess_game.domain.Validation

data class GameUiState(
    val game: Game,
    val input: String = "",
    val error: GuessError? = null,
) {
    fun withInput(text: String) = copy(input = text, error = null)

    fun submitted(): GameUiState {
        if (game.status != GameStatus.PLAYING) return this

        return when (val validation = GuessValidator.validate(input, game)) {
            is Validation.Invalid -> copy(error = validation.error)
            // Un essai accepté vide le champ.
            is Validation.Valid -> GameUiState(game.play(validation.value))
        }
    }
}
