package com.example.mathdash.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mathdash.data.DataStoreManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class Difficulty { EASY, MEDIUM, HARD }
enum class GameState { START, PLAYING, GAME_OVER }

data class MathDashUiState(
    val gameState: GameState = GameState.START,
    val equation: String = "",
    val correctAnswer: Int = 0,
    val score: Int = 0,
    val highScore: Int = 0,
    val timeLeft: Int = 60,
    val difficulty: Difficulty = Difficulty.EASY,
    val isWrong: Boolean = false
)

class MathDashViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStoreManager = DataStoreManager(application)
    var uiState by mutableStateOf(MathDashUiState())
        private set

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            dataStoreManager.highScore.collectLatest { score ->
                uiState = uiState.copy(highScore = score)
            }
        }
    }

    fun startGame(difficulty: Difficulty) {
        uiState = uiState.copy(
            gameState = GameState.PLAYING,
            score = 0,
            timeLeft = 60,
            difficulty = difficulty,
            isWrong = false
        )
        generateNewQuestion()
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (uiState.timeLeft > 0) {
                delay(1000)
                uiState = uiState.copy(timeLeft = uiState.timeLeft - 1)
            }
            endGame()
        }
    }

    private fun generateNewQuestion() {
        val difficulty = uiState.difficulty
        val range = when (difficulty) {
            Difficulty.EASY -> 1..10
            Difficulty.MEDIUM -> 10..50
            Difficulty.HARD -> 20..100
        }

        val ops = listOf("+", "-", "*", "/")
        val op = ops.random()
        
        var a = Random.nextInt(range.first, range.last)
        var b = Random.nextInt(range.first, range.last)
        
        // Ensure division results in an integer and avoid division by zero
        if (op == "/") {
            val result = Random.nextInt(1, 10)
            b = Random.nextInt(1, 10)
            a = result * b
        }

        val correctAnswer = when (op) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> a / b
            else -> 0
        }

        // Randomly hide a, b, or the result
        val type = Random.nextInt(3)
        val equationText = when (type) {
            0 -> "? $op $b = $correctAnswer"
            1 -> "$a $op ? = $correctAnswer"
            else -> "$a $op $b = ?"
        }
        
        val missingValue = when (type) {
            0 -> a
            1 -> b
            else -> correctAnswer
        }

        uiState = uiState.copy(
            equation = equationText,
            correctAnswer = missingValue,
            isWrong = false
        )
    }

    fun checkAnswer(answer: String) {
        val input = answer.toIntOrNull()
        if (input == uiState.correctAnswer) {
            uiState = uiState.copy(score = uiState.score + 1)
            generateNewQuestion()
        } else {
            uiState = uiState.copy(isWrong = true)
            viewModelScope.launch {
                delay(500)
                uiState = uiState.copy(isWrong = false)
            }
        }
    }

    private fun endGame() {
        uiState = uiState.copy(gameState = GameState.GAME_OVER)
        viewModelScope.launch {
            dataStoreManager.saveHighScore(uiState.score)
        }
    }
    
    fun resetToHome() {
        uiState = uiState.copy(gameState = GameState.START)
    }
}
