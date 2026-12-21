package com.cisco.assistant

import android.content.Intent
import android.provider.Settings
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ChatLine(val fromUser: Boolean, val text: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CiscoApp(
                onEnableNavigation = {
                    startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                }
            )
        }
    }
}

@Composable
private fun CiscoAvatar(modifier: Modifier = Modifier) {
    val motion = rememberInfiniteTransition(label = "cisco-motion")
    val bob by motion.animateFloat(-4f, 4f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breathing")
    val blink by motion.animateFloat(1f, 0.08f, infiniteRepeatable(keyframes {
        durationMillis = 3400
        1f at 0
        1f at 1550
        0.08f at 1600
        1f at 1670
        1f at 3400
    }), label = "blink")

    Canvas(modifier.offset(y = bob.dp)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        drawCircle(Color(0x334D83FF), radius = w * 0.49f, center = androidx.compose.ui.geometry.Offset(cx, h * 0.48f))
        drawOval(Color(0xFF7189D8), topLeft = androidx.compose.ui.geometry.Offset(w * .18f, h * .70f), size = androidx.compose.ui.geometry.Size(w * .64f, h * .36f))
        drawOval(Color(0xFFFFD8D2), topLeft = androidx.compose.ui.geometry.Offset(w * .39f, h * .61f), size = androidx.compose.ui.geometry.Size(w * .22f, h * .22f))
        drawOval(Color(0xFF27345F), topLeft = androidx.compose.ui.geometry.Offset(w * .20f, h * .08f), size = androidx.compose.ui.geometry.Size(w * .60f, h * .76f))
        drawOval(Color(0xFFFFDCCB), topLeft = androidx.compose.ui.geometry.Offset(w * .285f, h * .19f), size = androidx.compose.ui.geometry.Size(w * .43f, h * .49f))
        drawOval(Color(0xFF303F75), topLeft = androidx.compose.ui.geometry.Offset(w * .20f, h * .20f), size = androidx.compose.ui.geometry.Size(w * .17f, h * .48f))
        drawOval(Color(0xFF303F75), topLeft = androidx.compose.ui.geometry.Offset(w * .64f, h * .18f), size = androidx.compose.ui.geometry.Size(w * .17f, h * .50f))
        drawOval(Color(0xFF35477F), topLeft = androidx.compose.ui.geometry.Offset(w * .25f, h * .08f), size = androidx.compose.ui.geometry.Size(w * .50f, h * .30f))
        drawCircle(Color(0xFF35477F), w * .16f, androidx.compose.ui.geometry.Offset(w * .34f, h * .29f))
        drawCircle(Color(0xFF35477F), w * .16f, androidx.compose.ui.geometry.Offset(w * .53f, h * .25f))
        drawCircle(Color(0xFF35477F), w * .14f, androidx.compose.ui.geometry.Offset(w * .66f, h * .31f))
        val eyeY = h * .43f
        drawOval(Color(0xFF39405F), androidx.compose.ui.geometry.Offset(w * .385f, eyeY), androidx.compose.ui.geometry.Size(w * .055f, h * .075f * blink))
        drawOval(Color(0xFF39405F), androidx.compose.ui.geometry.Offset(w * .565f, eyeY), androidx.compose.ui.geometry.Size(w * .055f, h * .075f * blink))
        drawCircle(Color(0xFFFFA6B5), w * .035f, androidx.compose.ui.geometry.Offset(w * .36f, h * .52f))
        drawCircle(Color(0xFFFFA6B5), w * .035f, androidx.compose.ui.geometry.Offset(w * .64f, h * .52f))
        drawLine(Color(0xFFB96E79), androidx.compose.ui.geometry.Offset(w * .475f, h * .555f), androidx.compose.ui.geometry.Offset(w * .525f, h * .555f), 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawCircle(Color(0xFF9DE7F0), w * .055f, androidx.compose.ui.geometry.Offset(w * .73f, h * .17f))
        drawCircle(Color(0xFFFFE7A8), w * .022f, androidx.compose.ui.geometry.Offset(w * .73f, h * .17f))
        drawCircle(Color(0x66FFFFFF), w * .48f, androidx.compose.ui.geometry.Offset(cx, h * .48f), style = Stroke(width = 1.5.dp.toPx()))
    }
}

@Composable
private fun CiscoApp(onEnableNavigation: () -> Unit) {
    var draft by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatLine>() }
    var baseUrl by remember { mutableStateOf("https://api.openai.com/v1") }
    var modelName by remember { mutableStateOf("gpt-6.3-astra") }
    var apiKey by remember { mutableStateOf("") }
    var showAiSettings by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val bg = Color(0xFF090D18)
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF83A0FF), background = bg, surface = Color(0xFF121D30))) {
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF17284A), bg)))) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).background(Brush.linearGradient(listOf(Color(0xFF7D91FF), Color(0xFF62D8E8))), CircleShape), contentAlignment = Alignment.Center) {
                    Text("C", color = Color(0xFF08101C), fontWeight = FontWeight.Black, fontSize = 23.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Cisco", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(7.dp).background(Color(0xFF72E6B2), CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text("已唤醒 · 正在等你", color = Color(0xFF9EADC5), fontSize = 12.sp)
                    }
                }
            }
            Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (messages.isEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    CiscoAvatar(Modifier.size(170.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("你好，我是 Cisco", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("我在这里，随时听你说话。", color = Color(0xFFB8C8E5), modifier = Modifier.padding(top = 8.dp))
                    Text("眨眼 · 呼吸 · 轻轻晃动", color = Color(0xFF7185A5), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                }
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF182844)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text("🧭 高德导航实时播报", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("授权后，Cisco 会把高德通知中的导航指令用语音读出来。", color = Color(0xFFB8C8E5), fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp, bottom = 10.dp))
                        Button(onClick = onEnableNavigation, modifier = Modifier.fillMaxWidth()) {
                            Text("开启导航播报 · 前往授权")
                        }
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF182844)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🧠 AI 大脑设置", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(onClick = { showAiSettings = !showAiSettings }) {
                                Text(if (showAiSettings) "收起" else "配置")
                            }
                        }
                        if (showAiSettings) {
                            Text("选择 AI 模型", color = Color(0xFFB8C8E5), fontSize = 12.sp)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(onClick = { baseUrl = "https://api.openai.com/v1"; modelName = "gpt-6.3-astra" }, modifier = Modifier.weight(1f)) { Text("GPT-6.3", fontSize = 11.sp) }
                                OutlinedButton(onClick = { baseUrl = "https://api.openai.com/v1"; modelName = "gpt-6.2-sol" }, modifier = Modifier.weight(1f)) { Text("GPT-6.2", fontSize = 11.sp) }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { baseUrl = "https://api.openai.com/v1"; modelName = "gpt-6-luna" }, modifier = Modifier.weight(1f)) { Text("GPT-6 Luna", fontSize = 11.sp) }
                                OutlinedButton(onClick = { baseUrl = "https://generativelanguage.googleapis.com/v1beta/openai"; modelName = "gemini-3.8-flash" }, modifier = Modifier.weight(1f)) { Text("Gemini", fontSize = 11.sp) }
                            }
                            OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it.trim() }, modifier = Modifier.fillMaxWidth(), label = { Text("服务地址（HTTPS）") }, singleLine = true)
                            OutlinedTextField(value = modelName, onValueChange = { modelName = it }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), label = { Text("模型 ID") }, singleLine = true)
                            OutlinedTextField(value = apiKey, onValueChange = { apiKey = it }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), label = { Text("当前服务商 API Key") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                            Text("默认已切换为 GPT-6.3 Astra（gpt-6.3-astra）。需要你自己的 OpenAI API Key；ChatGPT 会员不包含 API 额度。GPT-6.3 按量收费，未配置 Key 前不会发起请求。密钥只在本次运行内存中使用，不会提交到 GitHub。切换 Gemini 时请使用对应的 Gemini Key。", color = Color(0xFFFFD59A), fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
                if (errorText.isNotBlank()) {
                    Text(errorText, color = Color(0xFFFF9D9D), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp))
                }
                LazyColumn(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(messages) { line ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (line.fromUser) Arrangement.End else Arrangement.Start) {
                            Surface(color = if (line.fromUser) Color(0xFF263B64) else Color(0xFF142238), shape = RoundedCornerShape(16.dp)) {
                                Text(line.text, Modifier.padding(12.dp), color = Color.White)
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f), placeholder = { Text("和 Cisco 说句话…") }, shape = RoundedCornerShape(18.dp), singleLine = true)
                Spacer(Modifier.width(8.dp))
                Button(enabled = !isLoading && draft.isNotBlank(), onClick = {
                    val question = draft.trim()
                    if (question.isNotEmpty()) {
                        messages.add(ChatLine(true, question))
                        draft = ""
                        errorText = ""
                        isLoading = true
                        val history = messages.dropLast(1).map { line ->
                            (if (line.fromUser) "user" else "assistant") to line.text
                        } + ("user" to question)
                        scope.launch {
                            try {
                                val answer = CiscoAiClient.reply(baseUrl, modelName, apiKey, history)
                                messages.add(ChatLine(false, answer))
                            } catch (e: Exception) {
                                errorText = e.message ?: "连接 AI 失败，请检查网络和配置。"
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                }) { Text(if (isLoading) "思考中…" else "发送") }
            }
            Text("当前版本：AI 对话已接入配置入口 · 高德通知语音播报原型", color = Color(0xFF7185A5), fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 10.dp))
        }
    }
}
