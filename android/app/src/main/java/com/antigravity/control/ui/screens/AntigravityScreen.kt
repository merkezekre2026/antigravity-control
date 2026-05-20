package com.antigravity.control.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.control.data.AntigravityMessage
import com.antigravity.control.data.AntigravityTaskItem
import com.antigravity.control.network.AntigravityClient
import com.antigravity.control.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun AntigravityScreen(
    client: AntigravityClient
) {
    var selectedTab by remember { mutableStateOf(0) }
    var chatMessages by remember { mutableStateOf<List<AntigravityMessage>?>(null) }
    var taskItems by remember { mutableStateOf<List<AntigravityTaskItem>?>(null) }
    var isChatError by remember { mutableStateOf(false) }
    var isTasksError by remember { mutableStateOf(false) }

    // Start background telemetry polling loop for real-time assistant state synchronization
    LaunchedEffect(Unit) {
        while (true) {
            client.getAntigravityChat { messages ->
                if (messages != null) {
                    chatMessages = messages
                    isChatError = false
                } else {
                    isChatError = chatMessages == null
                }
            }
            client.getAntigravityTasks { tasks ->
                if (tasks != null) {
                    taskItems = tasks
                    isTasksError = false
                } else {
                    isTasksError = taskItems == null
                }
            }
            delay(2500)
        }
    }

    Scaffold(
        containerColor = DeepVoidJetBlack,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 20.dp, end = 20.dp, bottom = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "AI Session Telemetry",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Google Antigravity Live Stream",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CosmicPurple,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Elegant futuristic Tab Bar switcher
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = CarbonGray,
                    contentColor = Color.White,
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = ElectricCyan
                        )
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Chat Log", fontWeight = FontWeight.Bold)
                            }
                        },
                        selectedContentColor = ElectricCyan,
                        unselectedContentColor = TextMuted
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PlaylistAddCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Agent Tasks", fontWeight = FontWeight.Bold)
                            }
                        },
                        selectedContentColor = ElectricCyan,
                        unselectedContentColor = TextMuted
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            when (selectedTab) {
                0 -> ChatTelemetryTab(client = client, messages = chatMessages, isError = isChatError)
                1 -> TasksTelemetryTab(tasks = taskItems, isError = isTasksError)
            }
        }
    }
}

@Composable
fun ChatTelemetryTab(
    client: AntigravityClient,
    messages: List<AntigravityMessage>?,
    isError: Boolean
) {
    if (isError) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.CloudOff, contentDescription = null, tint = Color.Red, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Telemetry Link Interrupted", fontWeight = FontWeight.Bold, color = TextWhite)
                Text(
                    "No active Antigravity session directory found or transcript file is inaccessible.",
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        return
    }

    if (messages == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = ElectricCyan)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Establishing session handshake...", color = TextMuted)
            }
        }
        return
    }

    var messageText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = CosmicPurple, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Session Waiting", fontWeight = FontWeight.Bold, color = TextWhite)
                    Text(
                        "No messages logged in the active Antigravity session yet.\nSend a message below to establish contact.",
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        } else {
            val lazyListState = rememberLazyListState()

            // Automatically scroll to the latest chat message on update
            LaunchedEffect(messages.size) {
                if (messages.isNotEmpty()) {
                    lazyListState.animateScrollToItem(messages.size - 1)
                }
            }

            LazyColumn(
                state = lazyListState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(messages) { message ->
                    ChatBubble(message)
                }
            }
        }

        // Futuristic neon bottom message input panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(TranslucentGrey)
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                placeholder = { Text("Command the assistant...", color = TextMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = {
                    if (messageText.trim().isNotEmpty() && !isSending) {
                        isSending = true
                        client.sendAntigravityMessage(messageText) { success ->
                            isSending = false
                            if (success) {
                                messageText = ""
                            }
                        }
                    }
                },
                enabled = messageText.trim().isNotEmpty() && !isSending,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = CosmicPurple
                ),
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
            ) {
                if (isSending) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                } else {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: AntigravityMessage) {
    val isUser = message.sender.contains("User", ignoreCase = true)
    
    val alignment = if (isUser) Alignment.End else Alignment.Start
    val bubbleColor = TranslucentGrey
    val accentColor = if (isUser) ElectricCyan else CosmicPurple
    val shape = if (isUser) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 2.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 2.dp, bottomEnd = 16.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            if (!isUser) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(CosmicPurple.copy(alpha = 0.15f))
                        .border(1.5.dp, CosmicPurple, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = CosmicPurple,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column {
                // Message Sender Header
                Text(
                    text = message.sender,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                )

                // The Bubble Box
                Box(
                    modifier = Modifier
                        .clip(shape)
                        .background(bubbleColor)
                        .border(1.dp, accentColor.copy(alpha = 0.4f), shape)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        color = TextWhite,
                        lineHeight = 20.sp
                    )
                }
            }

            if (isUser) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(ElectricCyan.copy(alpha = 0.15f))
                        .border(1.5.dp, ElectricCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TasksTelemetryTab(
    tasks: List<AntigravityTaskItem>?,
    isError: Boolean
) {
    if (isError) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.CloudOff, contentDescription = null, tint = Color.Red, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Telemetry Link Interrupted", fontWeight = FontWeight.Bold, color = TextWhite)
                Text(
                    "No active Antigravity session directory found or task list is inaccessible.",
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        return
    }

    if (tasks == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = ElectricCyan)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Reading session task manifest...", color = TextMuted)
            }
        }
        return
    }

    if (tasks.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = BrightLimeGreen, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Clear Backlog", fontWeight = FontWeight.Bold, color = TextWhite)
                Text(
                    "No pending or in-progress tasks found in the active session's task checklist.",
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(tasks) { task ->
            TaskItemCard(task)
        }
    }
}

@Composable
fun TaskItemCard(task: AntigravityTaskItem) {
    // Rotation animation for in-progress tasks
    val infiniteTransition = rememberInfiniteTransition(label = "task_rotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "task_rotation"
    )

    // Pulsing opacity glow for in-progress tasks
    val pulseTransition = rememberInfiniteTransition(label = "task_pulse")
    val pulseGlow by pulseTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "task_pulse"
    )

    val borderBrush = when {
        task.isCompleted -> Brush.linearGradient(listOf(BrightLimeGreen.copy(alpha = 0.6f), BrightLimeGreen.copy(alpha = 0.2f)))
        task.isInProgress -> Brush.linearGradient(listOf(ElectricCyan.copy(alpha = pulseGlow), CosmicPurple.copy(alpha = pulseGlow * 0.6f)))
        else -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.02f)))
    }

    val cardBg = if (task.isInProgress) TranslucentGrey.copy(alpha = 0.7f) else TranslucentGrey

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(1.2.dp, borderBrush, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Task status representation
            when {
                task.isCompleted -> {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(BrightLimeGreen.copy(alpha = 0.15f))
                            .border(1.5.dp, BrightLimeGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = BrightLimeGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                task.isInProgress -> {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(ElectricCyan.copy(alpha = 0.15f))
                            .border(1.5.dp, ElectricCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Autorenew,
                            contentDescription = "In Progress",
                            tint = ElectricCyan,
                            modifier = Modifier
                                .size(16.dp)
                                .rotate(rotation)
                        )
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, TextMuted.copy(alpha = 0.5f), CircleShape)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = task.text,
                    fontSize = 14.sp,
                    fontWeight = if (task.isInProgress) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (task.isCompleted) TextMuted else TextWhite,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                
                if (task.isInProgress) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Agent is currently processing this node...",
                        fontSize = 11.sp,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
