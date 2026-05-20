package com.antigravity.control.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.control.data.StatusResponse
import com.antigravity.control.network.AntigravityClient
import com.antigravity.control.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(
    client: AntigravityClient,
    onDisconnect: () -> Unit
) {
    var statusData by remember { mutableStateOf<StatusResponse?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    // Auto-polling status every 2 seconds
    LaunchedEffect(Unit) {
        while (true) {
            client.getStatus { response ->
                if (response != null) {
                    statusData = response
                }
            }
            delay(2000)
        }
    }

    Scaffold(
        containerColor = DeepVoidJetBlack,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Antigravity Hub",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Connected to ${client.serverIp}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElectricCyan
                    )
                }

                IconButton(
                    onClick = onDisconnect,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = CarbonGray
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.LinkOff,
                        contentDescription = "Disconnect",
                        tint = Color.Red
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            val data = statusData

            if (data == null) {
                // Loading Skeleton state
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(TranslucentGrey),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = ElectricCyan)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Negotiating link telemetry...", color = TextMuted)
                    }
                }
            } else {
                // 1. Agent Status Glowing Card
                AgentStatusCard(data.agent, client)

                // 2. Neon System Metrics Rings
                SystemMetricsGrid(data)

                // 3. Actions Panel
                QuickActionsPanel(client)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AgentStatusCard(agent: com.antigravity.control.data.AgentStatus, client: AntigravityClient) {
    val statusColor = when (agent.state) {
        "Idle" -> TextMuted
        "Thinking" -> ElectricCyan
        "Coding" -> CosmicPurple
        "Running Tests" -> BrightLimeGreen
        else -> Color.Red
    }

    val statePulsing = rememberInfiniteTransition(label = "statePulse")
    val sizeGlow by statePulsing.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "statePulse"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(TranslucentGrey)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pulsing status dot
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.15f * sizeGlow))
                    .border(2.dp, statusColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (agent.state) {
                        "Thinking" -> Icons.Default.Psychology
                        "Coding" -> Icons.Default.Code
                        "Running Tests" -> Icons.Default.PlayCircle
                        "Error" -> Icons.Default.Error
                        else -> Icons.Default.HourglassEmpty
                    },
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Antigravity Assistant",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = agent.state.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = agent.currentTask,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextWhite,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun SystemMetricsGrid(data: StatusResponse) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Telemetry & System Metrics",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MetricCard(
                title = "CPU Load",
                value = "${data.system.cpuUsage}%",
                percentage = data.system.cpuUsage / 100f,
                color = ElectricCyan,
                icon = Icons.Default.Speed,
                modifier = Modifier.weight(1f)
            )

            MetricCard(
                title = "RAM Usage",
                value = "${data.system.ramUsedGB}G / ${data.system.ramTotalGB}G",
                percentage = data.system.ramUsage / 100f,
                color = CosmicPurple,
                icon = Icons.Default.Memory,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MetricCard(
                title = "Storage",
                value = "${data.system.diskUsedGB}G / ${data.system.diskTotalGB}G",
                percentage = data.system.diskUsage / 100f,
                color = BrightLimeGreen,
                icon = Icons.Default.Storage,
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(TranslucentGrey)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Terminal, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("System OS", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = data.system.os.uppercase(), color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    val hours = data.system.uptime / 3600
                    val mins = (data.system.uptime % 3600) / 60
                    Text(text = "Uptime: ${hours}h ${mins}m", color = TextMuted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    percentage: Float,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(130.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(TranslucentGrey)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, fontSize = 13.sp, color = TextMuted, fontWeight = FontWeight.Medium)
                Icon(imageVector = icon, contentDescription = null, tint = color.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
            }

            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )

            LinearProgressIndicator(
                progress = percentage.coerceIn(0f, 1f),
                color = color,
                trackColor = Color.White.copy(alpha = 0.1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun QuickActionsPanel(client: AntigravityClient) {
    var commandState by remember { mutableStateOf("") }
    var scaffoldState = rememberCoroutineScope()

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Remote Management Engine",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    client.updateAgentStatus("Coding", "Building application components...") { }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CosmicPurple),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Code, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Set Coding", fontSize = 12.sp)
            }

            Button(
                onClick = {
                    client.updateAgentStatus("Idle", "Standby mode.") { }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CarbonGray),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.StopCircle, contentDescription = null, tint = Color.Red)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Halt Task", fontSize = 12.sp)
            }
        }

        Button(
            onClick = {
                client.stopAgentServer { }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.2f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.Red.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
        ) {
            Icon(Icons.Default.PowerSettingsNew, contentDescription = null, tint = Color.Red)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Shutdown Remote Bridge Server", color = Color.Red)
        }
    }
}
