package com.example.lexiapy.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class LexiaFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Usuario no autenticado en LexIA Paraguay.")

    suspend fun syncUserProfileAndSeedIfNeeded(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val userPath = "users/$uid"
        return try {
            val userDocRef = db.collection("users").document(uid)
            val snapshot = userDocRef.get().await()
            val displayName = user.displayName.orEmpty().ifBlank { "Profesional LexIA" }.take(120)
            val email = user.email.orEmpty().take(200)

            if (!snapshot.exists()) {
                val batch = db.batch()
                val profileData = mapOf(
                    "uid" to uid,
                    "displayName" to displayName,
                    "email" to email,
                    "activePlan" to "explorar",
                    "seededDefaults" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(userDocRef, profileData)

                val expCollection = userDocRef.collection("expedientes")
                val starterExpedientes = listOf(
                    mapOf(
                        "uid" to uid,
                        "numero" to "142/2025",
                        "caratula" to "Banco Continental S.A. c/ Pérez s/ Cobro de Guaraníes",
                        "ultimoProveido" to "Último proveído: 14/11/2025 — Autos para resolver",
                        "juzgado" to "Juzgado 1ª Inst. Civil y Comercial · 4° Turno",
                        "fechaControl" to "Sincronizado",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    mapOf(
                        "uid" to uid,
                        "numero" to "089/2025",
                        "caratula" to "Ministerio Público c/ González s/ Estafa",
                        "ultimoProveido" to "Último proveído: 22/08/2025 — Audiencia preliminar fijada",
                        "juzgado" to "Juzgado Penal de Garantías N° 3 · Capital",
                        "fechaControl" to "Sincronizado",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                starterExpedientes.forEach { expData ->
                    batch.set(expCollection.document(), expData)
                }
                batch.commit().await()
            } else {
                val existing = snapshot.toObject(
                    UserProfileEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (existing != null && (existing.displayName != displayName || existing.email != email)) {
                    userDocRef.update(
                        mapOf(
                            "displayName" to displayName,
                            "email" to email,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorUtils.logFirestoreError(e, OperationType.WRITE, userPath, auth)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfileEntity?> = callbackFlow {
        val path = "users/$userId"
        val registration = db.collection("users")
            .document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    FirestoreErrorUtils.logFirestoreError(error, OperationType.GET, path, auth)
                    close(error)
                    return@addSnapshotListener
                }
                val profile = snapshot?.toObject(
                    UserProfileEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                trySend(profile)
            }
        awaitClose { registration.remove() }
    }

    suspend fun updateActivePlan(planId: String): Result<Unit> {
        val normalizedPlan = if (planId == "pro") "pro" else "explorar"
        return try {
            val uid = requireUserId()
            val path = "users/$uid"
            db.collection("users")
                .document(uid)
                .update(
                    mapOf(
                        "activePlan" to normalizedPlan,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorUtils.logFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}", auth)
            Result.failure(e)
        }
    }

    fun observeExpedientes(userId: String): Flow<List<ExpedienteItem>> = callbackFlow {
        val path = "users/$userId/expedientes"
        val registration = db.collection("users")
            .document(userId)
            .collection("expedientes")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    FirestoreErrorUtils.logFirestoreError(error, OperationType.LIST, path, auth)
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(
                        ExpedienteEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toUiItem()
                }
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    suspend fun addExpediente(
        numero: String,
        caratula: String,
        ultimoProveido: String,
        juzgado: String,
        fechaControl: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val path = "users/$uid/expedientes"
            val payload = mapOf(
                "uid" to uid,
                "numero" to numero.trim().take(80),
                "caratula" to caratula.trim().take(300),
                "ultimoProveido" to ultimoProveido.trim().take(500),
                "juzgado" to juzgado.trim().ifBlank { "Poder Judicial · CSJ" }.take(200),
                "fechaControl" to fechaControl.trim().take(80),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users")
                .document(uid)
                .collection("expedientes")
                .add(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorUtils.logFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/expedientes", auth)
            Result.failure(e)
        }
    }

    suspend fun refreshExpediente(expId: String, fechaControl: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("users")
                .document(uid)
                .collection("expedientes")
                .document(expId)
                .update(
                    mapOf(
                        "fechaControl" to fechaControl.trim().take(80),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorUtils.logFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}/expedientes/$expId", auth)
            Result.failure(e)
        }
    }

    suspend fun removeExpediente(expId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("users")
                .document(uid)
                .collection("expedientes")
                .document(expId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorUtils.logFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/expedientes/$expId", auth)
            Result.failure(e)
        }
    }

    fun observeCalcHistory(userId: String): Flow<List<CalcHistoryItem>> = callbackFlow {
        val path = "users/$userId/calcHistory"
        val registration = db.collection("users")
            .document(userId)
            .collection("calcHistory")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    FirestoreErrorUtils.logFirestoreError(error, OperationType.LIST, path, auth)
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(
                        CalcHistoryEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toUiItem()
                }
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    suspend fun addCalcHistory(modulo: String, resumen: String, fecha: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "uid" to uid,
                "modulo" to modulo.trim().take(80),
                "resumen" to resumen.trim().take(1500),
                "fecha" to fecha.trim().take(60),
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("users")
                .document(uid)
                .collection("calcHistory")
                .add(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorUtils.logFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/calcHistory", auth)
            Result.failure(e)
        }
    }

    suspend fun clearCalcHistory(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val collectionRef = db.collection("users").document(uid).collection("calcHistory")
            val docs = collectionRef.get().await().documents
            docs.chunked(450).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorUtils.logFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/calcHistory", auth)
            Result.failure(e)
        }
    }

    fun observeChatMessages(userId: String): Flow<List<ChatMessageItem>> = callbackFlow {
        val path = "users/$userId/chatMessages"
        val registration = db.collection("users")
            .document(userId)
            .collection("chatMessages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limitToLast(60)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    FirestoreErrorUtils.logFirestoreError(error, OperationType.LIST, path, auth)
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(
                        ChatMessageEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toUiItem()
                }
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    suspend fun saveChatTurn(
        userMessageId: String,
        userText: String,
        assistantMessageId: String,
        assistantText: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val chatCol = db.collection("users").document(uid).collection("chatMessages")
            val batch = db.batch()
            batch.set(
                chatCol.document(userMessageId),
                mapOf(
                    "uid" to uid,
                    "text" to userText.trim().take(16000),
                    "fromUser" to true,
                    "hasError" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                chatCol.document(assistantMessageId),
                mapOf(
                    "uid" to uid,
                    "text" to assistantText.trim().take(16000),
                    "fromUser" to false,
                    "hasError" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorUtils.logFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/chatMessages", auth)
            Result.failure(e)
        }
    }

    suspend fun clearChatHistory(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val chatCol = db.collection("users").document(uid).collection("chatMessages")
            val docs = chatCol.get().await().documents
            docs.chunked(450).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorUtils.logFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/chatMessages", auth)
            Result.failure(e)
        }
    }
}
