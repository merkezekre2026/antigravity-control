package com.antigravity.control.data

data class AgentStatus(
    val state: String = "Idle", // Idle, Thinking, Coding, Running Tests, Error
    val lastActive: String = "",
    val currentTask: String = ""
)

data class SystemMetrics(
    val cpuUsage: Int = 0,
    val ramUsage: Int = 0,
    val ramUsedGB: Double = 0.0,
    val ramTotalGB: Double = 0.0,
    val diskUsage: Int = 0,
    val diskUsedGB: Double = 0.0,
    val diskTotalGB: Double = 0.0,
    val os: String = "",
    val uptime: Long = 0
)

data class StatusResponse(
    val agent: AgentStatus,
    val system: SystemMetrics
)

data class FileItem(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val size: Long,
    val modifiedAt: String
)

data class FilesResponse(
    val currentPath: String,
    val items: List<FileItem>
)

data class FileReadResponse(
    val filePath: String,
    val content: String
)

data class FileWriteRequest(
    val filePath: String,
    val content: String
)

data class ControlRequest(
    val action: String,
    val value: Map<String, String>? = null
)

data class ControlResponse(
    val success: Boolean,
    val message: String? = null,
    val agent: AgentStatus? = null
)

data class AntigravityMessage(
    val sender: String,
    val text: String,
    val timestamp: String
)

data class AntigravityTaskItem(
    val text: String,
    val isCompleted: Boolean,
    val isInProgress: Boolean
)

data class AntigravityChatResponse(
    val messages: List<AntigravityMessage>
)

data class AntigravityTasksResponse(
    val tasks: List<AntigravityTaskItem>
)

