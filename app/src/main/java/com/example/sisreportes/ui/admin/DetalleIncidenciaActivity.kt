package com.example.sisreportes.ui.admin

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.example.sisreportes.R
import com.example.sisreportes.model.Incidencia
import com.example.sisreportes.repository.IncidenciaRepository
import com.example.sisreportes.utils.ImageUtils
import com.example.sisreportes.utils.NotificationHelper
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetalleIncidenciaActivity : AppCompatActivity() {

    private val incidenciaRepository = IncidenciaRepository()

    // Views
    private lateinit var toolbar: MaterialToolbar
    private lateinit var cardAvisoEliminadoAdmin: MaterialCardView
    private lateinit var tvMotivoEliminadoAdmin: TextView
    private lateinit var btnMarcarEnteradoAlumno: MaterialButton
    private lateinit var tvTitulo: TextView
    private lateinit var tvEdificio: TextView
    private lateinit var tvFecha: TextView
    private lateinit var tvEstatusActual: TextView
    private lateinit var tvPrioridadActual: TextView
    private lateinit var tvDescripcion: TextView
    private lateinit var tvCoordenadas: TextView
    private lateinit var btnVerEnMapa: MaterialButton
    private lateinit var ivFotoOriginal: ImageView
    private lateinit var ivFotoResolucion: ImageView
    private lateinit var tvRespuestaResolucionLabel: TextView
    private lateinit var tvRespuestaResolucion: TextView
    private lateinit var cardGestionAdmin: MaterialCardView
    private lateinit var layoutBotonesFotoResolucion: LinearLayout
    private lateinit var btnTomarFotoResolucion: MaterialButton
    private lateinit var btnGaleriaResolucion: MaterialButton
    private lateinit var etRespuestaResolucion: TextInputEditText
    private lateinit var rgEstatusAdmin: RadioGroup
    private lateinit var rbPendiente: RadioButton
    private lateinit var rbEnProceso: RadioButton
    private lateinit var rbResuelto: RadioButton
    private lateinit var rgPrioridadAdmin: RadioGroup
    private lateinit var rbBajaAdmin: RadioButton
    private lateinit var rbMediaAdmin: RadioButton
    private lateinit var rbAltaAdmin: RadioButton
    private lateinit var btnGuardarCambios: MaterialButton
    private lateinit var btnEliminarReporte: MaterialButton
    private lateinit var progressBar: ProgressBar

    // Intent Extras State
    private var incidenciaId: String = ""
    private var estatusActual: String = ""
    private var prioridadActual: String = ""
    private var fotoResolucionExistente: String = ""
    private var respuestaResolucionExistente: String = ""
    private var motivoEliminacionExistente: String = ""
    private var eliminadoPorAdmin: Boolean = false
    private var isAdminUser: Boolean = true
    private var lat: Double = 0.0
    private var lng: Double = 0.0
    private var edificioNombre: String = ""

    private var selectedResolucionUri: Uri? = null
    private var tempCameraUri: Uri? = null

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedResolucionUri = uri
            ivFotoResolucion.setImageURI(uri)
        }
    }

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
        if (success && tempCameraUri != null) {
            selectedResolucionUri = tempCameraUri
            ivFotoResolucion.setImageURI(tempCameraUri)
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted: Boolean ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_incidencia)

        initViews()
        loadDataFromIntent()
        setupListeners()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        cardAvisoEliminadoAdmin = findViewById(R.id.cardAvisoEliminadoAdmin)
        tvMotivoEliminadoAdmin = findViewById(R.id.tvMotivoEliminadoAdmin)
        btnMarcarEnteradoAlumno = findViewById(R.id.btnMarcarEnteradoAlumno)
        tvTitulo = findViewById(R.id.tvTitulo)
        tvEdificio = findViewById(R.id.tvEdificio)
        tvFecha = findViewById(R.id.tvFecha)
        tvEstatusActual = findViewById(R.id.tvEstatusActual)
        tvPrioridadActual = findViewById(R.id.tvPrioridadActual)
        tvDescripcion = findViewById(R.id.tvDescripcion)
        tvCoordenadas = findViewById(R.id.tvCoordenadas)
        btnVerEnMapa = findViewById(R.id.btnVerEnMapa)
        ivFotoOriginal = findViewById(R.id.ivFotoOriginal)
        ivFotoResolucion = findViewById(R.id.ivFotoResolucion)
        tvRespuestaResolucionLabel = findViewById(R.id.tvRespuestaResolucionLabel)
        tvRespuestaResolucion = findViewById(R.id.tvRespuestaResolucion)
        cardGestionAdmin = findViewById(R.id.cardGestionAdmin)
        layoutBotonesFotoResolucion = findViewById(R.id.layoutBotonesFotoResolucion)
        btnTomarFotoResolucion = findViewById(R.id.btnTomarFotoResolucion)
        btnGaleriaResolucion = findViewById(R.id.btnGaleriaResolucion)
        etRespuestaResolucion = findViewById(R.id.etRespuestaResolucion)
        rgEstatusAdmin = findViewById(R.id.rgEstatusAdmin)
        rbPendiente = findViewById(R.id.rbPendiente)
        rbEnProceso = findViewById(R.id.rbEnProceso)
        rbResuelto = findViewById(R.id.rbResuelto)
        rgPrioridadAdmin = findViewById(R.id.rgPrioridadAdmin)
        rbBajaAdmin = findViewById(R.id.rbBajaAdmin)
        rbMediaAdmin = findViewById(R.id.rbMediaAdmin)
        rbAltaAdmin = findViewById(R.id.rbAltaAdmin)
        btnGuardarCambios = findViewById(R.id.btnGuardarCambios)
        btnEliminarReporte = findViewById(R.id.btnEliminarReporte)
        progressBar = findViewById(R.id.progressBar)

        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun loadDataFromIntent() {
        incidenciaId = intent.getStringExtra("INCIDENCIA_ID") ?: ""
        val titulo = intent.getStringExtra("INCIDENCIA_TITULO") ?: ""
        val descripcion = intent.getStringExtra("INCIDENCIA_DESCRIPCION") ?: ""
        edificioNombre = intent.getStringExtra("INCIDENCIA_EDIFICIO") ?: ""
        estatusActual = intent.getStringExtra("INCIDENCIA_ESTATUS") ?: Incidencia.ESTATUS_PENDIENTE
        prioridadActual = intent.getStringExtra("INCIDENCIA_PRIORIDAD") ?: Incidencia.PRIORIDAD_MEDIA
        val distanciaMetros = intent.getIntExtra("INCIDENCIA_DISTANCIA", 0)
        val fotoUrl = intent.getStringExtra("INCIDENCIA_FOTO") ?: ""
        fotoResolucionExistente = intent.getStringExtra("INCIDENCIA_FOTO_RESOLUCION") ?: ""
        respuestaResolucionExistente = intent.getStringExtra("INCIDENCIA_RESPUESTA_RESOLUCION") ?: ""
        motivoEliminacionExistente = intent.getStringExtra("INCIDENCIA_MOTIVO_ELIMINACION") ?: ""
        eliminadoPorAdmin = intent.getBooleanExtra("INCIDENCIA_ELIMINADO_POR_ADMIN", false)
        val timestamp = intent.getLongExtra("INCIDENCIA_TIMESTAMP", System.currentTimeMillis())
        lat = intent.getDoubleExtra("INCIDENCIA_LAT", 0.0)
        lng = intent.getDoubleExtra("INCIDENCIA_LNG", 0.0)
        isAdminUser = intent.getBooleanExtra("IS_ADMIN", true)

        tvTitulo.text = titulo
        tvEdificio.text = "📍 $edificioNombre"
        tvDescripcion.text = descripcion

        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        tvFecha.text = "Reportado el ${sdf.format(Date(timestamp))}"

        // Verificar si el reporte fue eliminado por Administración
        if (eliminadoPorAdmin || estatusActual == Incidencia.ESTATUS_ELIMINADO) {
            cardAvisoEliminadoAdmin.visibility = View.VISIBLE
            val motivoTxt = if (motivoEliminacionExistente.isNotEmpty()) motivoEliminacionExistente else "Información errónea o duplicada."
            tvMotivoEliminadoAdmin.text = "Motivo de eliminación: $motivoTxt"
        }

        // Formato visual para Estatus
        tvEstatusActual.text = "Estatus: $estatusActual"
        when (estatusActual) {
            Incidencia.ESTATUS_PENDIENTE -> {
                tvEstatusActual.setBackgroundColor(Color.parseColor("#FEE2E2"))
                tvEstatusActual.setTextColor(Color.parseColor("#991B1B"))
            }
            Incidencia.ESTATUS_EN_PROCESO -> {
                tvEstatusActual.setBackgroundColor(Color.parseColor("#FEF3C7"))
                tvEstatusActual.setTextColor(Color.parseColor("#92400E"))
            }
            Incidencia.ESTATUS_RESUELTO -> {
                tvEstatusActual.setBackgroundColor(Color.parseColor("#D1FAE5"))
                tvEstatusActual.setTextColor(Color.parseColor("#065F46"))
            }
            Incidencia.ESTATUS_ELIMINADO -> {
                tvEstatusActual.setBackgroundColor(Color.parseColor("#FEE2E2"))
                tvEstatusActual.setTextColor(Color.parseColor("#991B1B"))
            }
        }

        // Formato visual para Prioridad al lado del Estatus
        tvPrioridadActual.text = "Prioridad: $prioridadActual"
        when (prioridadActual) {
            Incidencia.PRIORIDAD_ALTA -> {
                tvPrioridadActual.setBackgroundColor(Color.parseColor("#FEE2E2"))
                tvPrioridadActual.setTextColor(Color.parseColor("#991B1B"))
            }
            Incidencia.PRIORIDAD_MEDIA -> {
                tvPrioridadActual.setBackgroundColor(Color.parseColor("#FFEDD5"))
                tvPrioridadActual.setTextColor(Color.parseColor("#C2410C"))
            }
            else -> {
                tvPrioridadActual.setBackgroundColor(Color.parseColor("#F3F4F6"))
                tvPrioridadActual.setTextColor(Color.parseColor("#4B5563"))
            }
        }

        if (distanciaMetros > 0) {
            tvCoordenadas.text = "El reporte fue hecho aprox a $distanciaMetros metros del $edificioNombre"
        } else if (lat != 0.0 || lng != 0.0) {
            tvCoordenadas.text = "Ubicación $edificioNombre (GPS validado)"
        } else {
            tvCoordenadas.text = "Ubicación $edificioNombre"
        }

        ImageUtils.cargarImagen(ivFotoOriginal, fotoUrl)

        if (fotoResolucionExistente.isNotEmpty()) {
            ImageUtils.cargarImagen(ivFotoResolucion, fotoResolucionExistente)
        }

        // Desplegar respuesta de resolución si está presente
        if (respuestaResolucionExistente.isNotEmpty()) {
            tvRespuestaResolucionLabel.visibility = View.VISIBLE
            tvRespuestaResolucion.visibility = View.VISIBLE
            tvRespuestaResolucion.text = respuestaResolucionExistente
            etRespuestaResolucion.setText(respuestaResolucionExistente)
        }

        // Configurar selección de RadioButtons para Admin
        when (estatusActual) {
            Incidencia.ESTATUS_PENDIENTE -> rbPendiente.isChecked = true
            Incidencia.ESTATUS_EN_PROCESO -> rbEnProceso.isChecked = true
            Incidencia.ESTATUS_RESUELTO -> rbResuelto.isChecked = true
        }

        when (prioridadActual) {
            Incidencia.PRIORIDAD_BAJA -> rbBajaAdmin.isChecked = true
            Incidencia.PRIORIDAD_ALTA -> rbAltaAdmin.isChecked = true
            else -> rbMediaAdmin.isChecked = true
        }

        // Ocultar controles de admin si el usuario es alumno
        if (!isAdminUser) {
            cardGestionAdmin.visibility = View.GONE
            layoutBotonesFotoResolucion.visibility = View.GONE
        }
    }

    private fun setupListeners() {
        btnVerEnMapa.setOnClickListener {
            if (lat != 0.0 || lng != 0.0) {
                val gmmIntentUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng($edificioNombre)")
                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                mapIntent.setPackage("com.google.android.apps.maps")
                try {
                    startActivity(mapIntent)
                } catch (e: Exception) {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng"))
                    startActivity(browserIntent)
                }
            } else {
                Toast.makeText(this, "Coordenadas no disponibles para este edificio", Toast.LENGTH_SHORT).show()
            }
        }

        btnTomarFotoResolucion.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchCamera()
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        btnGaleriaResolucion.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        btnGuardarCambios.setOnClickListener {
            saveChanges()
        }

        btnEliminarReporte.setOnClickListener {
            confirmAndDeleteReport()
        }

        btnMarcarEnteradoAlumno.setOnClickListener {
            performPermanentDelete()
        }
    }

    private fun launchCamera() {
        val imageFile = File(cacheDir, "resolucion_capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", imageFile)
        tempCameraUri = uri
        cameraLauncher.launch(uri)
    }

    private fun saveChanges() {
        val nuevoEstatus = when (rgEstatusAdmin.checkedRadioButtonId) {
            R.id.rbPendiente -> Incidencia.ESTATUS_PENDIENTE
            R.id.rbEnProceso -> Incidencia.ESTATUS_EN_PROCESO
            R.id.rbResuelto -> Incidencia.ESTATUS_RESUELTO
            else -> estatusActual
        }

        val nuevaPrioridad = when (rgPrioridadAdmin.checkedRadioButtonId) {
            R.id.rbBajaAdmin -> Incidencia.PRIORIDAD_BAJA
            R.id.rbAltaAdmin -> Incidencia.PRIORIDAD_ALTA
            else -> Incidencia.PRIORIDAD_MEDIA
        }

        val nuevaRespuestaTexto = etRespuestaResolucion.text.toString().trim()

        setLoading(true)

        lifecycleScope.launch {
            var urlResolucion: String? = null

            // 1. Si hay una nueva foto de resolución seleccionada, convertirla a Base64 gratis
            if (selectedResolucionUri != null) {
                val base64Resolucion = ImageUtils.uriToBase64(this@DetalleIncidenciaActivity, selectedResolucionUri!!)
                if (base64Resolucion != null) {
                    urlResolucion = base64Resolucion
                } else {
                    setLoading(false)
                    Toast.makeText(this@DetalleIncidenciaActivity, "Error al procesar la foto de resolución", Toast.LENGTH_SHORT).show()
                    return@launch
                }
            }

            // 2. Actualizar estatus, prioridad, foto de resolución y respuesta de texto en Firestore
            val result = incidenciaRepository.actualizarEstatusYPrioridad(
                incidenciaId,
                nuevoEstatus,
                nuevaPrioridad,
                urlResolucion,
                nuevaRespuestaTexto
            )

            setLoading(false)

            result.onSuccess {
                val tituloNotif = "Actualización de Reporte FixITQ"
                val mensajeNotif = "Tu reporte '${tvTitulo.text}' cambió de estatus a: $nuevoEstatus"
                NotificationHelper.mostrarNotificacion(this@DetalleIncidenciaActivity, tituloNotif, mensajeNotif)

                Toast.makeText(this@DetalleIncidenciaActivity, "¡Estatus y respuesta actualizados exitosamente!", Toast.LENGTH_LONG).show()
                finish()
            }.onFailure { e ->
                Toast.makeText(this@DetalleIncidenciaActivity, "Error al actualizar: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun confirmAndDeleteReport() {
        if (isAdminUser) {
            // El Administrador ingresa un motivo para avisar al alumno
            val inputMotivo = EditText(this).apply {
                hint = "Escribe el motivo (ej. Reporte duplicado, prueba)"
                setPadding(32, 24, 32, 24)
            }

            AlertDialog.Builder(this)
                .setTitle("🗑️ Eliminar Reporte por Administración")
                .setMessage("Ingresa el motivo por el cual eliminas este reporte (el alumno verá este mensaje para enterarse):")
                .setView(inputMotivo)
                .setPositiveButton("Eliminar y Notificar") { _, _ ->
                    val motivo = inputMotivo.text.toString().trim()
                    val motivoFinal = if (motivo.isNotEmpty()) motivo else "Información errónea o duplicada."
                    performAdminDelete(motivoFinal)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        } else {
            // El Alumno elimina su propio reporte permanentemente
            AlertDialog.Builder(this)
                .setTitle("🗑️ Eliminar Mi Reporte")
                .setMessage("¿Estás seguro de que deseas eliminar tu reporte permanentemente?")
                .setPositiveButton("Eliminar") { _, _ ->
                    performPermanentDelete()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun performAdminDelete(motivo: String) {
        setLoading(true)
        lifecycleScope.launch {
            val result = incidenciaRepository.marcarEliminadoPorAdmin(incidenciaId, motivo)
            setLoading(false)
            result.onSuccess {
                val tituloNotif = "Aviso de Reporte FixITQ"
                val mensajeNotif = "Tu reporte '${tvTitulo.text}' fue eliminado por Administración. Motivo: $motivo"
                NotificationHelper.mostrarNotificacion(this@DetalleIncidenciaActivity, tituloNotif, mensajeNotif)

                Toast.makeText(this@DetalleIncidenciaActivity, "Reporte marcado como eliminado y notificado al alumno.", Toast.LENGTH_LONG).show()
                finish()
            }.onFailure { e ->
                Toast.makeText(this@DetalleIncidenciaActivity, "Error al eliminar: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun performPermanentDelete() {
        setLoading(true)
        lifecycleScope.launch {
            val result = incidenciaRepository.eliminarIncidencia(incidenciaId)
            setLoading(false)
            result.onSuccess {
                Toast.makeText(this@DetalleIncidenciaActivity, "Reporte quitado permanentemente.", Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure { e ->
                Toast.makeText(this@DetalleIncidenciaActivity, "Error al eliminar: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnGuardarCambios.isEnabled = !isLoading
        btnEliminarReporte.isEnabled = !isLoading
        btnTomarFotoResolucion.isEnabled = !isLoading
        btnGaleriaResolucion.isEnabled = !isLoading
    }
}
