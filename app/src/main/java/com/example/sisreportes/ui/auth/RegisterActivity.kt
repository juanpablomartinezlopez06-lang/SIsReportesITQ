package com.example.sisreportes.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sisreportes.R
import com.example.sisreportes.model.Usuario
import com.example.sisreportes.repository.AuthRepository
import com.example.sisreportes.ui.admin.AdminMainActivity
import com.example.sisreportes.ui.student.AlumnoMainActivity
import com.example.sisreportes.utils.Constants
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private val authRepository = AuthRepository()

    private lateinit var rgTipoUsuario: RadioGroup
    private lateinit var rbRolAlumno: RadioButton
    private lateinit var rbRolDocente: RadioButton

    private lateinit var tilNombre: TextInputLayout
    private lateinit var tilApellidos: TextInputLayout
    private lateinit var tilAreaDocente: TextInputLayout
    private lateinit var layoutCambioCarrera: LinearLayout
    private lateinit var tilNumeroControl: TextInputLayout
    private lateinit var tilNip: TextInputLayout
    private lateinit var tilEmail: TextInputLayout

    private lateinit var etNombre: TextInputEditText
    private lateinit var etApellidos: TextInputEditText
    private lateinit var etAreaDocente: TextInputEditText
    private lateinit var etNumeroControl: TextInputEditText
    private lateinit var etNip: TextInputEditText
    private lateinit var etEmail: TextInputEditText

    private lateinit var rgCambioCarrera: RadioGroup
    private lateinit var rbCambioNo: RadioButton
    private lateinit var rbCambioSi: RadioButton
    private lateinit var btnRegister: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var tvLoginLink: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        rgTipoUsuario = findViewById(R.id.rgTipoUsuario)
        rbRolAlumno = findViewById(R.id.rbRolAlumno)
        rbRolDocente = findViewById(R.id.rbRolDocente)

        tilNombre = findViewById(R.id.tilNombre)
        tilApellidos = findViewById(R.id.tilApellidos)
        tilAreaDocente = findViewById(R.id.tilAreaDocente)
        layoutCambioCarrera = findViewById(R.id.layoutCambioCarrera)
        tilNumeroControl = findViewById(R.id.tilNumeroControl)
        tilNip = findViewById(R.id.tilNip)
        tilEmail = findViewById(R.id.tilEmail)

        etNombre = findViewById(R.id.etNombre)
        etApellidos = findViewById(R.id.etApellidos)
        etAreaDocente = findViewById(R.id.etAreaDocente)
        etNumeroControl = findViewById(R.id.etNumeroControl)
        etNip = findViewById(R.id.etNip)
        etEmail = findViewById(R.id.etEmail)

        rgCambioCarrera = findViewById(R.id.rgCambioCarrera)
        rbCambioNo = findViewById(R.id.rbCambioNo)
        rbCambioSi = findViewById(R.id.rbCambioSi)

        btnRegister = findViewById(R.id.btnRegister)
        progressBar = findViewById(R.id.progressBar)
        tvLoginLink = findViewById(R.id.tvLoginLink)
    }

    private fun setupListeners() {
        rgTipoUsuario.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbRolDocente) {
                layoutCambioCarrera.visibility = View.GONE
                tilNumeroControl.visibility = View.GONE
                tilAreaDocente.visibility = View.VISIBLE
                etEmail.setText("")
            } else {
                layoutCambioCarrera.visibility = View.VISIBLE
                tilNumeroControl.visibility = View.VISIBLE
                tilAreaDocente.visibility = View.GONE
                val numControl = etNumeroControl.text.toString().trim()
                if (numControl.isNotEmpty()) {
                    etEmail.setText("$numControl@itq.edu.mx")
                }
            }
        }

        rgCambioCarrera.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbCambioSi) {
                etNumeroControl.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            } else {
                etNumeroControl.inputType = InputType.TYPE_CLASS_NUMBER
            }
        }

        // Generar correo automáticamente al escribir el Número de Control del Alumno
        etNumeroControl.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (rbRolAlumno.isChecked) {
                    val controlNum = s.toString().trim()
                    if (controlNum.isNotEmpty()) {
                        etEmail.setText("$controlNum@itq.edu.mx")
                    }
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnRegister.setOnClickListener {
            performRegister()
        }

        tvLoginLink.setOnClickListener {
            finish()
        }
    }

    private fun performRegister() {
        val isDocente = rbRolDocente.isChecked
        val nombre = etNombre.text.toString().trim()
        val apellidos = etApellidos.text.toString().trim()
        val areaDocente = etAreaDocente.text.toString().trim()
        val numeroControl = etNumeroControl.text.toString().trim()
        val esCambioCarrera = rbCambioSi.isChecked
        val nip = etNip.text.toString().trim()
        val rawEmail = etEmail.text.toString().trim()

        tilNombre.error = null
        tilApellidos.error = null
        tilAreaDocente.error = null
        tilNumeroControl.error = null
        tilNip.error = null
        tilEmail.error = null

        if (nombre.isEmpty()) {
            tilNombre.error = "Ingresa tu(s) nombre(s)"
            return
        }

        if (apellidos.isEmpty()) {
            tilApellidos.error = "Ingresa tus apellidos"
            return
        }

        if (isDocente) {
            if (areaDocente.isEmpty()) {
                tilAreaDocente.error = "Ingresa tu área o departamento (ej. Sistemas, Inglés)"
                return
            }
        } else {
            // Validación de Número de Control de Alumno (7 a 10 caracteres)
            if (numeroControl.length !in 7..10) {
                tilNumeroControl.error = "El Número de Control debe tener entre 7 y 10 caracteres"
                return
            }

            if (!esCambioCarrera) {
                if (!numeroControl.all { it.isDigit() }) {
                    tilNumeroControl.error = "Sin cambio de carrera solo se aceptan números"
                    return
                }
            } else {
                if (!numeroControl.all { it.isLetterOrDigit() }) {
                    tilNumeroControl.error = "Solo se aceptan letras y números"
                    return
                }
            }
        }

        // Validación de NIP de 3 dígitos
        if (nip.length != 3 || !nip.all { it.isDigit() }) {
            tilNip.error = "El NIP debe ser exactamente de 3 dígitos numéricos"
            return
        }

        if (rawEmail.isEmpty()) {
            tilEmail.error = "Ingresa tu usuario o correo institucional"
            return
        }

        // Construir correo @itq.edu.mx automáticamente si el usuario ingresó solo el identificador/número
        val emailFormatted = if (!rawEmail.contains("@")) {
            "$rawEmail@itq.edu.mx"
        } else {
            rawEmail
        }

        if (!emailFormatted.lowercase().endsWith(Constants.DOMINIO_INSTITUCIONAL)) {
            tilEmail.error = "El correo debe terminar en ${Constants.DOMINIO_INSTITUCIONAL}"
            return
        }

        setLoading(true)

        lifecycleScope.launch {
            val result = if (isDocente) {
                authRepository.registerDocenteUser(
                    nombre = nombre,
                    apellidos = apellidos,
                    areaDocente = areaDocente,
                    correo = emailFormatted,
                    nip = nip
                )
            } else {
                authRepository.registerStudentUser(
                    nombre = nombre,
                    apellidos = apellidos,
                    numeroControl = numeroControl,
                    cambioCarrera = esCambioCarrera,
                    correo = emailFormatted,
                    nip = nip
                )
            }

            setLoading(false)

            result.onSuccess { usuario ->
                val descUser = if (usuario.rol == Usuario.ROL_DOCENTE) "Docente (${usuario.areaDocente})" else "Alumno (${usuario.numeroControl})"
                Toast.makeText(this@RegisterActivity, "¡Cuenta creada exitosamente para $descUser!", Toast.LENGTH_SHORT).show()
                navigateToHome(usuario)
            }.onFailure { exception ->
                val localized = exception.localizedMessage ?: ""
                val mensajeError = when {
                    localized.contains("ya está registrado", ignoreCase = true) -> localized
                    localized.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) ->
                        "⚠️ Configuración requerida: Activa 'Correo electrónico/Contraseña' en Firebase Console (Authentication -> Sign-in method -> Email/Password)."
                    exception is FirebaseAuthUserCollisionException -> "Este correo electrónico ya está registrado en el sistema."
                    localized.contains("network", ignoreCase = true) -> "Error de conexión a internet."
                    else -> localized.ifEmpty { "Error al registrar la cuenta." }
                }
                Toast.makeText(this@RegisterActivity, mensajeError, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun navigateToHome(usuario: Usuario) {
        val intent = if (usuario.rol == Usuario.ROL_ADMIN || usuario.rol == Usuario.ROL_MANTENIMIENTO) {
            Intent(this, AdminMainActivity::class.java)
        } else {
            Intent(this, AlumnoMainActivity::class.java)
        }
        val labelRol = if (usuario.rol == Usuario.ROL_DOCENTE) "Docente (${usuario.areaDocente})" else "Alumno"
        intent.putExtra("USER_NAME", usuario.getNombreCompleto())
        intent.putExtra("USER_ROLE", labelRol)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnRegister.isEnabled = !isLoading
        etNombre.isEnabled = !isLoading
        etApellidos.isEnabled = !isLoading
        etAreaDocente.isEnabled = !isLoading
        etNumeroControl.isEnabled = !isLoading
        etNip.isEnabled = !isLoading
        etEmail.isEnabled = !isLoading
        rgTipoUsuario.isEnabled = !isLoading
        rgCambioCarrera.isEnabled = !isLoading
    }
}
