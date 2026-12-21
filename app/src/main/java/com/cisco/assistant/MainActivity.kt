package com.cisco.assistant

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.offset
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
        setContent { CiscoApp() }
    }
}

@Composable
private fun CiscoAvatar(modifier: Modifier = Modifier) {
    val motion = rememberInfiniteTransition(label = "cisco-motion")
    val bob by motion.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathing"
    )
    val blink by motion.animateFloat(
        initialValue = 1f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 3400
                1f at 0
                1f at 1550
                0.08f at 1600
                1f at 1670
                1f at 3400
            }
        ),
        label = "blink"
    )

    Canvas(modifier.offset(y = bob.dp)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        // Soft halo and shoulders
        drawCircle(Color(0x334D83FF), radius = w * 0.49f, center = androidx.compose.ui.geometry.Offset(cx, h * 0.48f))
        drawOval(Color(0xFF7189D8), topLeft = androidx.compose.ui.geometry.Offset(w * .18f, h * .70f), size = androidx.compose.ui.geometry.Size(w * .64f, h * .36f))
        drawOval(Color(0xFFFFD8D2), topLeft = androidx.compose.ui.geometry.Offset(w * .39f, h * .61f), size = androidx.compose.ui.geometry.Size(w * .22f, h * .22f))
        // Hair behind the face
        drawOval(Color(0xFF27345F), topLeft = androidx.compose.ui.geometry.Offset(w * .20f, h * .08f), size = androidx.compose.ui.geometry.Size(w * .60f, h * .76f))
        // Face
        drawOval(Color(0xFFFFDCCB), topLeft = androidx.compose.ui.geometry.Offset(w * .285f, h * .19f), size = androidx.compose.ui.geometry.Size(w * .43f, h * .49f))
        // Side locks and fringe
        drawOval(Color(0xFF303F75), topLeft = androidx.compose.ui.geometry.Offset(w * .20f, h * .20f), size = androidx.compose.ui.geometry.Size(w * .17f, h * .48f))
        drawOval(Color(0xFF303F75), topLeft = androidx.compose.ui.geometry.Offset(w * .64f, h * .18f), size = androidx.compose.ui.geometry.Size(w * .17f, h * .50f))
        drawOval(Color(0xFF35477F), topLeft = androidx.compose.ui.geometry.Offset(w * .25f, h * .08f), size = androidx.compose.ui.geometry.Size(w * .50f, h * .30f))
        drawCircle(Color(0xFF35477F), radius = w * .16f, center = androidx.compose.ui.geometry.Offset(w * .34f, h * .29f))
        drawCircle(Color(0xFF35477F), radius = w * .16f, center = androidx.compose.ui.geometry.Offset(w * .53f, h * .25f))
        drawCircle(Color(0xFF35477F), radius = w * .14f, center = androidx.compose.ui.geometry.Offset(w * .66f, h * .31f))
        // Eyes, blink by changing their height
        val eyeY = h * .43f
        drawOval(Color(0xFF39405F), topLeft = androidx.compose.ui.geometry.Offset(w * .385f, eyeY), size = androidx.compose.ui.geometry.Size(w * .055f, h * .075f * blink))
        drawOval(Color(0xFF39405F), topLeft = androidx.compose.ui.geometry.Offset(w * .565f, eyeY), size = androidx.compose.ui.geometry.Size(w * .055f, h * .075f * blink))
        drawCircle(Color(0xFFFFA6B5), radius = w * .035f, center = androidx.compose.ui.geometry.Offset(w * .36f, h * .52f))
        drawCircle(Color(0xFFFFA6B5), radius = w * .035f, center = androidx.compose.ui.geometry.Offset(w * .64f, h * .52f))
        drawLine(Color(0xFFB96E79), start = androidx.compose.ui.geometry.Offset(w * .475f, h * .555f), end = androidx.compose.ui.geometry.Offset(w * .525f, h * .555f), strokeWidth = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        // Tiny hair accessory
        drawCircle(Color(0xFF9DE7F0), radius = w * .055f, center = androidx.compose.ui.geometry.Offset(w * .73f, h * .17f))
        drawCircle(Color(0xFFFFE7A8), radius = w * .022f, center = androidx.compose.ui.geometry.Offset(w * .73f, h * .17f))
        drawCircle(Color(0x66FFFFFF), radius = w * .48f, center = androidx.compose.ui.geometry.Offset(cx, h * .48f), style = Stroke(width = 1.5.dp.toPx()))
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
                    Spacer(Modifier.height(18.dp))
                    CiscoAvatar(Modifier.size(190.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("你好，我是 Cisco", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("我在这里，随时听你说话。", color = Color(0xFFB8C8E5), modifier = Modifier.padding(top = 8.dp))
                    Text("眨眼 · 呼吸 · 轻轻晃动", color = Color(0xFF7185A5), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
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
                Button(onClick = {
                    if (draft.isNotBlank()) {
                        messages.add(ChatLine(true, draft.trim()))
                        messages.add(ChatLine(false, "我收到啦！我的动态形象已经启动。真正的云端 AI 大脑和语音能力还需要下一步接入。"))
                        draft = ""
                    }
                }) { Text("发送") }
            }
            Text("当前版本：动态形象原型 · AI 云端接口尚未连接", color = Color(0xFF7185A5), fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 10.dp))
        }
    }
}
