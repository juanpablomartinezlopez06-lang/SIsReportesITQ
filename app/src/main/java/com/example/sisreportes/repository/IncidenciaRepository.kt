package com.example.sisreportes.repository

import android.net.Uri
import com.example.sisreportes.model.Incidencia
import com.example.sisreportes.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class IncidenciaRepository {

    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()

    /**
     * Sube una foto a Firebase Storage y retorna su URL de descarga.
     */
    suspend fun subirFoto(imageUri: Uri, incidenciaId: String): Result<String> {
        return try {
            val filename = "${UUID.randomUUID()}.jpg"
            val storageRef = storage.reference
                .child("incidencias")
                .child(incidenciaId)
                .child(filename)

            val uploadTask = storageRef.putFile(imageUri).await()
            val downloadUrl = uploadTask.storage.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sube la evidencia de resolución tomada por el administrador/mantenimiento.
     */
    suspend fun subirFotoResolucion(imageUri: Uri, incidenciaId: String): Result<String> {
        return try {
            val filename = "resolucion_${UUID.randomUUID()}.jpg"
            val storageRef = storage.reference
                .child("incidencias")
                .child(incidenciaId)
                .child(filename)

            val uploadTask = storageRef.putFile(imageUri).await()
            val downloadUrl = uploadTask.storage.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Guarda una nueva incidencia en Cloud Firestore.
     */
    suspend fun crearIncidencia(incidencia: Incidencia): Result<String> {
        return try {
            val docRef = if (incidencia.id.isEmpty()) {
                firestore.collection(Constants.COLECCION_INCIDENCIAS).document()
            } else {
                firestore.collection(Constants.COLECCION_INCIDENCIAS).document(incidencia.id)
            }

            val incidenciaFinal = incidencia.copy(id = docRef.id)
            docRef.set(incidenciaFinal).await()

            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualiza el estatus, la prioridad, la foto de resolución y el texto de respuesta de mantenimiento.
     */
    suspend fun actualizarEstatusYPrioridad(
        incidenciaId: String,
        nuevoEstatus: String,
        nuevaPrioridad: String,
        fotoResolucionUrl: String? = null,
        respuestaResolucion: String? = null
    ): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "estatus" to nuevoEstatus,
                "prioridad" to nuevaPrioridad
            )

            if (!fotoResolucionUrl.isNullOrEmpty()) {
                updates["foto_resolucion"] = fotoResolucionUrl
            }

            if (!respuestaResolucion.isNullOrEmpty()) {
                updates["respuesta_resolucion"] = respuestaResolucion
            }

            firestore.collection(Constants.COLECCION_INCIDENCIAS)
                .document(incidenciaId)
                .update(updates)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Marca un reporte como eliminado por Administración especificando un motivo para notificar al alumno.
     */
    suspend fun marcarEliminadoPorAdmin(incidenciaId: String, motivo: String): Result<Unit> {
        return try {
            val updates = mapOf<String, Any>(
                "estatus" to Incidencia.ESTATUS_ELIMINADO,
                "motivo_eliminacion" to motivo,
                "eliminado_por_admin" to true
            )
            firestore.collection(Constants.COLECCION_INCIDENCIAS)
                .document(incidenciaId)
                .update(updates)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Elimina un reporte de incidencia de Cloud Firestore permanentemente.
     */
    suspend fun eliminarIncidencia(incidenciaId: String): Result<Unit> {
        return try {
            firestore.collection(Constants.COLECCION_INCIDENCIAS)
                .document(incidenciaId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Escucha en tiempo real todas las incidencias (para administradores).
     */
    fun escucharTodasLasIncidenciasEnTiempoReal(): Flow<List<Incidencia>> = callbackFlow {
        val query = firestore.collection(Constants.COLECCION_INCIDENCIAS)

        val registration: ListenerRegistration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }

            if (snapshot != null) {
                try {
                    val lista = snapshot.toObjects(Incidencia::class.java)
                        .sortedByDescending { it.getTimestampLong() }
                    trySend(lista)
                } catch (e: Exception) {
                    trySend(emptyList())
                }
            }
        }

        awaitClose { registration.remove() }
    }

    /**
     * Escucha en tiempo real las incidencias de un usuario específico (para alumnos).
     */
    fun escucharIncidenciasPorUsuarioEnTiempoReal(usuarioId: String): Flow<List<Incidencia>> = callbackFlow {
        val query = firestore.collection(Constants.COLECCION_INCIDENCIAS)
            .whereEqualTo("usuario_id", usuarioId)

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }

            if (snapshot != null) {
                try {
                    val lista = snapshot.toObjects(Incidencia::class.java)
                        .sortedByDescending { it.getTimestampLong() }
                    trySend(lista)
                } catch (e: Exception) {
                    trySend(emptyList())
                }
            }
        }

        awaitClose { registration.remove() }
    }

    /**
     * Genera un nuevo ID para una incidencia.
     */
    fun generarNuevoId(): String {
        return firestore.collection(Constants.COLECCION_INCIDENCIAS).document().id
    }
}
