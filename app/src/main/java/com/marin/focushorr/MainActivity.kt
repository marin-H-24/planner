package com.marin.focushorr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

// MODELOS DE DATOS
data class TaskItem(val name: String, var isChecked: MutableState<Boolean> = mutableStateOf(false))
data class BuyItem(val name: String, val price: String, var isBought: MutableState<Boolean> = mutableStateOf(false))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // ESTADOS GLOBALES
            val taskList = remember { mutableStateListOf(TaskItem("DESPERTAR"), TaskItem("PROYECTO")) }
            val buyList = remember { mutableStateListOf(BuyItem("CAFÉ", "15.000"), BuyItem("PROTES", "120.000")) }
            val waterGlasses = remember { mutableStateListOf<Boolean>().apply { repeat(9) { add(false) } } }
            val yeickoWalks = remember { mutableStateListOf(false, false, false) }

            FocusHorrLayout(taskList, buyList, waterGlasses, yeickoWalks)
        }
    }
}

@Composable
fun FocusHorrLayout(taskList: MutableList<TaskItem>, buyList: MutableList<BuyItem>, waterGlasses: MutableList<Boolean>, yeickoWalks: MutableList<Boolean>) {
    val deepBlue = Color(0xFF0A192F)
    val cyanGlow = Color(0xFF64FFDA)
    val glassWhite = Color(255, 255, 255, 15)

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(deepBlue, Color(0xFF112240)))).padding(16.dp)) {
        Column(modifier = Modifier.fillMaxSize().padding(top = 50.dp)) {

            // --- COSA 1 Y 2: CABECERA ---
            HeaderSection(cyanGlow)

            Spacer(modifier = Modifier.height(20.dp))

            // --- CUERPO PRINCIPAL (Layout dividido como tu boceto) ---
            Row(modifier = Modifier.fillMaxSize()) {

                // COLUMNA IZQUIERDA: CHECKLIST (Cosa 3)
                // COLUMNA IZQUIERDA: CHECKLIST
                Column(modifier = Modifier.weight(0.5f).fillMaxHeight()) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        itemsIndexed(taskList) { _, task ->
                            Row(modifier = Modifier.fillMaxWidth().height(45.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Nombre de la tarea
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(24.dp)).background(glassWhite).padding(start = 15.dp), contentAlignment = Alignment.CenterStart) {
                                    Text(task.name, color = Color.White, fontSize = 12.sp)
                                }
                                // Casilla de chulito independiente (como tu dibujo)
                                Box(
                                    modifier = Modifier.width(45.dp).fillMaxHeight().clip(RoundedCornerShape(24.dp)).background(glassWhite)
                                        .clickable { task.isChecked.value = !task.isChecked.value },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (task.isChecked.value) Text("✓", color = cyanGlow, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        // BOTÓN +
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(45.dp).clip(RoundedCornerShape(24.dp)).border(1.dp, Color.White.copy(0.3f), RoundedCornerShape(24.dp)).clickable { /* Acción + */ },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+", color = Color.White, fontSize = 20.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // COLUMNA DERECHA: WIDGETS (Cosa 4, 5, 6, 7)
                // --- COLUMNA DERECHA: WIDGETS ---
                Column(modifier = Modifier.weight(0.5f).fillMaxHeight()) {
                    // COSA 4: FILOSOFÍA DIARIA
                    Text("FILOSOFÍA", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(glassWhite)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "\"La disciplina es el puente entre metas y logros.\"",
                            color = cyanGlow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Light,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // COSA 7: TO-COMPRAR
                    Text("TO-COMPRAR", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(glassWhite)
                            .padding(12.dp)
                    ) {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Usamos los datos de buyList que definimos antes
                            itemsIndexed(buyList) { _, item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Círculo de compra
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(RoundedCornerShape(50.dp))
                                            .border(1.dp, cyanGlow, RoundedCornerShape(50.dp))
                                            .background(if (item.isBought.value) cyanGlow else Color.Transparent)
                                            .clickable { item.isBought.value = !item.isBought.value }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(item.name, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                    Text("${item.price} COP", color = cyanGlow.copy(0.7f), fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // AQUÍ EMPIEZA LO QUE YA PEGASTE (HIDRATACIÓN Y YEICKO)
                    // COSA 5: HIDRATACIÓN
                    Text("HIDRATACIÓN", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(glassWhite).padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(3) { r ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    repeat(3) { c ->
                                        val idx = r * 3 + c
                                        Box(
                                            modifier = Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(12.dp))
                                                .background(if (waterGlasses[idx]) cyanGlow else Color.White.copy(0.05f))
                                                .clickable { waterGlasses[idx] = !waterGlasses[idx] },
                                            contentAlignment = Alignment.Center
                                        ) { if (waterGlasses[idx]) Text("💧", fontSize = 14.sp) }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // COSA 6: YEICKO
                    val allWalksDone = yeickoWalks.all { it }
                    Text("JEICKO", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(glassWhite)
                            .border(1.dp, if (allWalksDone) cyanGlow.copy(0.5f) else Color.Transparent, RoundedCornerShape(24.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("PROTOCOL", color = if(allWalksDone) cyanGlow else Color.White.copy(0.5f), fontSize = 10.sp)
                                Box(modifier = Modifier.size(20.dp).clip(RoundedCornerShape(50.dp)).background(if (allWalksDone) cyanGlow else Color.White.copy(0.1f)), contentAlignment = Alignment.Center) {
                                    if (allWalksDone) Text("✓", color = Color(0xFF0A192F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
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
                }
            }
        }
    }
}

@Composable
fun HeaderSection(cyanGlow: Color) {
    val sdf = SimpleDateFormat("dd / MMM / yyyy", Locale.getDefault())
    val glassWhite = Color(255, 255, 255, 20)

    Row(
        modifier = Modifier.fillMaxWidth().height(60.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // COSA 1: FECHA
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp)) // Radio iPhone
                .background(glassWhite),
            contentAlignment = Alignment.Center
        ) {
            Text(text = sdf.format(Date()).uppercase(), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.width(12.dp))

        // COSA 2: PROGRESO (Alineada y del mismo tamaño visual)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .background(glassWhite)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(50.dp)).background(Color.DarkGray)) {
                    Box(modifier = Modifier.fillMaxWidth(0.7f).fillMaxHeight().background(cyanGlow))
                }
                Text(" 70%", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}