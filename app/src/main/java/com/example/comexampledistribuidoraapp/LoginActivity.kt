package com.example.comexampledistribuidoraapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        // Si ya hay sesión activa, ir al menú
        Firebase.auth.currentUser?.let {
            startActivity(Intent(this, MenuActivity::class.java))
            finish()
            return
        }

        setContent {
            MaterialTheme {
                LoginScreen(
                    onLoggedIn = {
                        Toast.makeText(this, "Login OK, abriendo menú…", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, MenuActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onLoggedIn: () -> Unit) {
    val auth = Firebase.auth

    var email by rememberSaveable { mutableStateOf("") }
    var pass by rememberSaveable { mutableStateOf("") }
    var showPass by rememberSaveable { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Instituto Profesional AIEP · Educación Online") }) }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = pass,
                onValueChange = { pass = it },
                label = { Text("Contraseña") },
                singleLine = true,
                visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { showPass = !showPass }) {
                        Text(if (showPass) "Ocultar" else "Ver")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Registrar
                Button(onClick = {
                    if (email.isBlank() || pass.length < 6) {
                        status = "Correo inválido o clave < 6"
                        return@Button
                    }
                    auth.createUserWithEmailAndPassword(email, pass)
                        .addOnSuccessListener { res -> status = "Usuario creado: ${res.user?.email}" }
                        .addOnFailureListener { e -> status = "Error al crear: ${e.message}" }
                }) { Text("Registrarme") }

                // Ingresar
                Button(onClick = {
                    if (email.isBlank() || pass.isBlank()) {
                        status = "Completa correo y clave"
                        return@Button
                    }
                    auth.signInWithEmailAndPassword(email, pass)
                        .addOnSuccessListener {
                            status = "Sesión iniciada: ${it.user?.email}"
                            onLoggedIn() // → abre MenuActivity
                        }
                        .addOnFailureListener { e -> status = "Error al iniciar: ${e.message}" }
                }) { Text("Entrar") }
            }

            Spacer(Modifier.height(12.dp))
            status?.let { Text(it) }
        }
    }
}



