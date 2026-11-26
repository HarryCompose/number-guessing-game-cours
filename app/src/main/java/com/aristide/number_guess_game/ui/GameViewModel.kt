package com.aristide.number_guess_game.ui

import androidx.lifecycle.ViewModel
import com.aristide.number_guess_game.domain.Difficulty
import com.aristide.number_guess_game.domain.Game
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(newState(Difficulty.MEDIUM))
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun onInputChange(text: String) = _uiState.update { it.withInput(text) }

    fun onSubmit() = _uiState.update { it.submitted() }

    fun onDifficultyChange(difficulty: Difficulty) = _uiState.update {
        if (it.game.difficulty == difficulty) it else newState(difficulty)
    }

    fun onReplay() = _uiState.update { newState(it.game.difficulty) }

    private fun newState(difficulty: Difficulty) = GameUiState(Game.start(difficulty))
}
