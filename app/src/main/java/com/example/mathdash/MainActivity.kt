package com.example.mathdash

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
    val activity = (LocalContext.current as? Activity)

    BackHandler {
        when (uiState.gameState) {
            GameState.PLAYING, GameState.GAME_OVER, GameState.SETTINGS -> viewModel.resetToHome()
            GameState.START -> activity?.finish()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
        ) {
            AnimatedContent(
                targetState = uiState.gameState,
                transitionSpec = {
                    fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
                },
                label = "ScreenTransition"
            ) { state ->
                when (state) {
                    GameState.START -> StartScreen(
                        highScore = uiState.highScore,
                        onStartGame = { 
                            viewModel.onButtonClick()
                            viewModel.startGame(it) 
                        },
                        onSettingsClick = { 
                            viewModel.onButtonClick()
                            viewModel.toggleSettings() 
                        },
                        onExitClick = { activity?.finish() }
                    )
                    GameState.PLAYING -> GameScreen(
                        uiState = uiState,
                        onAnswerSubmit = { viewModel.checkAnswer(it) },
                        onBackClick = { 
                            viewModel.onButtonClick()
                            viewModel.resetToHome() 
                        }
                    )
                    GameState.GAME_OVER -> GameOverScreen(
                        score = uiState.score,
                        highScore = uiState.highScore,
                        onRestart = { 
                            viewModel.onButtonClick()
                            viewModel.resetToHome() 
                        }
                    )
                    GameState.SETTINGS -> SettingsScreen(
                        isSoundEnabled = uiState.isSoundEnabled,
                        onToggleSound = { viewModel.toggleSound() },
                        onBackClick = { 
                            viewModel.onButtonClick()
                            viewModel.toggleSettings() 
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun StartScreen(
    highScore: Int, 
    onStartGame: (Difficulty) -> Unit,
    onSettingsClick: () -> Unit,
    onExitClick: () -> Unit
) {
    var showAbout by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Calculate,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Math Dash", 
            fontSize = 48.sp, 
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "High Score: $highScore", 
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.secondary
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        DifficultyButton("EASY", Color(0xFF4CAF50)) { onStartGame(Difficulty.EASY) }
        DifficultyButton("MEDIUM", Color(0xFFFFC107)) { onStartGame(Difficulty.MEDIUM) }
        DifficultyButton("HARD", Color(0xFFF44336)) { onStartGame(Difficulty.HARD) }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.size(56.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
            IconButton(
                onClick = { showAbout = true },
                modifier = Modifier.size(56.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
            ) {
                Icon(Icons.Default.Info, contentDescription = "About")
            }
            IconButton(
                onClick = onExitClick,
                modifier = Modifier.size(56.dp).background(MaterialTheme.colorScheme.errorContainer, CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Exit", tint = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("About Math Dash") },
            text = {
                Column {
                    Text("Fast-paced math puzzle game.", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Plagiarism Confirmation: I confirm that this work is my own and I have not plagiarized any part of it.")
                }
            },
            confirmButton = {
                Button(onClick = { showAbout = false }) { Text("Got it!") }
            }
        )
    }
}

@Composable
fun DifficultyButton(label: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp).padding(vertical = 4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun GameScreen(uiState: MathDashUiState, onAnswerSubmit: (String) -> Unit, onBackClick: () -> Unit) {
    var answer by remember { mutableStateOf("") }
    val backgroundColor by animateColorAsState(
        targetValue = if (uiState.isWrong) Color.Red.copy(alpha = 0.2f) else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "ErrorFlash"
    )

    Column(
        modifier = Modifier.fillMaxSize().background(backgroundColor).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Score: ${uiState.score}", 
                fontSize = 24.sp, 
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier.fillMaxWidth().height(12.dp).clip(CircleShape).background(Color.LightGray)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(uiState.timeLeft / 60f)
                    .fillMaxHeight()
                    .background(
                        if (uiState.timeLeft > 10) MaterialTheme.colorScheme.primary 
                        else Color.Red
                    )
            )
        }
        Text("Time Remaining: ${uiState.timeLeft}s", modifier = Modifier.padding(8.dp))

        Spacer(modifier = Modifier.weight(1f))

        Surface(
            modifier = Modifier.padding(16.dp).shadow(8.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = uiState.equation, 
                fontSize = 42.sp, 
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(32.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = answer,
            onValueChange = { if (it.length <= 5) answer = it },
            label = { Text("Your Answer") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
            modifier = Modifier.width(200.dp),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                onAnswerSubmit(answer)
                answer = ""
            },
            modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 32.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text("SUBMIT", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }

        Spacer(modifier = Modifier.weight(1.5f))
    }
}

@Composable
fun GameOverScreen(score: Int, highScore: Int, onRestart: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TIME UP!", 
            fontSize = 56.sp, 
            fontWeight = FontWeight.Black, 
            color = MaterialTheme.colorScheme.error
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(text = "Final Score", fontSize = 20.sp)
        Text(
            text = "$score", 
            fontSize = 72.sp, 
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )

        if (score >= highScore && score > 0) {
            Text(
                text = "NEW RECORD! 🎉", 
                fontSize = 24.sp, 
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50)
            )
        } else {
            Text(text = "Best: $highScore", fontSize = 18.sp, color = Color.Gray)
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Button(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Home, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("BACK TO HOME", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SettingsScreen(isSoundEnabled: Boolean, onToggleSound: () -> Unit, onBackClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Settings", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (isSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Sound Effects & Music", fontSize = 18.sp)
                }
                Switch(checked = isSoundEnabled, onCheckedChange = { onToggleSound() })
            }
        }
    }
}
