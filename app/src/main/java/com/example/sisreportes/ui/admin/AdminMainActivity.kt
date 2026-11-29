package com.example.sisreportes.ui.admin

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
import com.example.sisreportes.model.Incidencia
import com.example.sisreportes.repository.AuthRepository
import com.example.sisreportes.repository.IncidenciaRepository
import com.example.sisreportes.ui.adapter.IncidenciaAdapter
import com.example.sisreportes.ui.auth.LoginActivity
import com.example.sisreportes.utils.LocationUtils
import com.example.sisreportes.utils.ThemeHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup
import com.google.android.material.materialswitch.MaterialSwitch
import kotlinx.coroutines.launch

class AdminMainActivity : AppCompatActivity() {

    private val authRepository = AuthRepository()
    private val incidenciaRepository = IncidenciaRepository()

    private lateinit var tvWelcomeUser: TextView
    private lateinit var tvUserRole: TextView
    private lateinit var btnToggleTheme: MaterialButton
    private lateinit var btnLogout: MaterialButton
    private lateinit var switchPermitirFueraCampus: MaterialSwitch
    private lateinit var chipGroupFiltros: ChipGroup
    private lateinit var rvIncidencias: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var progressBar: ProgressBar

    private lateinit var incidenciaAdapter: IncidenciaAdapter
    private var listaCompleta: List<Incidencia> = emptyList()
    private var filtroEstatusActual: String = "Todas"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_main)

        initViews()
        setupRecyclerView()
        setupFilterListeners()
        listenIncidenciasRealtime()
    }

    private fun initViews() {
        tvWelcomeUser = findViewById(R.id.tvWelcomeUser)
        tvUserRole = findViewById(R.id.tvUserRole)
        btnToggleTheme = findViewById(R.id.btnToggleTheme)
        btnLogout = findViewById(R.id.btnLogout)
        switchPermitirFueraCampus = findViewById(R.id.switchPermitirFueraCampus)
        chipGroupFiltros = findViewById(R.id.chipGroupFiltros)
        rvIncidencias = findViewById(R.id.rvIncidencias)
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

        switchPermitirFueraCampus.isChecked = LocationUtils.esModoPruebasFueraCampus(this)
        switchPermitirFueraCampus.setOnCheckedChangeListener { _, isChecked ->
            LocationUtils.setModoPruebasFueraCampus(this, isChecked)
            val msg = if (isChecked) {
                "✅ Activado: Ahora se pueden enviar reportes desde cualquier ubicación"
            } else {
                "📍 Desactivado: Solo se permiten reportes dentro del Campus ITQ"
            }
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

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
                putExtra("IS_ADMIN", true)
            }
            startActivity(intent)
        }

        rvIncidencias.layoutManager = LinearLayoutManager(this)
        rvIncidencias.adapter = incidenciaAdapter
    }

    private fun setupFilterListeners() {
        chipGroupFiltros.setOnCheckedStateChangeListener { _, checkedIds ->
            filtroEstatusActual = when {
                checkedIds.contains(R.id.chipPendientes) -> Incidencia.ESTATUS_PENDIENTE
                checkedIds.contains(R.id.chipEnProceso) -> Incidencia.ESTATUS_EN_PROCESO
                checkedIds.contains(R.id.chipResueltas) -> Incidencia.ESTATUS_RESUELTO
                else -> "Todas"
            }
            aplicarFiltro()
        }
    }

    private fun listenIncidenciasRealtime() {
        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                incidenciaRepository.escucharTodasLasIncidenciasEnTiempoReal().collect { lista ->
                    progressBar.visibility = View.GONE
                    listaCompleta = lista
                    aplicarFiltro()
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                tvEmptyState.visibility = View.VISIBLE
            }
        }
    }

    private fun aplicarFiltro() {
        val listaFiltrada = if (filtroEstatusActual == "Todas") {
            listaCompleta
        } else {
            listaCompleta.filter { it.estatus == filtroEstatusActual }
        }

        incidenciaAdapter.updateData(listaFiltrada)
        tvEmptyState.visibility = if (listaFiltrada.isEmpty()) View.VISIBLE else View.GONE
    }
}
