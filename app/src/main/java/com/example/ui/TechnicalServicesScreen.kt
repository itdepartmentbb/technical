package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Domain
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.DepartmentOption
import com.example.model.DeviceTypeOption
import com.example.model.TechnicalServicesUiState
import com.example.ui.theme.TechnicalServicesTheme
import kotlinx.coroutines.launch

@Composable
fun TechnicalServicesScreen(
  viewModel: TechnicalServicesViewModel = viewModel(),
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val context = LocalContext.current

  TechnicalServicesContent(
    uiState = uiState,
    snackbarHostState = snackbarHostState,
    onSelectDepartment = viewModel::selectDepartment,
    onSelectDeviceType = viewModel::selectDeviceType,
    onConfirm = {
      val dept = uiState.selectedDepartment
      val device = uiState.selectedDeviceType
      if (dept != null && device != null) {
        viewModel.confirmSelection()
        val message =
          context.getString(
            R.string.confirmation_message,
            context.getString(dept.labelRes),
            context.getString(device.labelRes),
          )
        coroutineScope.launch {
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(message)
        }
      }
    },
    onReset = {
      viewModel.resetSelection()
      snackbarHostState.currentSnackbarData?.dismiss()
    },
    modifier = modifier,
  )
}

@Composable
fun TechnicalServicesContent(
  uiState: TechnicalServicesUiState,
  snackbarHostState: SnackbarHostState,
  onSelectDepartment: (DepartmentOption) -> Unit,
  onSelectDeviceType: (DeviceTypeOption) -> Unit,
  onConfirm: () -> Unit,
  onReset: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
      )
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .windowInsetsPadding(WindowInsets.navigationBars),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      DirectorateHeader()

      Column(
        modifier =
          Modifier.widthIn(max = 600.dp)
            .fillMaxWidth()
            .offset(y = (-24).dp)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        SelectionFormCard(
          uiState = uiState,
          onSelectDepartment = onSelectDepartment,
          onSelectDeviceType = onSelectDeviceType,
        )

        SelectionSummaryCard(
          uiState = uiState,
          onConfirm = onConfirm,
          onReset = onReset,
        )
      }
    }
  }
}

@Composable
private fun DirectorateHeader() {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_directorate_banner_1797163503540),
      contentDescription = stringResource(R.string.cd_header_banner),
      contentScale = ContentScale.Crop,
      modifier = Modifier.matchParentSize(),
    )

    Box(
      modifier =
        Modifier.matchParentSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color(0xD90A2B45),
                  Color(0xEB0F3D5E),
                )
            )
          )
    )

    Row(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .align(Alignment.Center)
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 48.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Engineering,
            contentDescription = stringResource(R.string.cd_directorate_emblem),
            tint = Color(0xFF5CE1D3),
            modifier = Modifier.size(30.dp),
          )
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.directorate_title),
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
          modifier = Modifier.testTag("directorate_header_title"),
        )
        Text(
          text = stringResource(R.string.directorate_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.82f),
        )
      }
    }
  }
}

@Composable
private fun SelectionFormCard(
  uiState: TechnicalServicesUiState,
  onSelectDepartment: (DepartmentOption) -> Unit,
  onSelectDeviceType: (DeviceTypeOption) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    shadowElevation = 6.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.selection_card_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.selection_card_description),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // First Dropdown: Department (القسم)
      DepartmentDropdownField(
        selectedDepartment = uiState.selectedDepartment,
        options = uiState.departments,
        onSelectDepartment = onSelectDepartment,
      )

      // Second Dropdown: Device Type (نوع الجهاز)
      DeviceTypeDropdownField(
        selectedDeviceType = uiState.selectedDeviceType,
        options = uiState.deviceTypes,
        onSelectDeviceType = onSelectDeviceType,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DepartmentDropdownField(
  selectedDepartment: DepartmentOption?,
  options: List<DepartmentOption>,
  onSelectDepartment: (DepartmentOption) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = stringResource(R.string.label_department),
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary,
      fontWeight = FontWeight.Bold,
    )

    ExposedDropdownMenuBox(
      expanded = expanded,
      onExpandedChange = { expanded = !expanded },
      modifier = Modifier.fillMaxWidth(),
    ) {
      val selectedText =
        selectedDepartment?.let { stringResource(it.labelRes) } ?: ""

      OutlinedTextField(
        value = selectedText,
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        placeholder = {
          Text(
            text = stringResource(R.string.placeholder_department),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
          )
        },
        leadingIcon = {
          Icon(
            imageVector = departmentIcon(selectedDepartment),
            contentDescription = stringResource(R.string.cd_department_icon),
            tint =
              if (selectedDepartment != null) MaterialTheme.colorScheme.secondary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        shape = RoundedCornerShape(16.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
          ),
        textStyle =
          MaterialTheme.typography.bodyLarge.copy(
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
            .minimumInteractiveComponentSize()
            .testTag("department_dropdown"),
      )

      ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surface,
      ) {
        options.forEach { option ->
          val isSelected = option == selectedDepartment
          DropdownMenuItem(
            text = {
              Text(
                text = stringResource(option.labelRes),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color =
                  if (isSelected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurface,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = departmentIcon(option),
                contentDescription = null,
                tint =
                  if (isSelected) MaterialTheme.colorScheme.secondary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            },
            trailingIcon = {
              if (isSelected) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = stringResource(R.string.cd_selected_check),
                  tint = MaterialTheme.colorScheme.secondary,
                )
              }
            },
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            onClick = {
              onSelectDepartment(option)
              expanded = false
            },
            modifier =
              Modifier.background(
                  if (isSelected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                  else Color.Transparent
                )
                .testTag("department_option_${option.name.lowercase()}"),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeviceTypeDropdownField(
  selectedDeviceType: DeviceTypeOption?,
  options: List<DeviceTypeOption>,
  onSelectDeviceType: (DeviceTypeOption) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = stringResource(R.string.label_device_type),
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary,
      fontWeight = FontWeight.Bold,
    )

    ExposedDropdownMenuBox(
      expanded = expanded,
      onExpandedChange = { expanded = !expanded },
      modifier = Modifier.fillMaxWidth(),
    ) {
      val selectedText =
        selectedDeviceType?.let { stringResource(it.labelRes) } ?: ""

      OutlinedTextField(
        value = selectedText,
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        placeholder = {
          Text(
            text = stringResource(R.string.placeholder_device_type),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
          )
        },
        leadingIcon = {
          Icon(
            imageVector = deviceIcon(selectedDeviceType),
            contentDescription = stringResource(R.string.cd_device_icon),
            tint =
              if (selectedDeviceType != null) MaterialTheme.colorScheme.secondary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        shape = RoundedCornerShape(16.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
          ),
        textStyle =
          MaterialTheme.typography.bodyLarge.copy(
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
            .minimumInteractiveComponentSize()
            .testTag("device_type_dropdown"),
      )

      ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surface,
      ) {
        options.forEach { option ->
          val isSelected = option == selectedDeviceType
          DropdownMenuItem(
            text = {
              Text(
                text = stringResource(option.labelRes),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color =
                  if (isSelected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurface,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = deviceIcon(option),
                contentDescription = null,
                tint =
                  if (isSelected) MaterialTheme.colorScheme.secondary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            },
            trailingIcon = {
              if (isSelected) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = stringResource(R.string.cd_selected_check),
                  tint = MaterialTheme.colorScheme.secondary,
                )
              }
            },
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            onClick = {
              onSelectDeviceType(option)
              expanded = false
            },
            modifier =
              Modifier.background(
                  if (isSelected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                  else Color.Transparent
                )
                .testTag("device_option_${option.name.lowercase()}"),
          )
        }
      }
    }
  }
}

@Composable
private fun SelectionSummaryCard(
  uiState: TechnicalServicesUiState,
  onConfirm: () -> Unit,
  onReset: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border =
      BorderStroke(
        1.dp,
        if (uiState.isConfirmed) MaterialTheme.colorScheme.secondary
        else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.summary_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Surface(
          shape = CircleShape,
          color =
            if (uiState.isReadyToConfirm) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text =
              if (uiState.isReadyToConfirm) stringResource(R.string.status_ready)
              else stringResource(R.string.status_incomplete),
            style = MaterialTheme.typography.labelMedium,
            color =
              if (uiState.isReadyToConfirm) MaterialTheme.colorScheme.onSecondaryContainer
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SummaryItemTile(
          label = stringResource(R.string.label_department),
          value =
            uiState.selectedDepartment?.let { stringResource(it.labelRes) }
              ?: stringResource(R.string.summary_unselected),
          icon = departmentIcon(uiState.selectedDepartment),
          isSelected = uiState.selectedDepartment != null,
          modifier = Modifier.weight(1f).testTag("summary_department_tile"),
        )

        SummaryItemTile(
          label = stringResource(R.string.label_device_type),
          value =
            uiState.selectedDeviceType?.let { stringResource(it.labelRes) }
              ?: stringResource(R.string.summary_unselected),
          icon = deviceIcon(uiState.selectedDeviceType),
          isSelected = uiState.selectedDeviceType != null,
          modifier = Modifier.weight(1f).testTag("summary_device_tile"),
        )
      }

      AnimatedVisibility(
        visible = uiState.isConfirmed && uiState.isReadyToConfirm,
        enter =
          fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
            scaleIn(initialScale = 0.95f),
        exit = fadeOut(),
      ) {
        val dept = uiState.selectedDepartment
        val device = uiState.selectedDeviceType
        if (dept != null && device != null) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth().testTag("confirmed_banner"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.TaskAlt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
              )
              Text(
                text =
                  stringResource(
                    R.string.confirmation_message,
                    stringResource(dept.labelRes),
                    stringResource(device.labelRes),
                  ),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = onConfirm,
          enabled = uiState.isReadyToConfirm,
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier =
            Modifier.weight(1.4f)
              .heightIn(min = 52.dp)
              .minimumInteractiveComponentSize()
              .testTag("confirm_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.action_confirm),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        OutlinedButton(
          onClick = onReset,
          enabled = uiState.hasAnySelection,
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier.weight(1f)
              .heightIn(min = 52.dp)
              .minimumInteractiveComponentSize()
              .testTag("reset_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_reset),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun SummaryItemTile(
  label: String,
  value: String,
  icon: ImageVector,
  isSelected: Boolean,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color =
      if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border =
      BorderStroke(
        1.dp,
        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier =
          Modifier.size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
              if (isSelected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.surfaceVariant
            ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint =
            if (isSelected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = value,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
          color =
            if (isSelected) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

private fun departmentIcon(option: DepartmentOption?): ImageVector =
  when (option) {
    DepartmentOption.MAINTENANCE -> Icons.Rounded.Build
    DepartmentOption.ELECTRICITY -> Icons.Rounded.Bolt
    DepartmentOption.TOPOGRAPHY -> Icons.Rounded.Map
    null -> Icons.Rounded.Domain
  }

private fun deviceIcon(option: DeviceTypeOption?): ImageVector =
  when (option) {
    DeviceTypeOption.LAPTOP -> Icons.Rounded.Laptop
    DeviceTypeOption.DESKTOP -> Icons.Rounded.DesktopWindows
    DeviceTypeOption.PRINTER -> Icons.Rounded.Print
    null -> Icons.Rounded.Devices
  }

@Preview(showBackground = true, locale = "ar")
@Composable
private fun TechnicalServicesPreview() {
  TechnicalServicesTheme {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      TechnicalServicesContent(
        uiState =
          TechnicalServicesUiState(
            selectedDepartment = DepartmentOption.MAINTENANCE,
            selectedDeviceType = DeviceTypeOption.LAPTOP,
            isConfirmed = true,
          ),
        snackbarHostState = remember { SnackbarHostState() },
        onSelectDepartment = {},
        onSelectDeviceType = {},
        onConfirm = {},
        onReset = {},
      )
    }
  }
}
