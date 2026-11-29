package com.example.sisreportes.repository

import com.example.sisreportes.model.Usuario
import com.example.sisreportes.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    /**
     * Verifica en Firestore si un Número de Control ya fue registrado por otro estudiante.
     */
    suspend fun esNumeroControlUnico(numeroControl: String): Boolean {
        return try {
            val snapshot = firestore.collection(Constants.COLECCION_USUARIOS)
                .whereEqualTo("numero_control", numeroControl.trim())
                .get()
                .await()
            snapshot.isEmpty
        } catch (e: Exception) {
            true
        }
    }

    /**
     * Registra un nuevo Estudiante con sus datos completos, NIP de 3 dígitos y Número de Control único.
     */
    suspend fun registerStudentUser(
        nombre: String,
        apellidos: String,
        numeroControl: String,
        cambioCarrera: Boolean,
        correo: String,
        nip: String
    ): Result<Usuario> {
        return try {
            val emailFormatted = correo.trim().lowercase()
            if (!emailFormatted.endsWith(Constants.DOMINIO_INSTITUCIONAL)) {
                return Result.failure(IllegalArgumentException("El correo debe pertenecer al dominio ${Constants.DOMINIO_INSTITUCIONAL}"))
            }

            val numControlTrim = numeroControl.trim()
            val isUnique = esNumeroControlUnico(numControlTrim)
            if (!isUnique) {
                return Result.failure(IllegalArgumentException("El Número de Control $numControlTrim ya está registrado por otro usuario."))
            }

            val internalAuthPassword = "${nip.trim()}ITQ!"

            val authResult = try {
                auth.createUserWithEmailAndPassword(emailFormatted, internalAuthPassword).await()
            } catch (e: Exception) {
                auth.signInWithEmailAndPassword(emailFormatted, internalAuthPassword).await()
            }

            val firebaseUser = authResult.user ?: return Result.failure(Exception("Error al crear cuenta en Firebase Auth"))

            val usuario = Usuario(
                uid = firebaseUser.uid,
                nombre = nombre.trim(),
                apellidos = apellidos.trim(),
                numeroControl = numControlTrim,
                cambioCarrera = cambioCarrera,
                correo = emailFormatted,
                nip = nip.trim(),
                rol = Usuario.ROL_ALUMNO,
                fechaRegistro = System.currentTimeMillis()
            )

            firestore.collection(Constants.COLECCION_USUARIOS)
                .document(firebaseUser.uid)
                .set(usuario)
                .await()

            Result.success(usuario)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Registra un nuevo Docente/Maestro con sus datos completos, NIP de 3 dígitos y Área/Departamento.
     */
    suspend fun registerDocenteUser(
        nombre: String,
        apellidos: String,
        areaDocente: String,
        correo: String,
        nip: String
    ): Result<Usuario> {
        return try {
            val emailFormatted = correo.trim().lowercase()
            if (!emailFormatted.endsWith(Constants.DOMINIO_INSTITUCIONAL)) {
                return Result.failure(IllegalArgumentException("El correo debe pertenecer al dominio ${Constants.DOMINIO_INSTITUCIONAL}"))
            }

            val internalAuthPassword = "${nip.trim()}ITQ!"

            val authResult = try {
                auth.createUserWithEmailAndPassword(emailFormatted, internalAuthPassword).await()
            } catch (e: Exception) {
                auth.signInWithEmailAndPassword(emailFormatted, internalAuthPassword).await()
            }

            val firebaseUser = authResult.user ?: return Result.failure(Exception("Error al crear cuenta en Firebase Auth"))

            val usuario = Usuario(
                uid = firebaseUser.uid,
                nombre = nombre.trim(),
                apellidos = apellidos.trim(),
                areaDocente = areaDocente.trim(),
                correo = emailFormatted,
                nip = nip.trim(),
                rol = Usuario.ROL_DOCENTE,
                fechaRegistro = System.currentTimeMillis()
            )

            firestore.collection(Constants.COLECCION_USUARIOS)
                .document(firebaseUser.uid)
                .set(usuario)
                .await()

            Result.success(usuario)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Inicia sesión para un Estudiante o Docente usando su correo institucional y su NIP de 3 dígitos.
     */
    suspend fun loginStudentConNip(correo: String, nip: String): Result<Usuario> {
        return try {
            val emailFormatted = correo.trim().lowercase()
            if (!emailFormatted.endsWith(Constants.DOMINIO_INSTITUCIONAL)) {
                return Result.failure(IllegalArgumentException("El correo debe pertenecer al dominio ${Constants.DOMINIO_INSTITUCIONAL}"))
            }

            val internalAuthPassword = "${nip.trim()}ITQ!"

            val authResult = try {
                auth.signInWithEmailAndPassword(emailFormatted, internalAuthPassword).await()
            } catch (e: Exception) {
                auth.signInWithEmailAndPassword(emailFormatted, nip.trim()).await()
            }

            val firebaseUser = authResult.user ?: return Result.failure(Exception("Error al iniciar sesión"))

            val userProfile = getUserProfile(firebaseUser.uid)
            if (userProfile != null) {
                if (userProfile.nip != nip.trim()) {
                    userProfile.nip = nip.trim()
                    firestore.collection(Constants.COLECCION_USUARIOS)
                        .document(firebaseUser.uid)
                        .update("nip", nip.trim())
                }
                Result.success(userProfile)
            } else {
                val nuevoUsuario = Usuario(
                    uid = firebaseUser.uid,
                    nombre = firebaseUser.displayName ?: "Usuario ITQ",
                    correo = emailFormatted,
                    nip = nip.trim(),
                    rol = Usuario.ROL_ALUMNO
                )
                firestore.collection(Constants.COLECCION_USUARIOS)
                    .document(firebaseUser.uid)
                    .set(nuevoUsuario)
                    .await()
                Result.success(nuevoUsuario)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Inicia sesión en Modo Administración mediante el NIP numérico oficial.
     */
    suspend fun loginAdminConNip(nip: String): Result<Usuario> {
        val nipIngresado = nip.trim()
        if (nipIngresado != Constants.ADMIN_NIP_FIJO) {
            return Result.failure(IllegalArgumentException("NIP de administración incorrecto."))
        }

        val adminEmail = Constants.ADMIN_EMAIL_FIJO
        val adminPassword = Constants.ADMIN_PASSWORD_FIJA

        return try {
            val authResult = try {
                auth.signInWithEmailAndPassword(adminEmail, adminPassword).await()
            } catch (e: Exception) {
                auth.createUserWithEmailAndPassword(adminEmail, adminPassword).await()
            }

            val firebaseUser = authResult.user ?: return Result.failure(Exception("Error al autenticar administrador"))

            val adminUsuario = Usuario(
                uid = firebaseUser.uid,
                nombre = "Administración ITQ",
                correo = adminEmail,
                rol = Usuario.ROL_ADMIN,
                fechaRegistro = System.currentTimeMillis()
            )

            firestore.collection(Constants.COLECCION_USUARIOS)
                .document(firebaseUser.uid)
                .set(adminUsuario)
                .await()

            Result.success(adminUsuario)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserProfile(uid: String): Usuario? {
        return try {
            val snapshot = firestore.collection(Constants.COLECCION_USUARIOS)
                .document(uid)
                .get()
                .await()
            snapshot.toObject(Usuario::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun logout() {
        auth.signOut()
    }
}
