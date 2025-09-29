package com.example.comexampledistribuidoraapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.database.ktx.getValue
import com.google.firebase.ktx.Firebase
import java.text.DateFormat
import java.util.Date
import kotlin.math.PI

// Modelo para mapear cada punto guardado
data class LocationEntry(
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val timestamp: Long = 0L,
    val provider: String? = null
)

class MenuActivity : ComponentActivity() {

    private val askPerms = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* puedes manejar la respuesta si quieres */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Pide permisos de ubicación
        askPerms.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        setContent {
            MaterialTheme {
                MenuScreen(
                    onSaveGps = { saveCurrentLocation() },
                    onOpenVentas = { startActivity(Intent(this, VentasActivity::class.java)) },
                    onOpenClientes = { startActivity(Intent(this, ClientesActivity::class.java)) },
                    onOpenUsuarios = { startActivity(Intent(this, UsuariosActivity::class.java)) },
                    onSignOut = {
                        Firebase.auth.signOut()
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }

    /** Obtiene la última ubicación conocida del dispositivo y la guarda en Realtime DB */
    private fun saveCurrentLocation() {
        val user = Firebase.auth.currentUser ?: return
        val fused = LocationServices.getFusedLocationProviderClient(this)

        val fineOk = ActivityCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseOk = ActivityCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!fineOk && !coarseOk) return

        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                val ref = Firebase.database.reference
                    .child("locations")
                    .child(user.uid)

                val data = mapOf(
                    "lat" to loc.latitude,
                    "lng" to loc.longitude,
                    "provider" to loc.provider,
                    "timestamp" to System.currentTimeMillis()
                )
                ref.push().setValue(data)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    onSaveGps: () -> Unit,
    onOpenVentas: () -> Unit,
    onOpenClientes: () -> Unit,
    onOpenUsuarios: () -> Unit,
    onSignOut: () -> Unit
) {
    val user = Firebase.auth.currentUser
    val uid = user?.uid

    // Estado con la última ubicación del usuario
    var last by remember { mutableStateOf<LocationEntry?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    // Suscripción a la DB: lee el último punto (mayor timestamp)
    DisposableEffect(uid) {
        if (uid == null) {
            last = null
            error = "Sin sesión"
            onDispose { }
        } else {
            val query = Firebase.database.reference
                .child("locations")
                .child(uid)
                .orderByChild("timestamp")
                .limitToLast(1)

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val lastChild = snapshot.children.firstOrNull()
                    last = lastChild?.getValue<LocationEntry>()
                    error = null
                }

                override fun onCancelled(errorDb: DatabaseError) {
                    error = errorDb.message
                }
            }
            query.addValueEventListener(listener)

            // Limpia el listener cuando se destruye el Composable
            onDispose { query.removeEventListener(listener) }
        }
    }

    val grados = 45.0
    val radianes = grados * PI / 180.0
    val df = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Menú principal") }) }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Usuario: ${user?.email ?: "-"}")
            Text("Ejemplo: $grados° = ${"%.6f".format(radianes)} rad")

            // --- Última ubicación guardada ---
            Divider()
            Text("Última ubicación guardada:", style = MaterialTheme.typography.titleMedium)
            if (last != null) {
                val whenText = if (last!!.timestamp > 0)
                    df.format(Date(last!!.timestamp)) else "—"
                Text("Lat: ${last!!.lat}")
                Text("Lng: ${last!!.lng}")
                Text("Fecha: $whenText")
                last!!.provider?.let { Text("Fuente: $it") }
            } else {
                Text(error ?: "Sin datos aún. Presiona el botón para guardar.")
            }
            Divider()

            // Navegación
            Button(onClick = onOpenVentas, modifier = Modifier.fillMaxWidth()) {
                Text("Ventas")
            }
            Button(onClick = onOpenClientes, modifier = Modifier.fillMaxWidth()) {
                Text("Clientes")
            }
            Button(onClick = onOpenUsuarios, modifier = Modifier.fillMaxWidth()) {
                Text("Usuarios")
            }

            // Acciones
            Spacer(Modifier.height(8.dp))
            Button(onClick = onSaveGps, modifier = Modifier.fillMaxWidth()) {
                Text("Guardar posición GPS en Realtime Database")
            }
            OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                Text("Cerrar sesión")
            }
        }
    }
}




