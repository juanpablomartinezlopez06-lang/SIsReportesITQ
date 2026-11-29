package com.example.sisreportes.ui.student

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.example.sisreportes.R
import com.example.sisreportes.model.Incidencia
import com.example.sisreportes.repository.IncidenciaRepository
import com.example.sisreportes.utils.EdificiosData
import com.example.sisreportes.utils.ImageUtils
import com.example.sisreportes.utils.LocationUtils
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.GeoPoint
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

class CrearIncidenciaActivity : AppCompatActivity() {

    private val incidenciaRepository = IncidenciaRepository()
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Views
    private lateinit var toolbar: MaterialToolbar
    private lateinit var tilTitulo: TextInputLayout
    private lateinit var tilEdificio: TextInputLayout
    private lateinit var tilDescripcion: TextInputLayout
    private lateinit var etTitulo: TextInputEditText
    private lateinit var actvEdificio: AutoCompleteTextView
    private lateinit var etDescripcion: TextInputEditText
    private lateinit var rgPrioridad: RadioGroup
    private lateinit var rbBaja: RadioButton
    private lateinit var rbMedia: RadioButton
    private lateinit var rbAlta: RadioButton
    private lateinit var rgCampus: RadioGroup
    private lateinit var rbCampusCentro: RadioButton
    private lateinit var rbCampusNorte: RadioButton
    private lateinit var ivPreviewFoto: ImageView
    private lateinit var btnTomarFoto: MaterialButton
    private lateinit var btnGaleriaFoto: MaterialButton
    private lateinit var tvUbicacionStatus: TextView
    private lateinit var btnObtenerUbicacion: MaterialButton
    private lateinit var btnEnviarReporte: MaterialButton
    private lateinit var progressBar: ProgressBar

    // Estado local efímero
    private var selectedImageUri: Uri? = null
    private var tempCameraUri: Uri? = null
    private var currentLocation: Location? = null
    private var isWithinCampus: Boolean = false

    // Launchers para permisos y captura de medios
    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            ivPreviewFoto.setImageURI(uri)
        }
    }

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
        if (success && tempCameraUri != null) {
            selectedImageUri = tempCameraUri
            ivPreviewFoto.setImageURI(tempCameraUri)
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted: Boolean ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineLocationGranted || coarseLocationGranted) {
            fetchGPSLocation()
        } else {
            tvUbicacionStatus.text = "❌ Permiso de ubicación denegado. Se requiere GPS para reportar."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crear_incidencia)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        initViews()
        setupDropdownEdificios()
        setupListeners()
        requestLocationAndFetch()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        tilTitulo = findViewById(R.id.tilTitulo)
        tilEdificio = findViewById(R.id.tilEdificio)
        tilDescripcion = findViewById(R.id.tilDescripcion)
        etTitulo = findViewById(R.id.etTitulo)
        actvEdificio = findViewById(R.id.actvEdificio)
        etDescripcion = findViewById(R.id.etDescripcion)
        rgPrioridad = findViewById(R.id.rgPrioridad)
        rbBaja = findViewById(R.id.rbBaja)
        rbMedia = findViewById(R.id.rbMedia)
        rbAlta = findViewById(R.id.rbAlta)
        rgCampus = findViewById(R.id.rgCampus)
        rbCampusCentro = findViewById(R.id.rbCampusCentro)
        rbCampusNorte = findViewById(R.id.rbCampusNorte)
        ivPreviewFoto = findViewById(R.id.ivPreviewFoto)
        btnTomarFoto = findViewById(R.id.btnTomarFoto)
        btnGaleriaFoto = findViewById(R.id.btnGaleriaFoto)
        tvUbicacionStatus = findViewById(R.id.tvUbicacionStatus)
        btnObtenerUbicacion = findViewById(R.id.btnObtenerUbicacion)
        btnEnviarReporte = findViewById(R.id.btnEnviarReporte)
        progressBar = findViewById(R.id.progressBar)

        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupDropdownEdificios() {
        val edificiosNombres = EdificiosData.obtenerNombresEdificios()
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, edificiosNombres)
        actvEdificio.setAdapter(adapter)
    }

    private fun setupListeners() {
        btnTomarFoto.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchCamera()
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        btnGaleriaFoto.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        btnObtenerUbicacion.setOnClickListener {
            requestLocationAndFetch()
        }

        btnEnviarReporte.setOnClickListener {
            submitReport()
        }
    }

    private fun launchCamera() {
        val imageFile = File(cacheDir, "camera_capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", imageFile)
        tempCameraUri = uri
        cameraLauncher.launch(uri)
    }

    private fun requestLocationAndFetch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        ) {
            fetchGPSLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchGPSLocation() {
        tvUbicacionStatus.text = "⏳ Obteniendo ubicación GPS actual..."

        val cancellationTokenSource = CancellationTokenSource()
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        ).addOnSuccessListener { location: Location? ->
            if (location != null) {
                currentLocation = location
                isWithinCampus = LocationUtils.estaDentroDelCampus(this@CrearIncidenciaActivity, location.latitude, location.longitude)
                tvUbicacionStatus.text = LocationUtils.obtenerMensajeUbicacion(this@CrearIncidenciaActivity, location.latitude, location.longitude)
            } else {
                fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc: Location? ->
                    if (lastLoc != null) {
                        currentLocation = lastLoc
                        isWithinCampus = LocationUtils.estaDentroDelCampus(this@CrearIncidenciaActivity, lastLoc.latitude, lastLoc.longitude)
                        tvUbicacionStatus.text = LocationUtils.obtenerMensajeUbicacion(this@CrearIncidenciaActivity, lastLoc.latitude, lastLoc.longitude)
                    } else {
                        tvUbicacionStatus.text = "⚠️ No se pudo obtener señal GPS. Intenta de nuevo en un área despejada."
                    }
                }
            }
        }.addOnFailureListener {
            tvUbicacionStatus.text = "❌ Error al obtener ubicación GPS: ${it.localizedMessage}"
        }
    }

    private fun submitReport() {
        val titulo = etTitulo.text.toString().trim()
        val edificioNombre = actvEdificio.text.toString().trim()
        val descripcion = etDescripcion.text.toString().trim()

        tilTitulo.error = null
        tilEdificio.error = null
        tilDescripcion.error = null

        if (titulo.isEmpty()) {
            tilTitulo.error = "Ingresa un título para el reporte"
            return
        }

        if (edificioNombre.isEmpty()) {
            tilEdificio.error = "Selecciona o escribe el edificio de la falla"
            return
        }

        if (descripcion.isEmpty()) {
            tilDescripcion.error = "Ingresa una descripción de la falla"
            return
        }

        if (selectedImageUri == null) {
            Toast.makeText(this, "Adjunta una foto como evidencia de la falla", Toast.LENGTH_LONG).show()
            return
        }

        // 1. Obtener ubicación GPS efímera del usuario al presionar 'Enviar'
        val localUserGps = currentLocation
        if (localUserGps == null) {
            Toast.makeText(this, "Esperando señal GPS para ubicar el reporte", Toast.LENGTH_SHORT).show()
            requestLocationAndFetch()
            return
        }

        if (!isWithinCampus) {
            Toast.makeText(
                this,
                "⚠️ Debes encontrarte físicamente dentro del campus del ITQ para emitir un reporte.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // 2. Obtener coordenadas del edificio seleccionado
        val edificioInfo = EdificiosData.buscarEdificio(edificioNombre)
            ?: EdificiosData.LISTA_EDIFICIOS[0]

        val edificioLoc = Location("").apply {
            latitude = edificioInfo.latitud
            longitude = edificioInfo.longitud
        }

        // 3. Calcular la distancia en línea recta (en metros) usando distanceTo() entre GPS actual y el edificio
        val distanciaMetrosEntero: Int = localUserGps.distanceTo(edificioLoc).roundToInt()

        // 4. PRIVACIDAD ESTRICTA (Datos efímeros):
        // Las coordenadas exactas del alumno NUNCA se guardan en la base de datos.
        // Se guarda sólo la ubicación fija del edificio y el entero 'distanciaAproxMetros'.
        val ubicacionEdificioGeoPoint = GeoPoint(edificioInfo.latitud, edificioInfo.longitud)

        val prioridadSelected = when (rgPrioridad.checkedRadioButtonId) {
            R.id.rbBaja -> Incidencia.PRIORIDAD_BAJA
            R.id.rbAlta -> Incidencia.PRIORIDAD_ALTA
            else -> Incidencia.PRIORIDAD_MEDIA
        }

        val campusSelected = if (rbCampusNorte.isChecked) "Campus Norte" else "Campus Centro"
        val currentUser = FirebaseAuth.getInstance().currentUser
        val userId = currentUser?.uid ?: ""

        setLoading(true)

        lifecycleScope.launch {
            val incidenciaId = incidenciaRepository.generarNuevoId()

            // Convertir la foto a Base64 para guardarla gratis en Firestore
            val base64Foto = ImageUtils.uriToBase64(this@CrearIncidenciaActivity, selectedImageUri!!)
            if (base64Foto == null) {
                setLoading(false)
                Toast.makeText(this@CrearIncidenciaActivity, "Error al procesar la imagen seleccionada", Toast.LENGTH_SHORT).show()
                return@launch
            }

            // Crear documento en Firestore (Sin guardar las coordenadas privadas del alumno)
            val nuevaIncidencia = Incidencia(
                id = incidenciaId,
                titulo = titulo,
                descripcion = descripcion,
                edificio = edificioInfo.nombre,
                campus = campusSelected,
                distanciaAproxMetros = distanciaMetrosEntero,
                ubicacion = ubicacionEdificioGeoPoint,
                fotos = listOf(base64Foto),
                estatus = Incidencia.ESTATUS_PENDIENTE,
                usuarioId = userId,
                timestamp = System.currentTimeMillis(),
                prioridad = prioridadSelected,
                fotoResolucion = ""
            )

            val firestoreResult = incidenciaRepository.crearIncidencia(nuevaIncidencia)

            setLoading(false)

            firestoreResult.onSuccess {
                val mensajeNotif = "El reporte fue hecho aprox a $distanciaMetrosEntero metros del ${edificioInfo.nombre}"
                Toast.makeText(
                    this@CrearIncidenciaActivity,
                    "¡Reporte enviado exitosamente!\n$mensajeNotif",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }.onFailure { e ->
                Toast.makeText(this@CrearIncidenciaActivity, "Error al guardar reporte: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnEnviarReporte.isEnabled = !isLoading
        btnTomarFoto.isEnabled = !isLoading
        btnGaleriaFoto.isEnabled = !isLoading
        btnObtenerUbicacion.isEnabled = !isLoading
        etTitulo.isEnabled = !isLoading
        actvEdificio.isEnabled = !isLoading
        etDescripcion.isEnabled = !isLoading
    }
}
