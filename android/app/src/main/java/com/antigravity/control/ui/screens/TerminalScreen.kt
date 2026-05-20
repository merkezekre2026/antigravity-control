package com.antigravity.control.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.control.network.AntigravityClient
import com.antigravity.control.ui.theme.*
import kotlinx.coroutines.launch
import okhttp3.WebSocket

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminalScreen(client: AntigravityClient) {
    var terminalOutput by remember { mutableStateOf("Initializing terminal stream...\n") }
    var inputCommand by remember { mutableStateOf("") }
    var activeWebSocket by remember { mutableStateOf<WebSocket?>(null) }
    var isConnected by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Establish WebSocket Connection
    LaunchedEffect(Unit) {
        activeWebSocket = client.connectTerminal(
            onMessage = { data ->
                terminalOutput += data
                // Auto scroll to bottom
                coroutineScope.launch {
                    scrollState.animateScrollTo(scrollState.maxValue)
                }
            },
            onClosed = {
                terminalOutput += "\nConnection terminated by host."
                isConnected = false
            },
            onError = { err ->
                terminalOutput += "\nSocket link failure: $err"
                isConnected = false
            }
        )
        isConnected = true
    }

    // Cleanup websocket on dispose
    DisposableEffect(Unit) {
        onDispose {
            activeWebSocket?.close(1000, "Screen disposed")
        }
    }

    fun sendCommand() {
        if (inputCommand.isBlank() || activeWebSocket == null) return
        
        // Append input command visually
        terminalOutput += "${inputCommand}\n"
        
        // Send command through ws
        val payload = "{\"type\":\"input\",\"data\":\"${inputCommand}\\n\"}"
        activeWebSocket?.send(payload)
        
        inputCommand = ""
        coroutineScope.launch {
            delay(100)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Scaffold(
        containerColor = DeepVoidJetBlack,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Terminal,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Remote Terminal Shell",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isConnected) "Active WebSocket Link" else "Disconnected",
                        color = if (isConnected) BrightLimeGreen else Color.Red,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Monospace Terminal Display Console
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
                    .border(1.dp, ElectricCyan.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    Text(
                        text = terminalOutput,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = ElectricCyan,
                            lineHeight = 18.sp
                        )
                    )
                }
            }

            // Command input panel
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = inputCommand,
                    onValueChange = { inputCommand = it },
                    placeholder = { Text("Enter shell command...", color = TextMuted) },
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, color = Color.White, fontSize = 14.sp),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = { sendCommand() }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = CarbonGray,
                        focusedLabelColor = ElectricCyan,
                        unfocusedLabelColor = TextMuted
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { sendCommand() },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = CosmicPurple
                    ),
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

// Minimal delay helper
private suspend fun delay(time: Long) {
    kotlinx.coroutines.delay(time)
}
