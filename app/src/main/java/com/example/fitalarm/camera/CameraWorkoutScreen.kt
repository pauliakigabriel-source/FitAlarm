package com.example.fitalarm.camera

import android.Manifest
import android.content.pm.PackageManager
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import java.util.concurrent.Executors
import kotlin.math.abs

private val Neon = Color(0xFFB7FF36)

@Composable
fun CameraWorkoutScreen(onFinished: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var reps by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Posicione o corpo inteiro no enquadramento") }
    Column(
        Modifier.fillMaxSize().background(Color(0xFF101410)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("DESAFIO: AGACHAMENTOS", color = Neon, style = MaterialTheme.typography.titleLarge)
        Text("$reps / 10", color = Color.White, style = MaterialTheme.typography.displayMedium)
        Text(status, color = Color.LightGray)
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            AndroidView(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val providerFuture = ProcessCameraProvider.getInstance(ctx)
                    providerFuture.addListener({
                        val provider = providerFuture.get()
                        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                        val detector = PoseDetection.getClient(
                            PoseDetectorOptions.Builder().setDetectorMode(PoseDetectorOptions.STREAM_MODE).build()
                        )
                        val analysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                        val executor = Executors.newSingleThreadExecutor()
                        var wasDown = false
                        analysis.setAnalyzer(executor) { proxy ->
                            val mediaImage = proxy.image
                            if (mediaImage == null) proxy.close() else {
                                val image = InputImage.fromMediaImage(mediaImage, proxy.imageInfo.rotationDegrees)
                                detector.process(image).addOnSuccessListener { pose ->
                                    val down = squatState(pose)
                                    if (down != null) {
                                        if (down && !wasDown) wasDown = true
                                        else if (!down && wasDown) {
                                            wasDown = false
                                            previewView.post {
                                                if (reps < 10) reps++
                                                status = if (reps >= 10) "Desafio concluído!" else "Boa! Continue."
                                            }
                                        }
                                    } else previewView.post {
                                        status = "Não identifiquei suas pernas. Afaste-se um pouco."
                                    }
                                }.addOnCompleteListener { proxy.close() }
                            }
                        }
                        try {
                            provider.unbindAll()
                            provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis)
                        } catch (_: Exception) {
                            status = "Não foi possível iniciar a câmera."
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                }
            )
        } else Text("Permissão da câmera necessária.", color = Color.White)
        if (reps >= 10) {
            Button(onClick = onFinished, colors = ButtonDefaults.buttonColors(containerColor = Neon)) {
                Text("FINALIZAR", color = Color.Black)
            }
        } else Text("Dica: mantenha o corpo inteiro visível e faça o movimento lentamente.", color = Color.Gray)
    }
}

private fun squatState(pose: Pose): Boolean? {
    val hip = pose.getPoseLandmark(com.google.mlkit.vision.pose.PoseLandmark.LEFT_HIP) ?: return null
    val knee = pose.getPoseLandmark(com.google.mlkit.vision.pose.PoseLandmark.LEFT_KNEE) ?: return null
    val ankle = pose.getPoseLandmark(com.google.mlkit.vision.pose.PoseLandmark.LEFT_ANKLE) ?: return null
    val ratio = abs(hip.position.y - knee.position.y) / (abs(knee.position.y - ankle.position.y) + 1f)
    return ratio < 0.72f
}