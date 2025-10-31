package com.example.corrutina

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.corrutina.ui.theme.CorrutinaTheme
import kotlinx.coroutines.*

class MainActivity : ComponentActivity() {

    private var job: Job? = null  // referencia al trabajo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CorrutinaTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CorrutinaDemo(
                        onStart = { startTask(it) },
                        onCancel = { cancelTask(it) }
                    )
                }
            }
        }
    }

    // --- Función que inicia la tarea ---
    private fun startTask(onUpdate: (String) -> Unit) {
        if (job?.isActive == true) {
            onUpdate("Ya hay una tarea en curso...")
            return
        }

        job = lifecycleScope.launch {
            onUpdate("Cargando... (hilo: ${Thread.currentThread().name})")

            val result = withContext(Dispatchers.IO) {
                println("Ejecutando en hilo: ${Thread.currentThread().name}")
                delay(2000)
                "10 resultados encontrados. (hilo: ${Thread.currentThread().name})"
            }

            onUpdate(result)
        }
    }

    // --- Función que cancela la tarea ---
    private fun cancelTask(onUpdate: (String) -> Unit) {
        job?.cancel()
        onUpdate("Tarea cancelada.")
    }
}

@Composable
fun CorrutinaDemo(
    onStart: ((String) -> Unit) -> Unit,
    onCancel: ((String) -> Unit) -> Unit
) {
    var status by remember { mutableStateOf("Estado: Esperando...") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = status, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(24.dp))
        Row {
            Button(onClick = { onStart { status = it } }) {
                Text("Iniciar tarea")
            }
            Spacer(modifier = Modifier.width(12.dp))
            Button(onClick = { onCancel { status = it } }) {
                Text("Cancelar tarea")
            }
        }
    }
}
