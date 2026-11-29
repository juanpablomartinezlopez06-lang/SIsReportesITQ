package com.example.sisreportes

import android.app.Application
import com.example.sisreportes.utils.NotificationHelper
import com.example.sisreportes.utils.ThemeHelper
import com.google.firebase.FirebaseApp

class FixITQApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Aplicar preferencia de Modo Claro / Oscuro
        ThemeHelper.applyTheme(this)
        // Inicialización del SDK de Firebase
        FirebaseApp.initializeApp(this)
        // Inicialización de canales de notificación
        NotificationHelper.crearCanalNotificaciones(this)
    }
}
