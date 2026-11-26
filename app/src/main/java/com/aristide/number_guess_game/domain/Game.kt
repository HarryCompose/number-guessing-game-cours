package com.aristide.number_guess_game.domain

import kotlin.random.Random

enum class GameStatus { PLAYING, WON, LOST }

data class Game(
    val difficulty: Difficulty,
    val secret: Int,
    val guesses: List<Guess> = emptyList(),
) {
    init {
        require(secret in difficulty.range) { "Nombre secret hors de l'intervalle" }
    }

    val attemptsLeft: Int
        get() = difficulty.maxAttempts - guesses.size

    val status: GameStatus
        get() = when {
            // La victoire est testée d'abord : on peut trouver au dernier essai.
            guesses.lastOrNull()?.hint == Hint.CORRECT -> GameStatus.WON
            attemptsLeft == 0 -> GameStatus.LOST
            else -> GameStatus.PLAYING
        }

    /** Intervalle encore possible d'après les indices déjà donnés. */
    val possibleRange: IntRange
        get() {
            val low = guesses.filter { it.hint == Hint.TOO_LOW }
                .maxOfOrNull { it.value + 1 } ?: difficulty.range.first
            val high = guesses.filter { it.hint == Hint.TOO_HIGH }
                .minOfOrNull { it.value - 1 } ?: difficulty.range.last
            return low..high
        }

    fun hasTried(value: Int): Boolean = guesses.any { it.value == value }

    fun play(value: Int): Game {
        check(status == GameStatus.PLAYING) { "La partie est terminée" }
        require(value in difficulty.range) { "Proposition hors de l'intervalle" }
        require(!hasTried(value)) { "Nombre déjà essayé" }

        val hint = when {
            value < secret -> Hint.TOO_LOW
            value > secret -> Hint.TOO_HIGH
            else -> Hint.CORRECT
        }
        return copy(guesses = guesses + Guess(value, hint))
    }

    companion object {
        /** [random] est un paramètre pour pouvoir fixer le tirage dans les tests. */
        fun start(difficulty: Difficulty, random: Random = Random.Default): Game =
            Game(difficulty, secret = difficulty.range.random(random))
    }
}
