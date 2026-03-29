package com.marin.focushorr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.SimpleDateFormat
import java.util.*

// --- MODELOS DE DATOS ---
data class TaskItem(val name: String, var isChecked: MutableState<Boolean> = mutableStateOf(false))
data class BuyItem(val name: String, val price: String, var isBought: MutableState<Boolean> = mutableStateOf(false))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // --- ESTADOS GLOBALES ---
            val taskList = remember { mutableStateListOf(TaskItem("DESPERTAR"), TaskItem("CORRER"), TaskItem("PROYECTO"), TaskItem("LEER")) }
            val buyList = remember { mutableStateListOf(BuyItem("CAFÉ", "15.000"), BuyItem("PROTES", "120.000")) }
            val waterGlasses = remember { mutableStateListOf<Boolean>().apply { repeat(9) { add(false) } } }
            val yeickoWalks = remember { mutableStateListOf(false, false, false) }
            val showStatsDialog = remember { mutableStateOf(false) }

            FocusHorrProTheme(taskList, buyList, waterGlasses, yeickoWalks, showStatsDialog)
        }
    }
}

@Composable
fun FocusHorrProTheme(
    taskList: MutableList<TaskItem>,
    buyList: MutableList<BuyItem>,
    waterGlasses: MutableList<Boolean>,
    yeickoWalks: MutableList<Boolean>,
    showStatsDialog: MutableState<Boolean>
) {
    // Paleta de colores PRO
    val deepBlue = Color(0xFF0A192F)
    val cyanGlow = Color(0xFF64FFDA)
    val glassWhite = Color(0x1AFFFFFF) // Blanco transparente elegante

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(deepBlue, Color(0xFF0D1B2A))))
            .padding(top = 45.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // --- CABECERA SIMÉTRICA (COSA 1 Y 2) ---
            Row(
                modifier = Modifier.fillMaxWidth().height(60.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Fecha (Alineada sobre la columna izquierda)
                Box(
                    modifier = Modifier.weight(0.5f).fillMaxHeight().clip(RoundedCornerShape(24.dp)).background(glassWhite),
                    contentAlignment = Alignment.Center
                ) {
                    val sdf = SimpleDateFormat("dd/MMM/yy", Locale.getDefault())
                    Text(text = sdf.format(Date()).uppercase(), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                // Progreso (Alineada sobre la columna derecha)
                Box(
                    modifier = Modifier.weight(0.5f).fillMaxHeight().clip(RoundedCornerShape(24.dp)).background(glassWhite).padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(50.dp)).background(Color.Black.copy(0.3f))) {
                            Box(modifier = Modifier.fillMaxWidth(0.7f).fillMaxHeight().background(cyanGlow))
                        }
                        Text(" 70%", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- CUERPO PRINCIPAL DIVIDIDO ---
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {

                // === COLUMNA IZQUIERDA: CHECKLIST (COSA 3) ===
                Column(modifier = Modifier.weight(0.5f).fillMaxHeight()) {
                    Text("PROTOCOLO", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        itemsIndexed(taskList) { _, task ->
                            val borderColor by animateColorAsState(if (task.isChecked.value) cyanGlow else Color.Transparent, tween(300))

                            Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Cápsula del Nombre
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(24.dp)).background(glassWhite)
                                        .border(1.dp, borderColor, RoundedCornerShape(24.dp)).padding(start = 15.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(task.name, color = if(task.isChecked.value) cyanGlow else Color.White, fontSize = 13.sp, fontWeight = if(task.isChecked.value) FontWeight.Bold else FontWeight.Normal)
                                }
                                // Cápsula del Chulito
                                Box(
                                    modifier = Modifier.width(50.dp).fillMaxHeight().clip(RoundedCornerShape(24.dp)).background(glassWhite)
                                        .border(1.dp, borderColor, RoundedCornerShape(24.dp))
                                        .clickable { task.isChecked.value = !task.isChecked.value },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (task.isChecked.value) Text("✓", color = cyanGlow, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                                }
                            }
                        }
                        // Botón Añadir (+)
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(24.dp))
                                    .border(1.dp, Color.White.copy(0.2f), RoundedCornerShape(24.dp)).clickable { /* Añadir tarea */ },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+", color = Color.White.copy(0.5f), fontSize = 24.sp)
                            }
                        }
                    }
                }

                // === COLUMNA DERECHA: WIDGETS PRO ===
                // Esta columna tiene Scroll para que quepa todo sin apretarse
                Column(modifier = Modifier.weight(0.5f).fillMaxHeight().verticalScroll(rememberScrollState())) {

                    // COSA 9: ESTADÍSTICAS (Mini Widget con Long Press)
                    Text("ESTADÍSTICAS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(glassWhite)
                            .pointerInput(Unit) { detectTapGestures(onLongPress = { showStatsDialog.value = true }) }
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) { Text("✓ ", color = cyanGlow, fontSize = 12.sp); Text("Logros: 12", color = Color.White, fontSize = 11.sp) }
                            Row(verticalAlignment = Alignment.CenterVertically) { Text("✕ ", color = Color(0xFFFF5252), fontSize = 12.sp); Text("Fallos: 3", color = Color.White, fontSize = 11.sp) }
                            Row(verticalAlignment = Alignment.CenterVertically) { Text("💧 ", fontSize = 12.sp); Text("Agua: 70%", color = Color.White, fontSize = 11.sp) }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // COSA 4: FILOSOFÍA
                    Text("FILOSOFÍA", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
                    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(glassWhite).padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("\"La disciplina es el puente entre metas y logros.\"", color = cyanGlow, fontSize = 12.sp, fontWeight = FontWeight.Light, textAlign = TextAlign.Center, lineHeight = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // COSA 7: TO-COMPRAR
                    Text("TO-COMPRAR", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(24.dp)).background(glassWhite).padding(12.dp)) {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            itemsIndexed(buyList) { _, item ->
                                val buyColor by animateColorAsState(if (item.isBought.value) cyanGlow else Color.White.copy(0.2f))
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Box(modifier = Modifier.size(16.dp).clip(RoundedCornerShape(50.dp)).border(1.dp, buyColor, RoundedCornerShape(50.dp))
                                        .background(if (item.isBought.value) cyanGlow else Color.Transparent).clickable { item.isBought.value = !item.isBought.value })
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(item.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("${item.price} COP", color = cyanGlow.copy(0.7f), fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // COSA 5: HIDRATACIÓN
                    // COSA 5: HIDRATACIÓN (Vasos Reales)
                    Text("HIDRATACIÓN", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
                    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(glassWhite).padding(16.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            repeat(3) { r ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    repeat(3) { c ->
                                        val idx = r * 3 + c
                                        val isFilled = waterGlasses[idx]

                                        // El componente del vaso 3D
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(60.dp) // Más alto para la perspectiva
                                                .padding(4.dp)
                                                .clickable { waterGlasses[idx] = !waterGlasses[idx] }
                                        ) {
                                            Glass3D(isFilled = isFilled, cyanGlow = cyanGlow)


                                            // La gota solo aparece cuando el vaso se llena
                                            if (isFilled) Text("💧", fontSize = 16.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // COSA 6: YEICKO
                    val allWalksDone = yeickoWalks.all { it }
                    val yeickoBorder by animateColorAsState(if (allWalksDone) cyanGlow else Color.Transparent)

                    Text("JEICKO", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(glassWhite)
                            .border(1.dp, yeickoBorder, RoundedCornerShape(24.dp)).padding(12.dp)
                    ) {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("PROTOCOL", color = if(allWalksDone) cyanGlow else Color.White.copy(0.5f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Box(modifier = Modifier.size(20.dp).clip(RoundedCornerShape(50.dp)).background(if (allWalksDone) cyanGlow else Color.White.copy(0.1f)), contentAlignment = Alignment.Center) {
                                    if (allWalksDone) Text("✓", color = deepBlue, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                yeickoWalks.forEachIndexed { i, done ->
                                    Box(
                                        modifier = Modifier.weight(1f).height(35.dp).clip(RoundedCornerShape(12.dp))
                                            .background(if (done) cyanGlow.copy(0.2f) else Color.White.copy(0.05f))
                                            .border(1.dp, if (done) cyanGlow else Color.Transparent, RoundedCornerShape(12.dp))
                                            .clickable { yeickoWalks[i] = !yeickoWalks[i] },
                                        contentAlignment = Alignment.Center
                                    ) { Text(text = if (done) "🐾" else "🦴", fontSize = 14.sp) }
                                }
                            }
                        }
                    }

                    // Espacio final para que el scroll respire
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }

    // --- COSA 9: LA VENTANA ÉPICA FLOTANTE ---
    if (showStatsDialog.value) {
        Dialog(onDismissRequest = { showStatsDialog.value = false }) {
            Box(
                modifier = Modifier.fillMaxWidth().height(400.dp).clip(RoundedCornerShape(32.dp)).background(deepBlue)
                    .border(2.dp, cyanGlow, RoundedCornerShape(32.dp)).padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
                    Text("RENDIMIENTO MENSUAL", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, letterSpacing = 2.sp)
                    Spacer(modifier = Modifier.height(24.dp))

                    // Canvas de la gráfica simulada
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)).background(glassWhite).border(1.dp, Color.White.copy(0.1f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        Text("↗ Gráfica de Ascenso ↗", color = cyanGlow, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = { showStatsDialog.value = false },
                        colors = ButtonDefaults.buttonColors(containerColor = cyanGlow),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(0.6f).height(50.dp)
                    ) {
                        Text("CERRAR PROTOCOLO", color = deepBlue, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun Glass3D(isFilled: Boolean, cyanGlow: Color) {
    val waterLevel by animateFloatAsState(
        targetValue = if (isFilled) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing) // Llenado más lento y pro
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // --- PARÁMETROS GEOMÉTRICOS CÓNICOS (SIGUIENDO TU IMAGEN) ---
        // Top: Más ancho (70% del espacio)
        val topEllipseWidth = width * 0.70f
        val topEllipseHeight = topEllipseWidth * 0.35f // Perspectiva superior
        val topX = (width - topEllipseWidth) / 2
        val topY = 0f

        // Bottom: Más angosto (45% del espacio)
        val bottomEllipseWidth = width * 0.45f
        val bottomEllipseHeight = bottomEllipseWidth * 0.30f // Perspectiva inferior más plana
        val bottomX = (width - bottomEllipseWidth) / 2
        val bottomY = height - bottomEllipseHeight

        // --- 1. DIBUJAR EL CUERPO DEL VASO CÓNICO (CRISTAL) ---
        val glassPath = androidx.compose.ui.graphics.Path().apply {
            // Unimos los bordes externos de las elipses
            moveTo(topX, topY + (topEllipseHeight / 2))
            lineTo(bottomX, bottomY + (bottomEllipseHeight / 2))

            // Curva de la elipse de abajo
            quadraticBezierTo(
                width / 2, bottomY + bottomEllipseHeight + (bottomEllipseHeight / 2),
                bottomX + bottomEllipseWidth, bottomY + (bottomEllipseHeight / 2)
            )

            lineTo(topX + topEllipseWidth, topY + (topEllipseHeight / 2))

            // Curva de la elipse de arriba
            quadraticBezierTo(
                width / 2, topY + topEllipseHeight + (topEllipseHeight / 2),
                topX, topY + (topEllipseHeight / 2)
            )
        }

        // Borde y fondo del cristal cónico
        drawPath(
            path = glassPath,
            color = Color.White.copy(alpha = 0.1f)
        )
        drawPath(
            path = glassPath,
            color = Color.White.copy(alpha = 0.3f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
        )

        // --- 2. DIBUJAR EL AGUA CÓNICA (3D) ---
        if (waterLevel > 0f) {
            val totalWaterHeight = height - (topEllipseHeight/2) - (bottomEllipseHeight/2)
            val currentWaterHeight = totalWaterHeight * waterLevel
            val waterYTop = height - (bottomEllipseHeight/2) - currentWaterHeight

            // Calculamos el ancho del agua en este nivel (se ensancha al subir)
            val currentWaterWidth = bottomEllipseWidth + ((topEllipseWidth - bottomEllipseWidth) * waterLevel)
            val waterXTop = (width - currentWaterWidth) / 2
            val waterXTopRight = waterXTop + currentWaterWidth

            val waterPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(waterXTop, waterYTop)
                lineTo(bottomX, bottomY + (bottomEllipseHeight / 2))
                quadraticBezierTo(
                    width / 2, bottomY + bottomEllipseHeight + (bottomEllipseHeight / 2),
                    bottomX + bottomEllipseWidth, bottomY + (bottomEllipseHeight / 2)
                )
                lineTo(waterXTopRight, waterYTop)

                // Curva superior del agua (Efecto 3D de nivel)
                quadraticBezierTo(width / 2, waterYTop + (topEllipseHeight/2), waterXTop, waterYTop)
            }

            // Cuerpo del agua cónica con gradiente neón
            drawPath(
                path = waterPath,
                brush = Brush.verticalGradient(
                    colors = listOf(cyanGlow.copy(alpha = 0.4f), cyanGlow)
                )
            )

            // Tapa del agua 3D (Elipse superior del agua)
            drawOval(
                color = cyanGlow.copy(alpha = 0.8f),
                topLeft = androidx.compose.ui.geometry.Offset(waterXTop, waterYTop - (topEllipseHeight/4)),
                size = androidx.compose.ui.geometry.Size(currentWaterWidth, topEllipseHeight/2)
            )
        }

        // --- 3. BORDE SUPERIOR DEL VASO CÓNICO (PERSPECTIVA FINAL) ---
        drawOval(
            color = Color.White.copy(alpha = 0.4f),
            topLeft = androidx.compose.ui.geometry.Offset(topX, topY),
            size = androidx.compose.ui.geometry.Size(topEllipseWidth, topEllipseHeight),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
        )
    }
}