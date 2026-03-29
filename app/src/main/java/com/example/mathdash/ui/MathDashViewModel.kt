package com.example.mathdash.ui

import android.app.Application
import android.media.MediaPlayer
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
enum class GameState { START, PLAYING, GAME_OVER, SETTINGS }

data class MathDashUiState(
    val gameState: GameState = GameState.START,
    val equation: String = "",
    val correctAnswer: Int = 0,
    val score: Int = 0,
    val highScore: Int = 0,
    val timeLeft: Int = 60,
    val difficulty: Difficulty = Difficulty.EASY,
    val isWrong: Boolean = false,
    val isSoundEnabled: Boolean = true
)

class MathDashViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStoreManager = DataStoreManager(application)
    var uiState by mutableStateOf(MathDashUiState())
        private set

    private var timerJob: Job? = null
    private var backgroundMusic: MediaPlayer? = null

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
        playBackgroundMusic()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (uiState.timeLeft > 0) {
                delay(1000)
                uiState = uiState.copy(timeLeft = uiState.timeLeft - 1)
            }
            if (uiState.gameState == GameState.PLAYING) endGame()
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
            playSound("correct")
            uiState = uiState.copy(score = uiState.score + 1)
            generateNewQuestion()
        } else {
            playSound("wrong")
            uiState = uiState.copy(isWrong = true)
            viewModelScope.launch {
                delay(500)
                uiState = uiState.copy(isWrong = false)
            }
        }
    }

    private fun endGame() {
        uiState = uiState.copy(gameState = GameState.GAME_OVER)
        stopBackgroundMusic()
        viewModelScope.launch {
            dataStoreManager.saveHighScore(uiState.score)
        }
    }
    
    fun resetToHome() {
        timerJob?.cancel()
        stopBackgroundMusic()
        uiState = uiState.copy(gameState = GameState.START)
    }

    fun toggleSettings() {
        uiState = uiState.copy(gameState = if (uiState.gameState == GameState.SETTINGS) GameState.START else GameState.SETTINGS)
    }

    fun toggleSound() {
        uiState = uiState.copy(isSoundEnabled = !uiState.isSoundEnabled)
        if (!uiState.isSoundEnabled) stopBackgroundMusic()
        else if (uiState.gameState == GameState.PLAYING) playBackgroundMusic()
    }

    private fun playBackgroundMusic() {
        if (!uiState.isSoundEnabled) return
        val resId = getRawResourceId("bg_music")
        if (resId != 0) {
            try {
                backgroundMusic?.release()
                backgroundMusic = MediaPlayer.create(getApplication(), resId).apply {
                    isLooping = true
                    start()
                }
            } catch (e: Exception) {}
        }
    }

    private fun stopBackgroundMusic() {
        backgroundMusic?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        backgroundMusic = null
    }

    private fun playSound(name: String) {
        if (!uiState.isSoundEnabled) return
        val resId = getRawResourceId(name)
        if (resId != 0) {
            try {
                MediaPlayer.create(getApplication(), resId).start()
            } catch (e: Exception) {}
        }
    }

    private fun getRawResourceId(name: String): Int {
        return getApplication<Application>().resources.getIdentifier(name, "raw", getApplication<Application>().packageName)
    }

    fun onButtonClick() {
        playSound("click")
    }

    override fun onCleared() {
        super.onCleared()
        stopBackgroundMusic()
    }
}
