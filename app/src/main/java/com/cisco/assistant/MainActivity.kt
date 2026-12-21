package com.cisco.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ChatLine(val fromUser: Boolean, val text: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CiscoApp() }
    }
}

@Composable
private fun CiscoApp() {
    var draft by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatLine>() }
    val bg = Color(0xFF090D18)
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF83A0FF), background = bg, surface = Color(0xFF121D30))) {
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF17284A), bg)))) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).background(Brush.linearGradient(listOf(Color(0xFF7D91FF), Color(0xFF62D8E8))), CircleShape), contentAlignment = Alignment.Center) {
                    Text("C", color = Color(0xFF08101C), fontWeight = FontWeight.Black, fontSize = 23.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Cisco AI", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("你的随身 AI 助手 · 第一版原型", color = Color(0xFF9EADC5), fontSize = 12.sp)
                }
            }
            Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (messages.isEmpty()) {
                    Spacer(Modifier.height(65.dp))
                    Box(Modifier.size(112.dp).background(Brush.linearGradient(listOf(Color(0xFF263B70), Color(0xFF17233C))), CircleShape), contentAlignment = Alignment.Center) {
                        Text("✦", fontSize = 54.sp, color = Color(0xFFB5C8FF))
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("你好，我是 Cisco", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("你的 AI 助手原型已经启动", color = Color(0xFF9EADC5), modifier = Modifier.padding(top = 8.dp))
                    Text("下一步接入真正的 AI 模型与语音对话", color = Color(0xFF7185A5), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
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
                OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f), placeholder = { Text("先试试输入一句话…") }, shape = RoundedCornerShape(18.dp), singleLine = true)
                Spacer(Modifier.width(8.dp))
                Button(onClick = { if (draft.isNotBlank()) { messages.add(ChatLine(true, draft.trim())); messages.add(ChatLine(false, "我收到啦！当前是 Cisco 界面原型，AI 模型接口还在接入中。")); draft = "" } }) { Text("发送") }
            }
            Text("原型阶段：尚未连接 AI 服务；语音、悬浮窗和记忆将在后续版本接入。", color = Color(0xFF7185A5), fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 10.dp))
        }
    }
}
