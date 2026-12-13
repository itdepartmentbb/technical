package com.example

import com.example.model.DepartmentOption
import com.example.model.DeviceTypeOption
import com.example.ui.TechnicalServicesViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TechnicalServicesViewModelTest {

  @Test
  fun `initial state has no selections and three options each`() {
    val viewModel = TechnicalServicesViewModel()
    val state = viewModel.uiState.value

    assertNull(state.selectedDepartment)
    assertNull(state.selectedDeviceType)
    assertFalse(state.isReadyToConfirm)
    assertFalse(state.isConfirmed)
    assertEquals(
      listOf(
        DepartmentOption.MAINTENANCE,
        DepartmentOption.ELECTRICITY,
        DepartmentOption.TOPOGRAPHY,
      ),
      state.departments,
    )
    assertEquals(
      listOf(
        DeviceTypeOption.LAPTOP,
        DeviceTypeOption.DESKTOP,
        DeviceTypeOption.PRINTER,
      ),
      state.deviceTypes,
    )
  }

  @Test
  fun `selecting department and device enables confirmation and confirms properly`() {
    val viewModel = TechnicalServicesViewModel()

    viewModel.selectDepartment(DepartmentOption.ELECTRICITY)
    assertFalse(viewModel.uiState.value.isReadyToConfirm)

    viewModel.selectDeviceType(DeviceTypeOption.PRINTER)
    assertTrue(viewModel.uiState.value.isReadyToConfirm)

    viewModel.confirmSelection()
    assertTrue(viewModel.uiState.value.isConfirmed)

    viewModel.resetSelection()
    assertNull(viewModel.uiState.value.selectedDepartment)
    assertNull(viewModel.uiState.value.selectedDeviceType)
    assertFalse(viewModel.uiState.value.isConfirmed)
  }
}
