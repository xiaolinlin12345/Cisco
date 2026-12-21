package com.cisco.assistant

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * OpenAI-compatible chat completion client.
 * API credentials are supplied at runtime and are never committed to source control.
 */
object CiscoAiClient {
    suspend fun reply(
        baseUrl: String,
        model: String,
        apiKey: String,
        conversation: List<Pair<String, String>>
    ): String = withContext(Dispatchers.IO) {
        require(baseUrl.startsWith("https://")) { "请使用 HTTPS 接口地址。" }
        require(model.isNotBlank()) { "请填写模型名称。" }
        require(apiKey.isNotBlank()) { "请先填写 API Key。" }

        val endpoint = baseUrl.trimEnd('/') + "/chat/completions"
        val messages = JSONArray().apply {
            put(JSONObject().put("role", "system").put("content",
                "你是 Cisco，一位可靠、温暖、严谨的中文 AI 工作助手。先理解目标，再分步骤分析；不确定时明确说明，不编造已执行的操作。涉及工作总结、销售沟通时提供自然、可直接使用的内容。"))
            conversation.takeLast(20).forEach { (role, text) ->
                put(JSONObject().put("role", role).put("content", text))
            }
        }
        val body = JSONObject().put("model", model).put("messages", messages).put("temperature", 0.6)
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 60000
            doOutput = true
            setRequestProperty("Authorization", "Bearer $apiKey")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        try {
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (code !in 200..299) {
                val detail = runCatching { JSONObject(response).optJSONObject("error")?.optString("message") }.getOrNull()
                throw IllegalStateException(detail?.takeIf { it.isNotBlank() } ?: "AI 服务请求失败（HTTP $code）")
            }
            JSONObject(response).optJSONArray("choices")
                ?.optJSONObject(0)?.optJSONObject("message")?.optString("content")
                ?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("AI 服务没有返回有效文本。")
        } finally {
            connection.disconnect()
        }
    }
}
