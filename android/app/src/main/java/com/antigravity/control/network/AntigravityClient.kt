package com.antigravity.control.network

import android.os.Handler
import android.os.Looper
import com.antigravity.control.data.*
import com.google.gson.Gson
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class AntigravityClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val gson = Gson()
    private val JSON = "application/json; charset=utf-8".toMediaType()
    
    // Main UI Thread Handler to dispatch callbacks safely to Compose
    private val mainHandler = Handler(Looper.getMainLooper())

    var serverIp: String = "10.0.2.2" // Emulator default host loopback
    var serverPort: Int = 3000

    private val baseUrl: String
        get() = "http://$serverIp:$serverPort"

    private val wsUrl: String
        get() = "ws://$serverIp:$serverPort/ws/terminal"

    fun testConnection(onResult: (Boolean) -> Unit) {
        val request = Request.Builder()
            .url("$baseUrl/api/status")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post { onResult(false) }
            }

            override fun onResponse(call: Call, response: Response) {
                val success = response.isSuccessful
                mainHandler.post { onResult(success) }
            }
        })
    }

    fun getStatus(onResult: (StatusResponse?) -> Unit) {
        val request = Request.Builder()
            .url("$baseUrl/api/status")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post { onResult(null) }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    try {
                        val status = gson.fromJson(body, StatusResponse::class.java)
                        mainHandler.post { onResult(status) }
                    } catch (e: Exception) {
                        mainHandler.post { onResult(null) }
                    }
                } else {
                    mainHandler.post { onResult(null) }
                }
            }
        })
    }

    fun getFiles(path: String, onResult: (FilesResponse?) -> Unit) {
        val request = Request.Builder()
            .url("$baseUrl/api/files?path=$path")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post { onResult(null) }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    try {
                        val files = gson.fromJson(body, FilesResponse::class.java)
                        mainHandler.post { onResult(files) }
                    } catch (e: Exception) {
                        mainHandler.post { onResult(null) }
                    }
                } else {
                    mainHandler.post { onResult(null) }
                }
            }
        })
    }

    fun readFile(path: String, onResult: (FileReadResponse?) -> Unit) {
        val json = gson.toJson(mapOf("filePath" to path))
        val body = json.toRequestBody(JSON)
        val request = Request.Builder()
            .url("$baseUrl/api/files/read")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post { onResult(null) }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    try {
                        val data = gson.fromJson(resBody, FileReadResponse::class.java)
                        mainHandler.post { onResult(data) }
                    } catch (e: Exception) {
                        mainHandler.post { onResult(null) }
                    }
                } else {
                    mainHandler.post { onResult(null) }
                }
            }
        })
    }

    fun writeFile(path: String, content: String, onResult: (Boolean) -> Unit) {
        val json = gson.toJson(FileWriteRequest(path, content))
        val body = json.toRequestBody(JSON)
        val request = Request.Builder()
            .url("$baseUrl/api/files/write")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post { onResult(false) }
            }

            override fun onResponse(call: Call, response: Response) {
                val success = response.isSuccessful
                mainHandler.post { onResult(success) }
            }
        })
    }

    fun updateAgentStatus(state: String, currentTask: String, onResult: (ControlResponse?) -> Unit) {
        val payload = ControlRequest(
            action = "set_status",
            value = mapOf("state" to state, "currentTask" to currentTask)
        )
        val json = gson.toJson(payload)
        val body = json.toRequestBody(JSON)
        val request = Request.Builder()
            .url("$baseUrl/api/control")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post { onResult(null) }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val resBody = response.body?.string()
                    try {
                        val controlRes = gson.fromJson(resBody, ControlResponse::class.java)
                        mainHandler.post { onResult(controlRes) }
                    } catch (e: Exception) {
                        mainHandler.post { onResult(null) }
                    }
                } else {
                    mainHandler.post { onResult(null) }
                }
            }
        })
    }

    fun stopAgentServer(onResult: (Boolean) -> Unit) {
        val payload = ControlRequest(action = "shutdown")
        val json = gson.toJson(payload)
        val body = json.toRequestBody(JSON)
        val request = Request.Builder()
            .url("$baseUrl/api/control")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post { onResult(false) }
            }

            override fun onResponse(call: Call, response: Response) {
                val success = response.isSuccessful
                mainHandler.post { onResult(success) }
            }
        })
    }

    fun getAntigravityChat(onResult: (List<AntigravityMessage>?) -> Unit) {
        val request = Request.Builder()
            .url("$baseUrl/api/antigravity/chat")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post { onResult(null) }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    try {
                        val chatRes = gson.fromJson(body, AntigravityChatResponse::class.java)
                        mainHandler.post { onResult(chatRes.messages) }
                    } catch (e: Exception) {
                        mainHandler.post { onResult(null) }
                    }
                } else {
                    mainHandler.post { onResult(null) }
                }
            }
        })
    }

    fun sendAntigravityMessage(message: String, onResult: (Boolean) -> Unit) {
        val payload = mapOf("message" to message)
        val json = gson.toJson(payload)
        val body = json.toRequestBody(JSON)
        val request = Request.Builder()
            .url("$baseUrl/api/antigravity/chat")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post { onResult(false) }
            }

            override fun onResponse(call: Call, response: Response) {
                val success = response.isSuccessful
                mainHandler.post { onResult(success) }
            }
        })
    }

    fun getAntigravityTasks(onResult: (List<AntigravityTaskItem>?) -> Unit) {
        val request = Request.Builder()
            .url("$baseUrl/api/antigravity/tasks")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                mainHandler.post { onResult(null) }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    try {
                        val tasksRes = gson.fromJson(body, AntigravityTasksResponse::class.java)
                        mainHandler.post { onResult(tasksRes.tasks) }
                    } catch (e: Exception) {
                        mainHandler.post { onResult(null) }
                    }
                } else {
                    mainHandler.post { onResult(null) }
                }
            }
        })
    }

    // Connects WebSocket to stream terminal commands
    fun connectTerminal(
        onMessage: (String) -> Unit,
        onClosed: () -> Unit,
        onError: (String) -> Unit
    ): WebSocket {
        val request = Request.Builder().url(wsUrl).build()
        val listener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                // Connection opened
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                mainHandler.post {
                    try {
                        val map = gson.fromJson(text, Map::class.java)
                        if (map["type"] == "output") {
                            onMessage(map["data"] as String)
                        } else {
                            onMessage(text)
                        }
                    } catch (e: Exception) {
                        onMessage(text)
                    }
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                mainHandler.post { onClosed() }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                mainHandler.post { onError(t.message ?: "Unknown websocket error") }
            }
        }
        return client.newWebSocket(request, listener)
    }
}
