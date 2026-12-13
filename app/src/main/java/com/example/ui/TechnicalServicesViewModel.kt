package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.model.DepartmentOption
import com.example.model.DeviceTypeOption
import com.example.model.TechnicalServicesUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TechnicalServicesViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(TechnicalServicesUiState())
  val uiState: StateFlow<TechnicalServicesUiState> = _uiState.asStateFlow()

  fun selectDepartment(department: DepartmentOption) {
    _uiState.update { it.copy(selectedDepartment = department, isConfirmed = false) }
  }

  fun selectDeviceType(deviceType: DeviceTypeOption) {
    _uiState.update { it.copy(selectedDeviceType = deviceType, isConfirmed = false) }
  }

  fun confirmSelection() {
    if (_uiState.value.isReadyToConfirm) {
      _uiState.update { it.copy(isConfirmed = true) }
    }
  }

  fun resetSelection() {
    _uiState.value = TechnicalServicesUiState()
  }
}
