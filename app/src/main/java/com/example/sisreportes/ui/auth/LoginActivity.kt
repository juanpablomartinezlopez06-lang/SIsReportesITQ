package com.example.sisreportes.ui.auth

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Html
import android.text.InputType
import android.view.View
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sisreportes.R
import com.example.sisreportes.model.Usuario
import com.example.sisreportes.repository.AuthRepository
import com.example.sisreportes.ui.admin.AdminMainActivity
import com.example.sisreportes.ui.student.AlumnoMainActivity
import com.example.sisreportes.utils.Constants
import com.example.sisreportes.utils.ThemeHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private val authRepository = AuthRepository()

    private lateinit var tvHeaderTitle: TextView
    private lateinit var tvBienvenido: TextView
    private lateinit var tvSubtitleModo: TextView
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var tvInstruccionCorreo: TextView
    private lateinit var tvNotaTerminacion: TextView
    private lateinit var ibSettings: ImageButton
    private lateinit var tvRegisterLink: TextView

    private var isAdminMode: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        initViews()
        updateUiForCurrentMode()
        checkActiveSession()
        setupListeners()
    }

    private fun initViews() {
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle)
        tvBienvenido = findViewById(R.id.tvBienvenido)
        tvSubtitleModo = findViewById(R.id.tvSubtitleModo)
        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        progressBar = findViewById(R.id.progressBar)
        tvInstruccionCorreo = findViewById(R.id.tvInstruccionCorreo)
        tvNotaTerminacion = findViewById(R.id.tvNotaTerminacion)
        ibSettings = findViewById(R.id.ibSettings)
        tvRegisterLink = findViewById(R.id.tvRegisterLink)
    }

    private fun updateUiForCurrentMode() {
        val isDark = ThemeHelper.isDarkModeEnabled(this)

        val redColor = if (isDark) Color.parseColor("#F87171") else Color.parseColor("#C0392B")
        val blueColor = if (isDark) Color.parseColor("#60A5FA") else Color.parseColor("#1E3A8A")
        val buttonBlue = if (isDark) Color.parseColor("#3B82F6") else Color.parseColor("#2563EB")

        val redHex = if (isDark) "#F87171" else "#C0392B"
        val blueHex = if (isDark) "#60A5FA" else "#1E3A8A"

        tilEmail.error = null
        tilPassword.error = null
        etPassword.setText("")

        if (isAdminMode) {
            // MODO ADMINISTRACIÓN (Correo fijo + NIP numérico privado)
            tvHeaderTitle.setTextColor(redColor)
            tvBienvenido.setTextColor(blueColor)
            tvSubtitleModo.text = "Ingresa como administración"
            tvSubtitleModo.setTextColor(blueColor)

            // Correo oficial de administración
            etEmail.setText(Constants.ADMIN_EMAIL_FIJO)
            etEmail.isEnabled = false
            tilEmail.hint = "Correo Oficial de Administración"

            // Campo NIP Administración
            tilPassword.hint = "Ingresa NIP de Administración"
            etPassword.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD

            // Cajas de texto en borde Rojo
            setInputBoxColor(tilEmail, redColor)
            setInputBoxColor(tilPassword, redColor)

            // Botón principal en Rojo
            btnLogin.backgroundTintList = ColorStateList.valueOf(redColor)
            btnLogin.text = "Ingresar como Admin"

            // Instrucción de correo de administración
            val htmlContent = "Usa el correo oficial <font color='$blueHex'><b>${Constants.ADMIN_EMAIL_FIJO}</b></font>"
            tvInstruccionCorreo.text = Html.fromHtml(htmlContent, Html.FROM_HTML_MODE_LEGACY)

            // Ocultar opción de registro (Registro exclusivo de alumnos)
            tvNotaTerminacion.text = "Acceso reservado para el Departamento de Mantenimiento ITQ"
            tvNotaTerminacion.setTextColor(redColor)
            tvRegisterLink.visibility = View.GONE

        } else {
            // MODO ALUMNO / ESTUDIANTE (NIP 3 dígitos)
            tvHeaderTitle.setTextColor(blueColor)
            tvBienvenido.setTextColor(redColor)
            tvSubtitleModo.text = "Ingresa como alumno"
            tvSubtitleModo.setTextColor(redColor)

            // Habilitar campo de correo para alumno
            etEmail.setText("")
            etEmail.isEnabled = true
            tilEmail.hint = "Correo"

            // NIP de Alumno (3 dígitos numéricos)
            tilPassword.hint = "NIP (3 dígitos)"
            etPassword.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD

            // Cajas de texto en borde Azul
            setInputBoxColor(tilEmail, blueColor)
            setInputBoxColor(tilPassword, blueColor)

            // Botón principal en Azul
            btnLogin.backgroundTintList = ColorStateList.valueOf(buttonBlue)
            btnLogin.text = "Iniciar sesión"

            // Texto de instrucción para número de control
            val htmlContent = "Usa tu <font color='$redHex'><b>numerocontrol</b></font><font color='$blueHex'><b>@itq.edu.mx</b></font>"
            tvInstruccionCorreo.text = Html.fromHtml(htmlContent, Html.FROM_HTML_MODE_LEGACY)

            // Nota y enlace de registro visibles para Alumnos
            tvNotaTerminacion.text = "Debes de crear un correo con la terminacion\n@itq.edu.mx para ingresar"
            tvNotaTerminacion.setTextColor(blueColor)
            tvRegisterLink.visibility = View.VISIBLE
            tvRegisterLink.setTextColor(blueColor)
        }
    }

    private fun setInputBoxColor(til: TextInputLayout, color: Int) {
        til.boxStrokeColor = color
        til.setBoxStrokeColorStateList(ColorStateList.valueOf(color))
        til.setEndIconTintList(ColorStateList.valueOf(color))
    }

    private fun checkActiveSession() {
        val user = authRepository.currentUser
        if (user != null) {
            setLoading(true)
            lifecycleScope.launch {
                val profile = authRepository.getUserProfile(user.uid)
                if (profile != null) {
                    navigateToHome(profile)
                } else {
                    setLoading(false)
                }
            }
        }
    }

    private fun setupListeners() {
        btnLogin.setOnClickListener {
            performLogin()
        }

        tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        ibSettings.setOnClickListener {
            showSettingsDialog()
        }
    }

    private fun showSettingsDialog() {
        val options = arrayOf(
            if (ThemeHelper.isDarkModeEnabled(this)) "☀️ Cambiar a Modo Claro" else "🌙 Cambiar a Modo Oscuro",
            if (isAdminMode) "🎓 Cambiar a Modo Alumno" else "🛠️ Cambiar a Modo Administración"
        )

        AlertDialog.Builder(this)
            .setTitle("⚙️ Ajustes de FixITQ")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> {
                        val currentMode = ThemeHelper.isDarkModeEnabled(this)
                        ThemeHelper.setDarkMode(this, !currentMode)
                    }
                    1 -> {
                        isAdminMode = !isAdminMode
                        updateUiForCurrentMode()
                        val msg = if (isAdminMode) "Modo Administración activado" else "Modo Alumno activado"
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    private fun performLogin() {
        tilEmail.error = null
        tilPassword.error = null

        if (isAdminMode) {
            val nip = etPassword.text.toString().trim()
            if (nip.isEmpty()) {
                tilPassword.error = "Ingresa el NIP de administración"
                return
            }

            setLoading(true)

            lifecycleScope.launch {
                val result = authRepository.loginAdminConNip(nip)
                setLoading(false)

                result.onSuccess { usuario ->
                    Toast.makeText(this@LoginActivity, "¡Acceso concedido a Administración ITQ!", Toast.LENGTH_SHORT).show()
                    navigateToHome(usuario)
                }.onFailure { exception ->
                    tilPassword.error = exception.localizedMessage ?: "NIP incorrecto"
                    Toast.makeText(this@LoginActivity, exception.localizedMessage ?: "NIP incorrecto", Toast.LENGTH_LONG).show()
                }
            }
        } else {
            val rawEmail = etEmail.text.toString().trim()
            val nip = etPassword.text.toString().trim()

            if (rawEmail.isEmpty()) {
                tilEmail.error = "Ingresa tu Número de Control o correo"
                return
            }

            // Construir automáticamente el correo @itq.edu.mx si el usuario ingresó solo su número de control
            val emailFormatted = if (!rawEmail.contains("@")) {
                "$rawEmail@itq.edu.mx"
            } else {
                rawEmail
            }

            if (!emailFormatted.lowercase().endsWith(Constants.DOMINIO_INSTITUCIONAL)) {
                tilEmail.error = "El correo debe terminar en ${Constants.DOMINIO_INSTITUCIONAL}"
                return
            }

            if (nip.isEmpty()) {
                tilPassword.error = "Ingresa tu NIP"
                return
            }

            setLoading(true)

            lifecycleScope.launch {
                val result = authRepository.loginStudentConNip(emailFormatted, nip)
                setLoading(false)

                result.onSuccess { usuario ->
                    Toast.makeText(this@LoginActivity, "¡Bienvenido, ${usuario.getNombreCompleto()}!", Toast.LENGTH_SHORT).show()
                    navigateToHome(usuario)
                }.onFailure { exception ->
                    val localized = exception.localizedMessage ?: ""
                    val mensajeError = when {
                        localized.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) ->
                            "⚠️ Configuración requerida: Activa 'Correo electrónico/Contraseña' en Firebase Console (Authentication -> Sign-in method -> Email/Password)."
                        exception is FirebaseAuthInvalidUserException -> "No existe una cuenta registrada con este correo o número de control."
                        exception is FirebaseAuthInvalidCredentialsException -> "NIP o datos incorrectos. Verifica tu Número de Control y NIP."
                        localized.contains("network", ignoreCase = true) -> "Error de conexión a internet. Inténtalo de nuevo."
                        else -> localized.ifEmpty { "Error al iniciar sesión." }
                    }
                    Toast.makeText(this@LoginActivity, mensajeError, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun navigateToHome(usuario: Usuario) {
        val intent = if (usuario.rol == Usuario.ROL_ADMIN || usuario.rol == Usuario.ROL_MANTENIMIENTO) {
            Intent(this, AdminMainActivity::class.java)
        } else {
            Intent(this, AlumnoMainActivity::class.java)
        }
        intent.putExtra("USER_NAME", usuario.getNombreCompleto())
        intent.putExtra("USER_ROLE", usuario.rol)
        startActivity(intent)
        finish()
    }

    private fun setLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnLogin.isEnabled = !isLoading
        etEmail.isEnabled = !isLoading && !isAdminMode
        etPassword.isEnabled = !isLoading
        ibSettings.isEnabled = !isLoading
    }
}
