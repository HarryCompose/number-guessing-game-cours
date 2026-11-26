package com.aristide.number_guess_game.ui

import com.fiacre.numberguessing.domain.Difficulty
import com.fiacre.numberguessing.domain.Game
import com.fiacre.numberguessing.domain.GuessError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GameUiStateTest {

    private val start = GameUiState(Game(Difficulty.MEDIUM, secret = 42))

    @Test
    fun `a valid guess uses one attempt and clears the input`() {
        val state = start.withInput("10").submitted()

        assertEquals(6, state.game.attemptsLeft)
        assertEquals("", state.input)
    }

    @Test
    fun `an invalid guess costs nothing`() {
        val state = start.withInput("500").submitted()

        assertEquals(7, state.game.attemptsLeft)
        assertEquals(GuessError.OUT_OF_RANGE, state.error)
        assertEquals("500", state.input)
    }

    @Test
    fun `typing again clears the error`() {
        assertNull(start.submitted().withInput("5").error)
    }

    @Test
    fun `submitting after the end changes nothing`() {
        val won = start.withInput("42").submitted()

        assertEquals(won, won.submitted())
    }
}
