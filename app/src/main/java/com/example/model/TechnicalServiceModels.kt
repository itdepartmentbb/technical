package com.example.model

import androidx.annotation.StringRes
import com.example.R

enum class DepartmentOption(@StringRes val labelRes: Int) {
  MAINTENANCE(R.string.dept_maintenance),
  ELECTRICITY(R.string.dept_electricity),
  TOPOGRAPHY(R.string.dept_topography),
}

enum class DeviceTypeOption(@StringRes val labelRes: Int) {
  LAPTOP(R.string.device_laptop),
  DESKTOP(R.string.device_desktop),
  PRINTER(R.string.device_printer),
}

data class TechnicalServicesUiState(
  val selectedDepartment: DepartmentOption? = null,
  val selectedDeviceType: DeviceTypeOption? = null,
  val isConfirmed: Boolean = false,
  val departments: List<DepartmentOption> = DepartmentOption.entries,
  val deviceTypes: List<DeviceTypeOption> = DeviceTypeOption.entries,
) {
  val isReadyToConfirm: Boolean
    get() = selectedDepartment != null && selectedDeviceType != null

  val hasAnySelection: Boolean
    get() = selectedDepartment != null || selectedDeviceType != null
}
