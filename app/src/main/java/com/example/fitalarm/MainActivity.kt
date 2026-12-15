package com.example.fitalarm

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitalarm.alarm.AlarmScheduler
import com.example.fitalarm.camera.CameraWorkoutScreen

private val Neon = Color(0xFFB7FF36)
private val Dark = Color(0xFF101410)
private val Panel = Color(0xFF1B241B)

class MainActivity : ComponentActivity() {
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val permissions = mutableListOf(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT >= 33) permissions += Manifest.permission.POST_NOTIFICATIONS
        permissionLauncher.launch(permissions.toTypedArray())
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Neon, background = Dark, surface = Panel,
                onPrimary = Dark, onBackground = Color.White, onSurface = Color.White
            )) {
                FitAlarmApp { hour, minute -> AlarmScheduler(this).schedule(hour, minute) }
            }
        }
    }
}

@Composable
private fun FitAlarmApp(onSchedule: (Int, Int) -> Unit) {
    var tab by remember { mutableStateOf(0) }
    var hour by remember { mutableIntStateOf(7) }
    var minute by remember { mutableIntStateOf(0) }
    var showWorkout by remember { mutableStateOf(false) }
    if (showWorkout) {
        CameraWorkoutScreen(onFinished = { showWorkout = false })
        return
    }
    Scaffold(containerColor = Dark, bottomBar = {
        NavigationBar(containerColor = Panel) {
            NavigationBarItem(selected = tab == 0, onClick = { tab = 0 },
                icon = { Icon(Icons.Default.Alarm, null) }, label = { Text("Alarme") })
            NavigationBarItem(selected = tab == 1, onClick = { tab = 1 },
                icon = { Icon(Icons.Default.FitnessCenter, null) }, label = { Text("Treino") })
        }
    }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Text("FIT ALARM", color = Neon, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(if (tab == 0) "Acorde em movimento." else "Seu desafio começa aqui.",
                    color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            if (tab == 0) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(24.dp)) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("PRÓXIMO ALARME", color = Neon, fontWeight = FontWeight.Bold)
                            Text(String.format("%02d:%02d", hour, minute), fontSize = 52.sp,
                                fontWeight = FontWeight.Bold, color = Color.White)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(onClick = {
                                    minute += 5
                                    if (minute >= 60) { minute -= 60; hour = (hour + 1) % 24 }
                                }) { Text("+5 min") }
                                OutlinedButton(onClick = { hour = (hour + 1) % 24 }) { Text("+1 hora") }
                            }
                            Button(onClick = { onSchedule(hour, minute) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Neon)) {
                                Text("ATIVAR ALARME", color = Dark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item {
                    Text("Como funciona", color = Neon, fontWeight = FontWeight.Bold)
                    Text("Quando o alarme tocar, abra o desafio e complete as repetições reconhecidas pela câmera. Este MVP ainda não bloqueia o encerramento do alarme.",
                        color = Color.LightGray)
                }
            } else {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.Videocam, null, tint = Neon, modifier = Modifier.size(34.dp))
                            Text("Desafio de agachamentos", color = Color.White, fontSize = 20.sp,
                                fontWeight = FontWeight.Bold)
                            Text("Faça 10 repetições completas diante da câmera.", color = Color.LightGray)
                            Button(onClick = { showWorkout = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Neon)) {
                                Text("INICIAR DESAFIO", color = Dark)
                            }
                        }
                    }
                }
            }
        }
    }
}