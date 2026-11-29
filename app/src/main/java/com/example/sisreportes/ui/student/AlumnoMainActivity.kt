package com.example.sisreportes.ui.student

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sisreportes.R
import com.example.sisreportes.repository.AuthRepository
import com.example.sisreportes.repository.IncidenciaRepository
import com.example.sisreportes.ui.adapter.IncidenciaAdapter
import com.example.sisreportes.ui.admin.DetalleIncidenciaActivity
import com.example.sisreportes.ui.auth.LoginActivity
import com.example.sisreportes.utils.ThemeHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class AlumnoMainActivity : AppCompatActivity() {

    private val authRepository = AuthRepository()
    private val incidenciaRepository = IncidenciaRepository()

    private lateinit var tvWelcomeUser: TextView
    private lateinit var tvUserRole: TextView
    private lateinit var btnToggleTheme: MaterialButton
    private lateinit var btnCrearReporte: MaterialButton
    private lateinit var btnLogout: MaterialButton
    private lateinit var fabCrearReporte: FloatingActionButton
    private lateinit var rvMisIncidencias: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var progressBar: ProgressBar

    private lateinit var incidenciaAdapter: IncidenciaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alumno_main)

        initViews()
        setupRecyclerView()
        listenMisIncidenciasRealtime()
    }

    private fun initViews() {
        tvWelcomeUser = findViewById(R.id.tvWelcomeUser)
        tvUserRole = findViewById(R.id.tvUserRole)
        btnToggleTheme = findViewById(R.id.btnToggleTheme)
        btnCrearReporte = findViewById(R.id.btnCrearReporte)
        btnLogout = findViewById(R.id.btnLogout)
        fabCrearReporte = findViewById(R.id.fabCrearReporte)
        rvMisIncidencias = findViewById(R.id.rvMisIncidencias)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        progressBar = findViewById(R.id.progressBar)

        val userName = intent.getStringExtra("USER_NAME")
        if (!userName.isNullOrEmpty()) {
            tvWelcomeUser.text = "Hola, $userName"
        }

        val userRole = intent.getStringExtra("USER_ROLE")
        if (!userRole.isNullOrEmpty()) {
            tvUserRole.text = "Rol: $userRole (@itq.edu.mx)"
        }

        btnToggleTheme.setOnClickListener {
            val isDark = ThemeHelper.isDarkModeEnabled(this)
            ThemeHelper.setDarkMode(this, !isDark)
        }

        val openCrearReporte = {
            startActivity(Intent(this, CrearIncidenciaActivity::class.java))
        }

        btnCrearReporte.setOnClickListener { openCrearReporte() }
        fabCrearReporte.setOnClickListener { openCrearReporte() }

        btnLogout.setOnClickListener {
            authRepository.logout()
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun setupRecyclerView() {
        incidenciaAdapter = IncidenciaAdapter { incidencia ->
            val intent = Intent(this, DetalleIncidenciaActivity::class.java).apply {
                putExtra("INCIDENCIA_ID", incidencia.id)
                putExtra("INCIDENCIA_TITULO", incidencia.titulo)
                putExtra("INCIDENCIA_DESCRIPCION", incidencia.descripcion)
                putExtra("INCIDENCIA_EDIFICIO", incidencia.edificio)
                putExtra("INCIDENCIA_ESTATUS", incidencia.estatus)
                putExtra("INCIDENCIA_PRIORIDAD", incidencia.prioridad)
                putExtra("INCIDENCIA_DISTANCIA", incidencia.distanciaAproxMetros)
                putExtra("INCIDENCIA_FOTO", incidencia.fotos.firstOrNull() ?: "")
                putExtra("INCIDENCIA_FOTO_RESOLUCION", incidencia.fotoResolucion)
                putExtra("INCIDENCIA_RESPUESTA_RESOLUCION", incidencia.respuestaResolucion)
                putExtra("INCIDENCIA_MOTIVO_ELIMINACION", incidencia.motivoEliminacion)
                putExtra("INCIDENCIA_ELIMINADO_POR_ADMIN", incidencia.eliminadoPorAdmin)
                putExtra("INCIDENCIA_TIMESTAMP", incidencia.getTimestampLong())
                putExtra("INCIDENCIA_LAT", incidencia.ubicacion?.latitude ?: 0.0)
                putExtra("INCIDENCIA_LNG", incidencia.ubicacion?.longitude ?: 0.0)
                putExtra("IS_ADMIN", false)
            }
            startActivity(intent)
        }

        rvMisIncidencias.layoutManager = LinearLayoutManager(this)
        rvMisIncidencias.adapter = incidenciaAdapter
    }

    private fun listenMisIncidenciasRealtime() {
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                incidenciaRepository.escucharIncidenciasPorUsuarioEnTiempoReal(currentUid).collect { lista ->
                    progressBar.visibility = View.GONE
                    incidenciaAdapter.updateData(lista)
                    tvEmptyState.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                tvEmptyState.visibility = View.VISIBLE
            }
        }
    }
}
