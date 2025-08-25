package com.example.pushtestapp;

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import android.util.Log
class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "MyFirebaseMessagingService"
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        // Maneja el mensaje de FCM aquí.
        // Puedes acceder a los datos del mensaje con remoteMessage.data
        // o a la notificación con remoteMessage.notification
        Log.d("FCM", "From: ${remoteMessage.from}")

        // Check if message contains a data payload.
        remoteMessage.data.isNotEmpty().let {
            Log.d("FCM", "Message data payload: " + remoteMessage.data)
            // Procesa los datos aquí, por ejemplo, mostrando una notificación
        }

        // Check if message contains a notification payload.
        remoteMessage.notification?.let {
            Log.d("FCM", "Message Notification Body: ${it.body}")
            // Muestra la notificación aquí si la app está en primer plano
        }
    }

    override fun onNewToken(token: String) {
        // Se llama cuando se genera un nuevo token de registro o se actualiza.
        Log.d("FCM", "Refreshed token: $token")
        // Envía este token a tu servidor si necesitas enviar notificaciones específicas a este dispositivo.
    }
}
