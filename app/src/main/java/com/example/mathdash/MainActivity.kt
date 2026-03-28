package com.example.mathdash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mathdash.ui.*
import com.example.mathdash.ui.theme.MathDashTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MathDashTheme {
                MathDashApp()
            }
        }
    }
}

@Composable
fun MathDashApp(viewModel: MathDashViewModel = viewModel()) {
    val uiState = viewModel.uiState

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (uiState.gameState) {
                GameState.START -> StartScreen(
                    highScore = uiState.highScore,
                    onStartGame = { viewModel.startGame(it) }
                )
                GameState.PLAYING -> GameScreen(
                    uiState = uiState,
                    onAnswerSubmit = { viewModel.checkAnswer(it) }
                )
                GameState.GAME_OVER -> GameOverScreen(
                    score = uiState.score,
                    highScore = uiState.highScore,
                    onRestart = { viewModel.resetToHome() }
                )
            }
        }
    }
}

@Composable
fun StartScreen(highScore: Int, onStartGame: (Difficulty) -> Unit) {
    var showAbout by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Math Dash", fontSize = 48.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "High Score: $highScore", fontSize = 24.sp)
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(onClick = { onStartGame(Difficulty.EASY) }, modifier = Modifier.width(200.dp)) {
            Text("Start Easy")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { onStartGame(Difficulty.MEDIUM) }, modifier = Modifier.width(200.dp)) {
            Text("Start Medium")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { onStartGame(Difficulty.HARD) }, modifier = Modifier.width(200.dp)) {
            Text("Start Hard")
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        TextButton(onClick = { showAbout = true }) {
            Text("About")
        }
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("About Math Dash") },
            text = {
                Column {
                    Text("Student: [Your Name]")
                    Text("ID: [Your ID]")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Plagiarism Confirmation: I confirm that this work is my own and I have not plagiarized any part of it.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) { Text("OK") }
            }
        )
    }
}

@Composable
fun GameScreen(uiState: MathDashUiState, onAnswerSubmit: (String) -> Unit) {
    var answer by remember { mutableStateOf("") }
    val backgroundColor by animateColorAsState(
        targetValue = if (uiState.isWrong) Color.Red.copy(alpha = 0.3f) else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "ErrorFlash"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Time: ${uiState.timeLeft}s", fontSize = 20.sp)
            Text(text = "Score: ${uiState.score}", fontSize = 20.sp)
        }
        
        LinearProgressIndicator(
            progress = { uiState.timeLeft / 60f },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(text = uiState.equation, fontSize = 36.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = answer,
            onValueChange = { answer = it },
            label = { Text("Answer") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.width(150.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                onAnswerSubmit(answer)
                answer = ""
            },
            modifier = Modifier.width(150.dp)
        ) {
            Text("Submit")
        }

        Spacer(modifier = Modifier.weight(1.5f))
    }
}

@Composable
fun GameOverScreen(score: Int, highScore: Int, onRestart: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Game Over!", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color.Red)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Your Score: $score", fontSize = 32.sp)
        if (score >= highScore && score > 0) {
            Text(text = "New High Score!", fontSize = 24.sp, color = Color(0xFF4CAF50))
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onRestart) {
            Text("Main Menu")
        }
    }
}
