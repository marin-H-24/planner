package com.marin.focushorr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
            // --- ESTADOS GLOBALES PERSISTENTES ---
            val taskList = remember {
                mutableStateListOf(
                    TaskItem("DESPERTAR"),
                    TaskItem("CORRER"),
                    TaskItem("PROYECTO"),
                    TaskItem("LEER")
                )
            }
            val buyList = remember {
                mutableStateListOf(
                    BuyItem("CAFÉ", "15.000"),
                    BuyItem("PROTES", "120.000")
                )
            }
            val waterGlasses = remember { mutableStateListOf<Boolean>().apply { repeat(9) { add(false) } } }
            val yeickoWalks = remember { mutableStateListOf(false, false, false) }

            // Estados para Ventanas Emergentes (Dialogs)
            val showStatsDialog = remember { mutableStateOf(false) }
            val showAddTaskDialog = remember { mutableStateOf(false) }
            val newTaskName = remember { mutableStateOf("") }

            FocusHorrProTheme(
                taskList, buyList, waterGlasses, yeickoWalks,
                showStatsDialog, showAddTaskDialog, newTaskName
            )
        }
    }
}

@Composable
fun FocusHorrProTheme(
    taskList: MutableList<TaskItem>,
    buyList: MutableList<BuyItem>,
    waterGlasses: MutableList<Boolean>,
    yeickoWalks: MutableList<Boolean>,
    showStatsDialog: MutableState<Boolean>,
    showAddTaskDialog: MutableState<Boolean>,
    newTaskName: MutableState<String>
) {
    // Paleta de colores PRO
    val deepBlue = Color(0xFF0A192F)
    val cyanGlow = Color(0xFF64FFDA)
    val glassWhite = Color(0x1AFFFFFF) // Blanco transparente elegante

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(deepBlue, Color(0xFF0D1B2A))))
            .padding(top = 45.dp, start = 16.dp, end = 16.dp, bottom = 0.dp)
    )  {
        Column(modifier = Modifier.fillMaxSize()) {

            // ==========================================
            // CABECERA SIMÉTRICA (FECHA Y PROGRESO)
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth().height(60.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Widget Fecha
                Box(
                    modifier = Modifier.weight(0.5f).fillMaxHeight().clip(RoundedCornerShape(24.dp)).background(glassWhite),
                    contentAlignment = Alignment.Center
                ) {
                    val sdf = SimpleDateFormat("dd / MMM / yyyy", Locale.getDefault())
                    Text(text = sdf.format(Date()).uppercase(), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
                }

                // Widget Progreso Dinámico
                val completedTasks = taskList.count { it.isChecked.value }
                val totalTasks = if (taskList.isEmpty()) 1 else taskList.size
                val progressPercent = (completedTasks.toFloat() / totalTasks)
                val animatedProgress by animateFloatAsState(targetValue = progressPercent, animationSpec = tween(800, easing = LinearEasing))

                Box(
                    modifier = Modifier.weight(0.5f).fillMaxHeight().clip(RoundedCornerShape(24.dp)).background(glassWhite).padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(50.dp)).background(Color.Black.copy(alpha = 0.3f))) {
                            Box(modifier = Modifier.fillMaxWidth(animatedProgress).fillMaxHeight().background(cyanGlow))
                        }
                        Text(" ${(progressPercent * 100).toInt()}%", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ==========================================
            // CUERPO PRINCIPAL DIVIDIDO (SPLIT SCROLL)
            // ==========================================
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // --------------------------------------------------
                // COLUMNA IZQUIERDA: CHECKLIST (Scroll Independiente 1)
                // --------------------------------------------------
                Column(modifier = Modifier.weight(0.5f).fillMaxHeight()) {
                    Text("CHECKLIST", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))

                    // LazyColumn para manejo eficiente de listas dinámicas
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 100.dp) // Espacio para que el botón + no quede pegado al borde inferior
                    ) {
                        itemsIndexed(taskList) { _, task ->
                            val isDone = task.isChecked.value
                            val glowColor by animateColorAsState(if (isDone) cyanGlow else Color.Transparent, tween(400))
                            val taskScale by animateFloatAsState(if (isDone) 1.02f else 1f)

                            // Contenedor Unificado (Cápsula)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .scale(taskScale)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(glassWhite)
                                    .border(if(isDone) 2.dp else 1.dp, glowColor.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
                                    .clickable { task.isChecked.value = !isDone }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = task.name,
                                    color = if(isDone) cyanGlow else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = if(isDone) FontWeight.ExtraBold else FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )

                                // Indicador Neón minimalista
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isDone) cyanGlow else Color.White.copy(0.05f))
                                        .border(1.dp, if (isDone) cyanGlow else Color.White.copy(0.2f), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isDone) Text("✓", color = deepBlue, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }

                        // Botón Añadir (+) Dinámico
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Brush.linearGradient(listOf(glassWhite.copy(0.02f), glassWhite.copy(0.1f))))
                                    .border(1.dp, Color.White.copy(0.1f), RoundedCornerShape(24.dp))
                                    .clickable { showAddTaskDialog.value = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+ NUEVA MISIÓN", color = Color.White.copy(0.4f), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            }
                        }
                    }
                }

                // --------------------------------------------------
                // COLUMNA DERECHA: WIDGETS PRO (Scroll Independiente 2)
                // --------------------------------------------------
                Column(
                    modifier = Modifier
                        .weight(0.5f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(end = 4.dp) // Pequeño margen para que el scrollbar no tape el diseño
                ) {
                    // ... aquí siguen tus widgets (Estadísticas, To-Comprar, Agua)

                    // WIDGET: ESTADÍSTICAS (Mini Widget interactivo)
                    Text("ESTADÍSTICAS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(glassWhite)
                            .pointerInput(Unit) { detectTapGestures(onLongPress = { showStatsDialog.value = true }) }
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // RE-DECLARAMOS AQUÍ PARA SOLUCIONAR EL ERROR DE SCOPE
                            val completedTasks = taskList.count { it.isChecked.value }
                            val totalTasks = if (taskList.isEmpty()) 1 else taskList.size
                            val waterCount = waterGlasses.count { it }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("✓ ", color = cyanGlow, fontSize = 12.sp)
                                Text("Logros: $completedTasks", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("✕ ", color = Color(0xFFFF5252), fontSize = 12.sp)
                                Text("Fallos: ${totalTasks - completedTasks}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("💧 ", fontSize = 12.sp)
                                Text("Agua: ${(waterCount * 100) / 9}%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // WIDGET: TO-COMPRAR (Solución sin LazyColumn para evitar crasheos de scroll anidado)
                    Text("TO-COMPRAR", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(glassWhite).padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            buyList.forEach { item ->
                                val buyColor by animateColorAsState(if (item.isBought.value) cyanGlow else Color.White.copy(alpha = 0.2f))
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Box(
                                        modifier = Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).border(1.dp, buyColor, RoundedCornerShape(4.dp))
                                            .background(if (item.isBought.value) cyanGlow else Color.Transparent)
                                            .clickable { item.isBought.value = !item.isBought.value }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(item.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("${item.price} COP", color = cyanGlow.copy(alpha = 0.7f), fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // WIDGET: HIDRATACIÓN (VASOS 3D CÓNICOS PERFECTOS)
                    Text("AGUA", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
                    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(glassWhite).padding(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(3) { r ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    repeat(3) { c ->
                                        val idx = r * 3 + c
                                        val isFilled = waterGlasses[idx]
                                        Box(
                                            modifier = Modifier.weight(1f).height(55.dp).padding(2.dp)
                                                .clickable { waterGlasses[idx] = !waterGlasses[idx] }
                                        ) {
                                            Glass3DPro(isFilled = isFilled, cyanGlow = cyanGlow)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // WIDGET: JEICKO
                    val allWalksDone = yeickoWalks.all { it }
                    val yeickoBorder by animateColorAsState(if (allWalksDone) cyanGlow else Color.Transparent)

                    Text("JEICKO", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
                    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(glassWhite).border(1.dp, yeickoBorder, RoundedCornerShape(24.dp)).padding(12.dp)) {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("PROTOCOL", color = if(allWalksDone) cyanGlow else Color.White.copy(alpha = 0.5f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Box(modifier = Modifier.size(20.dp).clip(RoundedCornerShape(50.dp)).background(if (allWalksDone) cyanGlow else Color.White.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                                    if (allWalksDone) Text("✓", color = deepBlue, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                yeickoWalks.forEachIndexed { i, done ->
                                    Box(
                                        modifier = Modifier.weight(1f).height(35.dp).clip(RoundedCornerShape(12.dp))
                                            .background(if (done) cyanGlow.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f))
                                            .border(1.dp, if (done) cyanGlow else Color.Transparent, RoundedCornerShape(12.dp))
                                            .clickable { yeickoWalks[i] = !yeickoWalks[i] },
                                        contentAlignment = Alignment.Center
                                    ) { Text(text = if (done) "🐾" else "🦴", fontSize = 14.sp) }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // WIDGET: FILOSOFÍA DIARIA
                    Text("FILOSOFÍA DIARIA", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
                    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(glassWhite).padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("\"La disciplina es el puente entre metas y logros.\"", color = cyanGlow, fontSize = 12.sp, fontWeight = FontWeight.Light, textAlign = TextAlign.Center, lineHeight = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(100.dp)) // Espacio vital para el scroll final
                }
            }
        }
    }

    // ==========================================
    // VENTANAS FLOTANTES (DIALOGS)
    // ==========================================

    // VENTANA: ESTADÍSTICAS DETALLADAS
    if (showStatsDialog.value) {
        Dialog(onDismissRequest = { showStatsDialog.value = false }) {
            Box(
                modifier = Modifier.fillMaxWidth().height(400.dp).clip(RoundedCornerShape(32.dp)).background(deepBlue)
                    .border(2.dp, cyanGlow, RoundedCornerShape(32.dp)).padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
                    Text("RENDIMIENTO MENSUAL", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, letterSpacing = 2.sp, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(24.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)).background(glassWhite).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        Text("↗ Gráfica en construcción ↗", color = cyanGlow, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = { showStatsDialog.value = false },
                        colors = ButtonDefaults.buttonColors(containerColor = cyanGlow),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(0.6f).height(50.dp)
                    ) { Text("CERRAR", color = deepBlue, fontWeight = FontWeight.ExtraBold) }
                }
            }
        }
    }

    // VENTANA: AÑADIR NUEVA TAREA (+)
    if (showAddTaskDialog.value) {
        Dialog(onDismissRequest = { showAddTaskDialog.value = false }) {
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(deepBlue)
                    .border(1.dp, cyanGlow.copy(alpha = 0.5f), RoundedCornerShape(28.dp)).padding(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NUEVA TAREA", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    TextField(
                        value = newTaskName.value,
                        onValueChange = { newTaskName.value = it.uppercase() },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.05f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = cyanGlow,
                            focusedIndicatorColor = cyanGlow
                        ),
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            if (newTaskName.value.isNotBlank()) {
                                taskList.add(TaskItem(newTaskName.value))
                                newTaskName.value = ""
                                showAddTaskDialog.value = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = cyanGlow),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("AÑADIR AL PROTOCOLO", color = deepBlue, fontWeight = FontWeight.Black) }
                }
            }
        }
    }
}

// ==========================================
// COMPONENTE 3D: VASO CÓNICO (NIVEL PRO)
// ==========================================
@Composable
fun Glass3DPro(isFilled: Boolean, cyanGlow: Color) {
    val waterLevel by animateFloatAsState(
        targetValue = if (isFilled) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Geometría Cónica Exacta
        val topEllipseWidth = width * 0.70f
        val topEllipseHeight = topEllipseWidth * 0.35f
        val topX = (width - topEllipseWidth) / 2
        val topY = 0f
        val bottomEllipseWidth = width * 0.45f
        val bottomEllipseHeight = bottomEllipseWidth * 0.30f
        val bottomX = (width - bottomEllipseWidth) / 2
        val bottomY = height - bottomEllipseHeight

        val glassPath = Path().apply {
            moveTo(topX, topY + (topEllipseHeight / 2))
            lineTo(bottomX, bottomY + (bottomEllipseHeight / 2))
            quadraticBezierTo(width / 2, bottomY + bottomEllipseHeight + (bottomEllipseHeight / 2), bottomX + bottomEllipseWidth, bottomY + (bottomEllipseHeight / 2))
            lineTo(topX + topEllipseWidth, topY + (topEllipseHeight / 2))
            quadraticBezierTo(width / 2, topY + topEllipseHeight + (topEllipseHeight / 2), topX, topY + (topEllipseHeight / 2))
        }

        // Cristal Translúcido
        drawPath(path = glassPath, color = Color.White.copy(alpha = 0.1f))
        drawPath(path = glassPath, color = Color.White.copy(alpha = 0.3f), style = Stroke(width = 2.dp.toPx()))

        // Llenado de Agua 3D
        if (waterLevel > 0f) {
            val totalWaterHeight = height - (topEllipseHeight/2) - (bottomEllipseHeight/2)
            val currentWaterHeight = totalWaterHeight * waterLevel
            val waterYTop = height - (bottomEllipseHeight/2) - currentWaterHeight
            val currentWaterWidth = bottomEllipseWidth + ((topEllipseWidth - bottomEllipseWidth) * waterLevel)
            val waterXTop = (width - currentWaterWidth) / 2
            val waterXTopRight = waterXTop + currentWaterWidth

            val waterPath = Path().apply {
                moveTo(waterXTop, waterYTop)
                lineTo(bottomX, bottomY + (bottomEllipseHeight / 2))
                quadraticBezierTo(width / 2, bottomY + bottomEllipseHeight + (bottomEllipseHeight / 2), bottomX + bottomEllipseWidth, bottomY + (bottomEllipseHeight / 2))
                lineTo(waterXTopRight, waterYTop)
                quadraticBezierTo(width / 2, waterYTop + (topEllipseHeight/2), waterXTop, waterYTop)
            }

            drawPath(path = waterPath, brush = Brush.verticalGradient(colors = listOf(cyanGlow.copy(alpha = 0.4f), cyanGlow)))
            // Tapa del agua
            drawOval(color = cyanGlow.copy(alpha = 0.8f), topLeft = androidx.compose.ui.geometry.Offset(waterXTop, waterYTop - (topEllipseHeight/4)), size = androidx.compose.ui.geometry.Size(currentWaterWidth, topEllipseHeight/2))
        }

        // Borde superior
        drawOval(color = Color.White.copy(alpha = 0.4f), topLeft = androidx.compose.ui.geometry.Offset(topX, topY), size = androidx.compose.ui.geometry.Size(topEllipseWidth, topEllipseHeight), style = Stroke(width = 1.5.dp.toPx()))
    }
}