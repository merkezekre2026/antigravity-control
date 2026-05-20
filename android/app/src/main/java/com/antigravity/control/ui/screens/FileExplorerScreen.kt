package com.antigravity.control.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.antigravity.control.data.FileItem
import com.antigravity.control.network.AntigravityClient
import com.antigravity.control.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileExplorerScreen(client: AntigravityClient) {
    var currentPath by remember { mutableStateOf("") }
    var filesList by remember { mutableStateOf<List<FileItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    // Editor state
    var editingFile by remember { mutableStateOf<FileItem?>(null) }
    var editingContent by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    fun loadPath(path: String) {
        isLoading = true
        client.getFiles(path) { res ->
            isLoading = false
            if (res != null) {
                currentPath = res.currentPath
                filesList = res.items
            }
        }
    }

    LaunchedEffect(Unit) {
        loadPath("")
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
                    imageVector = Icons.Default.FolderOpen,
                    contentDescription = null,
                    tint = CosmicPurple,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Workspace Explorer",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (currentPath.isEmpty()) "Root workspace" else currentPath,
                        color = ElectricCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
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
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Back Button when deep in directories
                if (currentPath.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CarbonGray)
                            .clickable {
                                val index = currentPath.lastIndexOf("/")
                                val parent = if (index > 0) currentPath.substring(0, index) else ""
                                loadPath(parent)
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = CosmicPurple)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Go Up Directory", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ElectricCyan)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filesList) { item ->
                            FileRow(item = item, onClick = {
                                if (item.isDirectory) {
                                    loadPath(item.path)
                                } else {
                                    // Open file and read content for editing
                                    isLoading = true
                                    client.readFile(item.path) { res ->
                                        isLoading = false
                                        if (res != null) {
                                            editingFile = item
                                            editingContent = res.content
                                        }
                                    }
                                }
                            })
                        }
                    }
                }
            }

            // Beautiful Editor Dialog
            if (editingFile != null) {
                Dialog(
                    onDismissRequest = { editingFile = null },
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DeepVoidJetBlack)
                            .padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Editor Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = editingFile!!.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = editingFile!!.path,
                                        color = TextMuted,
                                        fontSize = 12.sp
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    IconButton(
                                        onClick = { editingFile = null },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = CarbonGray
                                        )
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                                    }
                                }
                            }

                            // Editor Text Area
                            OutlinedTextField(
                                value = editingContent,
                                onValueChange = { editingContent = it },
                                textStyle = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    color = ElectricCyan
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CosmicPurple,
                                    unfocusedBorderColor = CarbonGray,
                                    focusedContainerColor = Color.Black,
                                    unfocusedContainerColor = Color.Black
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            // Save Button
                            Button(
                                onClick = {
                                    isSaving = true
                                    client.writeFile(editingFile!!.path, editingContent) { success ->
                                        isSaving = false
                                        if (success) {
                                            editingFile = null
                                            loadPath(currentPath)
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CosmicPurple
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                enabled = !isSaving
                            ) {
                                if (isSaving) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                } else {
                                    Icon(Icons.Default.Save, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Save Changes Remotely", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FileRow(item: FileItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TranslucentGrey)
            .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (item.isDirectory) Icons.Default.Folder else Icons.Default.Description,
            contentDescription = null,
            tint = if (item.isDirectory) CosmicPurple else ElectricCyan,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            if (!item.isDirectory) {
                val sizeKB = (item.size / 1024.0)
                val sizeStr = if (sizeKB > 1024) String.format("%.1f MB", sizeKB / 1024.0) else String.format("%.1f KB", sizeKB)
                Text(
                    text = sizeStr,
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = TextMuted.copy(alpha = 0.5f)
        )
    }
}
