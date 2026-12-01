package com.ventry.mapvision

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.*

private val Ally = Color(0xFF53D8C6)
private val Enemy = Color(0xFFFF777D)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = Ally, surface = Color(0xFF14232B), background = Color(0xFF0B151B))) { MapScreen() } }
    }
}
@Composable
private fun MapScreen(vm: MapViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    Scaffold { inset ->
        Column(Modifier.fillMaxSize().padding(inset).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("MAP VISION / LAB", style = MaterialTheme.typography.labelMedium, color = Ally)
            Text("Тактическая карта", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Симуляция • автономная среда", style = MaterialTheme.typography.bodyMedium)
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
                Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.Center) {
                    BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        val side = minOf(maxWidth,maxHeight)
                        TacticalMap(state, vm::ward, Modifier.size(side))
                    }
                    Text("Коснись карты: добавить / убрать варду (${state.frame.wards.size}/5)", style = MaterialTheme.typography.labelMedium)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text("Союзники: 5") }, enabled = false)
                AssistChip(onClick = {}, label = { Text("Видно: ${state.frame.visible.size}/5") }, enabled = false)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Column { Text("Полная видимость", fontWeight = FontWeight.Medium); Text("Показать все учебные цели", style = MaterialTheme.typography.labelSmall) }
                Switch(checked = state.fullView, onCheckedChange = { vm.toggleVision() })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = vm::toggleRun, modifier = Modifier.weight(1f)) { Text(if(state.running) "Пауза" else "Запуск") }
                OutlinedButton(onClick = vm::reset, modifier = Modifier.weight(1f)) { Text("Сброс") }
            }
            Text("Движок: ${if (NativeVision.available) "Rust JNI" else "Kotlin (резервный)"}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
@Composable
private fun TacticalMap(state: MapState, onWard: (Point) -> Unit, modifier: Modifier) {
    Canvas(modifier.pointerInput(Unit) { detectTapGestures { p -> onWard(Point(p.x / size.width, p.y / size.height)) } }) {
        val f = state.frame
        val w = size.width; val h = size.height
        fun pos(p: Point) = Offset(p.x*w,p.y*h)
        drawRect(Color(0xFF102B2B))
        for (i in 1..9) { val n = i / 10f; drawLine(Color(0xFF244444),Offset(w*n,0f),Offset(w*n,h)); drawLine(Color(0xFF244444),Offset(0f,h*n),Offset(w,h*n)) }
        val lane = Color(0xFF46655A)
        drawLine(lane,Offset(w*.1f,h*.9f),Offset(w*.9f,h*.1f),w*.065f)
        drawLine(lane,Offset(w*.1f,h*.9f),Offset(w*.1f,h*.1f),w*.045f)
        drawLine(lane,Offset(w*.1f,h*.1f),Offset(w*.9f,h*.1f),w*.045f)
        drawLine(lane,Offset(w*.1f,h*.9f),Offset(w*.9f,h*.9f),w*.045f)
        drawLine(lane,Offset(w*.9f,h*.9f),Offset(w*.9f,h*.1f),w*.045f)
        drawLine(Color(0xFF285A6F),Offset(w*.07f,h*.07f),Offset(w*.93f,h*.93f),w*.085f)
        for (p in listOf(Point(.26f,.39f),Point(.38f,.76f),Point(.74f,.61f),Point(.62f,.24f))) {
            drawCircle(Color(0xFFD8B77A),w*.017f,pos(p)); drawCircle(Color(0xFFD8B77A).copy(alpha=.35f),w*.028f,pos(p),style=Stroke(w*.003f))
        }
        if (!state.fullView) {
            val sources = f.allies.map { it.position } + f.wards
            val tiles = 64
            val tw = w/tiles; val th = h/tiles
            for (x in 0 until tiles) for (y in 0 until tiles) {
                val p = Point((x+.5f)/tiles,(y+.5f)/tiles)
                if (!NativeVision.kotlinVisible(p,sources,Simulation.RADIUS)) drawRect(Color(0xB5091118),Offset(x*tw,y*th),Size(tw+.4f,th+.4f))
            }
        }
        for (p in f.wards) { drawCircle(Ally.copy(alpha=.45f),w*Simulation.RADIUS,pos(p),style=Stroke(w*.003f)); drawCircle(Color(0xFFFFDA82),w*.012f,pos(p)) }
        if (!state.fullView) for ((id,s) in f.lastSeen) if (id !in f.visible) drawCircle(Enemy.copy(alpha=.4f),w*.018f,pos(s.marker.position),style=Stroke(w*.004f))
        val markers = f.allies + f.enemies.filter { state.fullView || it.id in f.visible }
        for (m in markers) {
            val p = pos(m.position); val c = if (m.ally) Ally else Enemy; val r = w*.019f
            drawCircle(Color(0xFF08171D),r*1.35f,p); drawCircle(c,r,p)
            drawLine(c,p,Offset(p.x+cos(m.heading)*r*1.9f,p.y+sin(m.heading)*r*1.9f),w*.006f)
            val bar = Offset(p.x-r*1.2f,p.y-r*2f)
            drawLine(Color(0xFF152024),bar,Offset(bar.x+r*2.4f,bar.y),w*.012f)
            drawLine(c,bar,Offset(bar.x+r*2.4f*m.health,bar.y),w*.009f)
        }
        drawRect(Color(0xFF52756E),style=Stroke(w*.006f))
    }
}
