package com.antigravity.control.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.control.network.AntigravityClient
import com.antigravity.control.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectScreen(
    client: AntigravityClient,
    onConnected: () -> Unit
) {
    var ip by remember { mutableStateOf(client.serverIp) }
    var port by remember { mutableStateOf(client.serverPort.toString()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Pulsing animation for the connect button
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepVoidJetBlack),
        contentAlignment = Alignment.Center
    ) {
        // Decorative neon background glows
        Box(
            modifier = Modifier
                .size(300.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(CosmicPurple.copy(alpha = 0.15f), Color.Transparent)
                    )
                )
                .align(Alignment.TopStart)
        )
        Box(
            modifier = Modifier
                .size(250.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(ElectricCyan.copy(alpha = 0.12f), Color.Transparent)
                    )
                )
                .align(Alignment.BottomEnd)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Neon Gradient Brand Title
            Text(
                text = "ANTIGRAVITY",
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp,
                color = ElectricCyan,
                textAlign = TextAlign.Center
            )
            Text(
                text = "REMOTE CONTROL SYSTEM",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp,
                color = CosmicPurple,
                modifier = Modifier.padding(top = 4.dp, bottom = 48.dp)
            )

            // Glassmorphic Card Input Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(TranslucentGrey)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Establish Link to Bridge Server",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = ip,
                    onValueChange = { ip = it },
                    label = { Text("Bridge IP Address") },
                    leadingIcon = { Icon(Icons.Default.Lan, contentDescription = null, tint = ElectricCyan) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                        focusedLabelColor = ElectricCyan,
                        unfocusedLabelColor = TextMuted
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = port,
                    onValueChange = { port = it },
                    label = { Text("Bridge Port") },
                    leadingIcon = { Icon(Icons.Default.Dns, contentDescription = null, tint = CosmicPurple) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CosmicPurple,
                        unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                        focusedLabelColor = CosmicPurple,
                        unfocusedLabelColor = TextMuted
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = Color.Red,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Button(
                    onClick = {
                        isLoading = true
                        errorMessage = null
                        client.serverIp = ip
                        client.serverPort = port.toIntOrNull() ?: 3000

                        client.testConnection { success ->
                            isLoading = false
                            if (success) {
                                onConnected()
                            } else {
                                errorMessage = "Failed to connect. Verify IP, Port, and that the Bridge Server is running."
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CosmicPurple
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .scale(if (isLoading) 1.0f else pulseScale)
                        .clip(RoundedCornerShape(14.dp)),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(
                            text = "Connect to Bridge",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
