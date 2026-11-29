package com.example.sisreportes.service

import com.example.sisreportes.utils.Constants
import com.example.sisreportes.utils.NotificationHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FixITQFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        guardarTokenEnFirestore(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val titulo = remoteMessage.notification?.title ?: remoteMessage.data["title"] ?: "Actualización FixITQ"
        val mensaje = remoteMessage.notification?.body ?: remoteMessage.data["body"] ?: "Se ha actualizado tu reporte."

        NotificationHelper.mostrarNotificacion(applicationContext, titulo, mensaje)
    }

    private fun guardarTokenEnFirestore(token: String) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val db = FirebaseFirestore.getInstance()
        db.collection(Constants.COLECCION_USUARIOS)
            .document(user.uid)
            .update("fcm_token", token)
    }
}
