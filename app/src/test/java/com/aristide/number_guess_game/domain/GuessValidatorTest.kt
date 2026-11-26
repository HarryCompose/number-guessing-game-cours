package com.aristide.number_guess_game.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class GuessValidatorTest {

    private val game = Game(Difficulty.MEDIUM, secret = 42)

    private fun assertError(expected: GuessError, input: String, current: Game = game) {
        assertEquals(Validation.Invalid(expected), GuessValidator.validate(input, current))
    }

    @Test
    fun `accepts a number in the range`() {
        assertEquals(Validation.Valid(1), GuessValidator.validate("1", game))
        assertEquals(Validation.Valid(100), GuessValidator.validate(" 100 ", game))
    }

    @Test
    fun `rejects an empty input`() {
        assertError(GuessError.EMPTY, "  ")
    }

    @Test
    fun `rejects what is not a whole number`() {
        listOf("abc", "4.5", "4,5", "99999999999").forEach {
            assertError(GuessError.NOT_A_NUMBER, it)
        }
    }

    @Test
    fun `rejects a number outside the range`() {
        listOf("0", "101", "-5").forEach { assertError(GuessError.OUT_OF_RANGE, it) }
    }

    @Test
    fun `rejects a number already tried`() {
        assertError(GuessError.ALREADY_TRIED, "10", game.play(10))
    }
}
