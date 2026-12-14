package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.WorkRequestRepository
import com.example.model.RequestStatus
import com.example.model.RequestType
import com.example.model.WorkRequest
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ActionState(
    val isSubmitting: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class WorkRequestsViewModel(
    private val repository: WorkRequestRepository,
    val currentUserId: String,
    val userEmail: String?,
    val isEmailVerified: Boolean
) : ViewModel() {

    val isOrganizationAdmin: Boolean =
        isEmailVerified && userEmail.equals("itdepartmentbba@gmail.com", ignoreCase = true)

    val requestsState: StateFlow<UiState<List<WorkRequest>>> =
        repository.observeRequests(includeAllForAdmin = isOrganizationAdmin)
            .map<List<WorkRequest>, UiState<List<WorkRequest>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing work requests", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل الطلبات من الخادم"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _actionState = MutableStateFlow(ActionState())
    val actionState: StateFlow<ActionState> = _actionState.asStateFlow()

    fun clearFeedback() {
        _actionState.value = _actionState.value.copy(
            successMessage = null,
            errorMessage = null
        )
    }

    fun submitRequest(
        employeeFullName: String,
        departmentName: String,
        requestType: RequestType,
        requestDate: String,
        startTime: String,
        endTime: String,
        reason: String,
        notes: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _actionState.value = ActionState(isSubmitting = true)
            val result = repository.submitRequest(
                employeeFullName = employeeFullName,
                departmentName = departmentName,
                requestType = requestType,
                requestDate = requestDate,
                startTime = startTime,
                endTime = endTime,
                reason = reason,
                notes = notes
            )
            result.fold(
                onSuccess = {
                    _actionState.value = ActionState(
                        isSubmitting = false,
                        successMessage = "تم إرسال الطلب إلى رئيس القسم المختص بنجاح"
                    )
                    onSuccess()
                },
                onFailure = { err ->
                    _actionState.value = ActionState(
                        isSubmitting = false,
                        errorMessage = err.localizedMessage ?: "تعذر إرسال الطلب"
                    )
                }
            )
        }
    }

    fun reviewByDeptHead(
        requestId: String,
        newStatus: RequestStatus,
        note: String
    ) {
        viewModelScope.launch {
            _actionState.value = ActionState(isSubmitting = true)
            val result = repository.reviewByDeptHead(requestId, newStatus, note)
            result.fold(
                onSuccess = {
                    val msg = when (newStatus) {
                        RequestStatus.PENDING_MANAGER -> "تمت الموافقة وإحالة الطلب إلى المدير"
                        RequestStatus.APPROVED -> "تم اعتماد الطلب من رئيس القسم"
                        RequestStatus.REJECTED -> "تم رفض الطلب من رئيس القسم"
                        else -> "تم تحديث حالة الطلب"
                    }
                    _actionState.value = ActionState(isSubmitting = false, successMessage = msg)
                },
                onFailure = { err ->
                    _actionState.value = ActionState(
                        isSubmitting = false,
                        errorMessage = err.localizedMessage ?: "تعذر تحديث القرار"
                    )
                }
            )
        }
    }

    fun reviewByManager(
        requestId: String,
        newStatus: RequestStatus,
        note: String
    ) {
        viewModelScope.launch {
            _actionState.value = ActionState(isSubmitting = true)
            val result = repository.reviewByManager(requestId, newStatus, note)
            result.fold(
                onSuccess = {
                    val msg = if (newStatus == RequestStatus.APPROVED) {
                        "تم الاعتماد النهائي للطلب بنجاح"
                    } else {
                        "تم رفض الطلب من قبل المدير"
                    }
                    _actionState.value = ActionState(isSubmitting = false, successMessage = msg)
                },
                onFailure = { err ->
                    _actionState.value = ActionState(
                        isSubmitting = false,
                        errorMessage = err.localizedMessage ?: "تعذر تنفيذ قرار المدير"
                    )
                }
            )
        }
    }

    fun deletePendingRequest(requestId: String) {
        viewModelScope.launch {
            _actionState.value = ActionState(isSubmitting = true)
            val result = repository.deletePendingRequest(requestId)
            result.fold(
                onSuccess = {
                    _actionState.value = ActionState(
                        isSubmitting = false,
                        successMessage = "تم سحب الطلب بنجاح"
                    )
                },
                onFailure = { err ->
                    _actionState.value = ActionState(
                        isSubmitting = false,
                        errorMessage = err.localizedMessage ?: "تعذر حذف الطلب"
                    )
                }
            )
        }
    }

    private companion object {
        const val TAG = "WorkRequestsVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
