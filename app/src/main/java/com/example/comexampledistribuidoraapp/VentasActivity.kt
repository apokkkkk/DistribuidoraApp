package com.example.comexampledistribuidoraapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class VentasActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { SimpleSectionScreen("Ventas") } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleSectionScreen(titulo: String) {
    Scaffold(topBar = { TopAppBar(title = { Text(titulo) }) }) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Pantalla de $titulo (en construcción)")
        }
    }
}
