package com.example.pushtestapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.pushtestapp.ui.theme.PushTestAppTheme
import com.google.firebase.messaging.FirebaseMessaging
import android.util.Log
import com.google.android.gms.tasks.Task
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.util.UUID
import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

private const val TAG = "MainActivity"
private var globalServerUrl: String = ""

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PushTestAppTheme {
                val serverUrl = remember { mutableStateOf("") }
                val registeredServer = remember { mutableStateOf(globalServerUrl) }
                val fcmToken = remember { mutableStateOf("") }
                val context = LocalContext.current

                // Recupera el token cuando la pantalla se crea
                // Solo si aún no lo tienes
                if (fcmToken.value.isEmpty()) {
                    FirebaseMessaging.getInstance().token.addOnCompleteListener { task: Task<String> ->
                        if (task.isSuccessful) {
                            fcmToken.value = task.result ?: ""
                        }
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Push Notification Test App",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        OutlinedTextField(
                            value = serverUrl.value,
                            onValueChange = { serverUrl.value = it },
                            label = { Text("Server (e.g. https://yourserver.com)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .height(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                registeredServer.value = serverUrl.value
                                globalServerUrl = serverUrl.value
                                Log.d(TAG, "Server configured: ${serverUrl.value}")
                                Toast.makeText(
                                    context,
                                    "Server configured: ${serverUrl.value}",
                                    Toast.LENGTH_SHORT
                                ).show()
                                sendTokenToServer(fcmToken.value, context)
                            },
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth()
                        ) {
                            Text("Save server")
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "Registered server: ${registeredServer.value}",
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "FCM Token: ${fcmToken.value}",
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
        // Llama a la función para recuperar el token de FCM cuando la Activity se crea
        retrieveAndRegisterFCMToken(applicationContext)
    }
}

/**
 * Recupera el token de registro de FCM y realiza una acción con él,
 * como enviarlo a un servidor.
 */
private fun retrieveAndRegisterFCMToken(context: Context) {
    FirebaseMessaging.getInstance().token.addOnCompleteListener { task: Task<String> ->
        if (!task.isSuccessful) {
            Log.w(TAG, "Fetching FCM registration token failed", task.exception)
        } else {
            // Obtener el nuevo token de registro de FCM
            val token = task.result

            // Log del token (para fines de depuración)
            Log.d(TAG, "FCM Registration Token: $token")

            // Aquí es donde típicamente enviarías este token a tu propio backend.
            sendTokenToServer(token, context)
        }
    }
}

/**
 * Función para enviar el token de FCM al servidor.
 */
private fun sendTokenToServer(token: String?, context: Context) {
    if (token == null || globalServerUrl.isBlank()) {
        Log.e(TAG, "FCM token or server URL is null/blank, cannot send to server.")
        return
    }

    val userId = UUID.fromString("0198e093-3d38-7e8f-91af-95bf3d047a29").toString() // Hardcoded UUID

    val url = "${globalServerUrl.trim().removeSuffix("/")}/api/Notifications/register-token"

    val jsonBody = JSONObject().apply {
        put("UserId", userId)
        put("DeviceToken", token)
    }

    val request = JsonObjectRequest(
        Request.Method.POST,
        url,
        jsonBody,
        { response ->
            Log.i(TAG, "Token enviado exitosamente: $response")
        },
        { error ->
            Log.e(TAG, "Error enviando token: ${error.message}")
        }
    )

    // Usa el contexto de la Activity para la RequestQueue
    Volley.newRequestQueue(context).add(request)
}
