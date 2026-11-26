package com.aristide.number_guess_game.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameTest {

    private val game = Game(Difficulty.MEDIUM, secret = 42)

    @Test
    fun `secret number always stays in the range`() {
        val random = Random(seed = 1)
        Difficulty.entries.forEach { difficulty ->
            repeat(1_000) {
                assertTrue(Game.start(difficulty, random).secret in difficulty.range)
            }
        }
    }

    @Test
    fun `same seed gives the same secret number`() {
        val first = Game.start(Difficulty.HARD, Random(seed = 7))
        val second = Game.start(Difficulty.HARD, Random(seed = 7))

        assertEquals(first.secret, second.secret)
    }

    @Test
    fun `a guess returns the matching hint`() {
        assertEquals(Hint.TOO_LOW, game.play(10).guesses.last().hint)
        assertEquals(Hint.TOO_HIGH, game.play(90).guesses.last().hint)
        assertEquals(Hint.CORRECT, game.play(42).guesses.last().hint)
    }

    @Test
    fun `finding the number wins the game`() {
        assertEquals(GameStatus.WON, game.play(42).status)
    }

    @Test
    fun `using every attempt loses the game`() {
        val lost = (1..7).fold(game) { current, value -> current.play(value) }

        assertEquals(0, lost.attemptsLeft)
        assertEquals(GameStatus.LOST, lost.status)
    }

    @Test
    fun `finding the number on the last attempt wins`() {
        val almostOver = (1..6).fold(game) { current, value -> current.play(value) }

        assertEquals(GameStatus.WON, almostOver.play(42).status)
    }

    @Test
    fun `hints narrow the possible range`() {
        val narrowed = game.play(20).play(80).play(30).play(60)

        assertEquals(31..59, narrowed.possibleRange)
    }

    @Test
    fun `a useless guess does not widen the range`() {
        val narrowed = game.play(30).play(10)

        assertEquals(31..100, narrowed.possibleRange)
    }

    @Test
    fun `nothing can be played after the end`() {
        val won = game.play(42)

        assertThrows(IllegalStateException::class.java) { won.play(10) }
    }

    @Test
    fun `invalid values are refused`() {
        assertThrows(IllegalArgumentException::class.java) { game.play(101) }
        assertThrows(IllegalArgumentException::class.java) { game.play(10).play(10) }
    }

    @Test
    fun `every level can be won by halving the range`() {
        Difficulty.entries.forEach { difficulty ->
            difficulty.range.forEach { secret ->
                var current = Game(difficulty, secret)
                while (current.status == GameStatus.PLAYING) {
                    val range = current.possibleRange
                    current = current.play((range.first + range.last) / 2)
                }
                assertEquals("$difficulty, $secret", GameStatus.WON, current.status)
            }
        }
    }
}
