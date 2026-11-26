package com.aristide.number_guess_game.ui


import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aristide.number_guess_game.R
import com.aristide.number_guess_game.domain.Difficulty
import com.aristide.number_guess_game.domain.Game
import com.aristide.number_guess_game.domain.GameStatus
import com.aristide.number_guess_game.domain.GuessError
import com.aristide.number_guess_game.domain.Hint
import com.aristide.number_guess_game.ui.theme.NumberguessgameTheme

/** Relie le ViewModel à l'écran. */
@Composable
fun GameRoute(viewModel: GameViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    GameScreen(
        state = state,
        onInputChange = { viewModel.onInputChange(it) },
        onSubmit = { viewModel.onSubmit() },
        onDifficultyChange = { viewModel.onDifficultyChange(it) },
        onReplay = { viewModel.onReplay() },
    )
}

@Composable
fun GameScreen(
    state: GameUiState,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDifficultyChange: (Difficulty) -> Unit,
    onReplay: () -> Unit,
) {
    val game = state.game

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
            )

            DifficultySelector(selected = game.difficulty, onSelect = onDifficultyChange)

            Text(
                stringResource(
                    R.string.instruction,
                    game.difficulty.range.first,
                    game.difficulty.range.last,
                ),
            )

            if (game.status == GameStatus.PLAYING) {
                PlayingContent(state, onInputChange, onSubmit)
            } else {
                EndContent(game, onReplay)
            }

            History(game)
        }
    }
}

@Composable
private fun DifficultySelector(selected: Difficulty, onSelect: (Difficulty) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Difficulty.entries.forEach { difficulty ->
            val isSelected = difficulty == selected
            val modifier = Modifier
                .weight(1f)
                .semantics { this.selected = isSelected }
            val padding = PaddingValues(horizontal = 4.dp)
            val label: @Composable () -> Unit = {
                Text(stringResource(difficulty.labelRes()))
            }

            if (isSelected) {
                Button(
                    onClick = { onSelect(difficulty) },
                    modifier = modifier,
                    contentPadding = padding,
                ) { label() }
            } else {
                OutlinedButton(
                    onClick = { onSelect(difficulty) },
                    modifier = modifier,
                    contentPadding = padding,
                ) { label() }
            }
        }
    }
}

@Composable
private fun PlayingContent(
    state: GameUiState,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val game = state.game
    val error = state.error

    Text(
        text = stringResource(R.string.attempts_left, game.attemptsLeft),
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        stringResource(
            R.string.possible_range,
            game.possibleRange.first,
            game.possibleRange.last,
        ),
    )
    OutlinedTextField(
        value = state.input,
        onValueChange = onInputChange,
        label = { Text(stringResource(R.string.input_label)) },
        isError = error != null,
        supportingText = if (error != null) {
            { Text(errorMessage(error, game.difficulty)) }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Button(onClick = onSubmit, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.guess))
    }
}

@Composable
private fun EndContent(game: Game, onReplay: () -> Unit) {
    val won = game.status == GameStatus.WON

    Text(
        text = stringResource(if (won) R.string.won else R.string.lost, game.secret),
        color = if (won) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.error
        },
        style = MaterialTheme.typography.headlineSmall,
    )
    Button(onClick = onReplay, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.replay))
    }
}

@Composable
private fun History(game: Game) {
    if (game.guesses.isEmpty()) return

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.history_title),
            style = MaterialTheme.typography.titleMedium,
        )
        // Le dernier essai apparaît en premier.
        game.guesses.asReversed().forEach { guess ->
            Text(
                stringResource(
                    R.string.history_line,
                    guess.value,
                    stringResource(guess.hint.labelRes()),
                ),
            )
        }
    }
}

@Composable
private fun errorMessage(error: GuessError, difficulty: Difficulty): String = when (error) {
    GuessError.EMPTY -> stringResource(R.string.error_empty)
    GuessError.NOT_A_NUMBER -> stringResource(R.string.error_not_a_number)
    GuessError.OUT_OF_RANGE -> stringResource(
        R.string.error_out_of_range,
        difficulty.range.first,
        difficulty.range.last,
    )
    GuessError.ALREADY_TRIED -> stringResource(R.string.error_already_tried)
}

@StringRes
private fun Difficulty.labelRes(): Int = when (this) {
    Difficulty.EASY -> R.string.difficulty_easy
    Difficulty.MEDIUM -> R.string.difficulty_medium
    Difficulty.HARD -> R.string.difficulty_hard
}

@StringRes
private fun Hint.labelRes(): Int = when (this) {
    Hint.TOO_LOW -> R.string.hint_too_low
    Hint.TOO_HIGH -> R.string.hint_too_high
    Hint.CORRECT -> R.string.hint_correct
}

@Preview(showBackground = true)
@Composable
private fun GameScreenPreview() {
    val game = Game(Difficulty.MEDIUM, secret = 42).play(50).play(25)

    NumberguessgameTheme() {
        GameScreen(
            state = GameUiState(game),
            onInputChange = {},
            onSubmit = {},
            onDifficultyChange = {},
            onReplay = {},
        )
    }
}
