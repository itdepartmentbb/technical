package com.example.data

import android.content.Context
import com.example.R
import com.example.model.RequestStatus
import com.example.model.RequestType
import com.example.model.WorkRequest
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class WorkRequestRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google قبل تنفيذ العملية.")
    }

    private suspend fun isOrganizationAdmin(uid: String): Boolean {
        val currentUser = auth.currentUser ?: return false
        if (currentUser.isEmailVerified && currentUser.email == ADMIN_EMAIL) {
            return true
        }
        return try {
            db.collection(ADMINS_COLLECTION).document(uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    fun observeRequests(includeAllForAdmin: Boolean = false): Flow<List<WorkRequest>> = flow {
        val uid = requireUserId()
        val canReadAll = includeAllForAdmin && isOrganizationAdmin(uid)
        val query = if (canReadAll) {
            db.collection(COLLECTION_NAME)
        } else {
            db.collection(COLLECTION_NAME).whereEqualTo("userId", uid)
        }

        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WorkRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, COLLECTION_NAME)
                    }
                    throw error
                }
        )
    }

    suspend fun submitRequest(
        employeeFullName: String,
        departmentName: String,
        requestType: RequestType,
        requestDate: String,
        startTime: String,
        endTime: String,
        reason: String,
        notes: String
    ): Result<String> {
        var docPath = COLLECTION_NAME
        return try {
            val uid = requireUserId()
            val trimmedName = employeeFullName.trim()
            val trimmedDept = departmentName.trim()
            val trimmedReason = reason.trim()
            val trimmedNotes = notes.trim()

            require(trimmedName.length in 2..120) { "الاسم الثلاثي يجب أن يكون بين حرفين و120 حرفاً" }
            require(trimmedDept.length in 2..120) { "اسم الدائرة يجب أن يكون بين حرفين و120 حرفاً" }
            require(DATE_REGEX.matches(requestDate)) { "صيغة التاريخ يجب أن تكون YYYY-MM-DD" }
            require(TIME_REGEX.matches(startTime)) { "صيغة وقت البداية غير صالحة" }
            require(TIME_REGEX.matches(endTime)) { "صيغة وقت النهاية غير صالحة" }
            require(trimmedReason.length in 1..500) { "السبب مطلوب ويجب ألا يتجاوز 500 حرف" }
            require(trimmedNotes.length <= 1000) { "الملاحظات يجب ألا تتجاوز 1000 حرف" }

            val docRef = db.collection(COLLECTION_NAME).document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "employeeFullName" to trimmedName,
                "departmentName" to trimmedDept,
                "requestType" to requestType.name,
                "requestDate" to requestDate,
                "startTime" to startTime,
                "endTime" to endTime,
                "reason" to trimmedReason,
                "notes" to trimmedNotes.takeIf { it.isNotEmpty() },
                "status" to RequestStatus.PENDING_DEPT_HEAD.name,
                "createdByEmail" to auth.currentUser?.email?.take(160),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun reviewByDeptHead(
        requestId: String,
        newStatus: RequestStatus,
        deptHeadNote: String
    ): Result<Unit> {
        val docPath = "$COLLECTION_NAME/$requestId"
        return try {
            requireUserId()
            require(requestId.isNotBlank()) { "معرّف الطلب غير صالح" }
            require(
                newStatus == RequestStatus.PENDING_MANAGER ||
                    newStatus == RequestStatus.APPROVED ||
                    newStatus == RequestStatus.REJECTED
            ) { "حالة المراجعة غير صالحة لرئيس القسم" }

            val trimmedNote = deptHeadNote.trim()
            require(trimmedNote.length <= 500) { "ملاحظة رئيس القسم يجب ألا تتجاوز 500 حرف" }

            val updates = mutableMapOf<String, Any>(
                "status" to newStatus.name,
                "deptHeadReviewedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (trimmedNote.isNotEmpty()) {
                updates["deptHeadNote"] = trimmedNote
            }

            db.collection(COLLECTION_NAME).document(requestId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun reviewByManager(
        requestId: String,
        newStatus: RequestStatus,
        managerNote: String
    ): Result<Unit> {
        val docPath = "$COLLECTION_NAME/$requestId"
        return try {
            requireUserId()
            require(requestId.isNotBlank()) { "معرّف الطلب غير صالح" }
            require(newStatus == RequestStatus.APPROVED || newStatus == RequestStatus.REJECTED) {
                "حالة المراجعة غير صالحة للمدير"
            }

            val trimmedNote = managerNote.trim()
            require(trimmedNote.length <= 500) { "ملاحظة المدير يجب ألا تتجاوز 500 حرف" }

            val updates = mutableMapOf<String, Any>(
                "status" to newStatus.name,
                "managerReviewedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (trimmedNote.isNotEmpty()) {
                updates["managerNote"] = trimmedNote
            }

            db.collection(COLLECTION_NAME).document(requestId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePendingRequest(requestId: String): Result<Unit> {
        val docPath = "$COLLECTION_NAME/$requestId"
        return try {
            requireUserId()
            require(requestId.isNotBlank()) { "معرّف الطلب غير صالح" }
            db.collection(COLLECTION_NAME).document(requestId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val COLLECTION_NAME = "work_requests"
        const val ADMINS_COLLECTION = "admins"
        private const val ADMIN_EMAIL = "itdepartmentbba@gmail.com"
        private val DATE_REGEX = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
        private val TIME_REGEX = Regex("^([01][0-9]|2[0-3]):[0-5][0-9]$")
    }
}
