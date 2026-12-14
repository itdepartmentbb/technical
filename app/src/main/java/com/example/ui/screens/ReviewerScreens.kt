package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.RequestStatus
import com.example.model.WorkRequest
import com.example.ui.components.WorkRequestCard
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusPendingDept
import com.example.ui.theme.StatusPendingManager
import com.example.ui.theme.StatusRejected
import com.example.viewmodel.ActionState
import com.example.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeptHeadScreen(
    requestsState: UiState<List<WorkRequest>>,
    actionState: ActionState,
    onClearFeedback: () -> Unit,
    onReviewRequest: (requestId: String, newStatus: RequestStatus, note: String) -> Unit,
    onBack: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf<RequestStatus?>(RequestStatus.PENDING_DEPT_HEAD) }
    var departmentFilter by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionState.successMessage, actionState.errorMessage) {
        val msg = actionState.successMessage ?: actionState.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onClearFeedback()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.dept_head_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dept_head_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_cd)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = departmentFilter,
                        onValueChange = { departmentFilter = it },
                        label = { Text("تصفية حسب اسم الدائرة المختصة") },
                        placeholder = { Text("مثال: المالية، الهندسة، الموارد البشرية...") },
                        leadingIcon = { Icon(Icons.Filled.FilterList, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dept_head_filter_input")
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == RequestStatus.PENDING_DEPT_HEAD,
                            onClick = { selectedFilter = RequestStatus.PENDING_DEPT_HEAD },
                            label = { Text(RequestStatus.PENDING_DEPT_HEAD.arabicLabel) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                        FilterChip(
                            selected = selectedFilter == null,
                            onClick = { selectedFilter = null },
                            label = { Text(stringResource(R.string.filter_all)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                        FilterChip(
                            selected = selectedFilter == RequestStatus.PENDING_MANAGER,
                            onClick = { selectedFilter = RequestStatus.PENDING_MANAGER },
                            label = { Text(RequestStatus.PENDING_MANAGER.arabicLabel) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                        FilterChip(
                            selected = selectedFilter == RequestStatus.APPROVED,
                            onClick = { selectedFilter = RequestStatus.APPROVED },
                            label = { Text(RequestStatus.APPROVED.arabicLabel) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                        FilterChip(
                            selected = selectedFilter == RequestStatus.REJECTED,
                            onClick = { selectedFilter = RequestStatus.REJECTED },
                            label = { Text(RequestStatus.REJECTED.arabicLabel) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                when (requestsState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = requestsState.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        val filtered = requestsState.data.filter { req ->
                            val matchesStatus = selectedFilter == null || req.parsedStatus == selectedFilter
                            val matchesDept = departmentFilter.isBlank() ||
                                req.departmentName.contains(departmentFilter.trim(), ignoreCase = true)
                            matchesStatus && matchesDept
                        }

                        if (filtered.isEmpty()) {
                            item { EmptyRequestsBox() }
                        } else {
                            items(filtered, key = { it.id }) { req ->
                                var reviewNote by remember(req.id) { mutableStateOf("") }
                                WorkRequestCard(
                                    request = req,
                                    footerContent = if (req.parsedStatus == RequestStatus.PENDING_DEPT_HEAD) {
                                        {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                OutlinedTextField(
                                                    value = reviewNote,
                                                    onValueChange = { reviewNote = it },
                                                    label = { Text(stringResource(R.string.review_note_hint)) },
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                )

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Button(
                                                        onClick = {
                                                            onReviewRequest(
                                                                req.id,
                                                                RequestStatus.PENDING_MANAGER,
                                                                reviewNote
                                                            )
                                                        },
                                                        enabled = !actionState.isSubmitting,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("dept_forward_${req.id}"),
                                                        shape = RoundedCornerShape(12.dp),
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = MaterialTheme.colorScheme.secondary
                                                        )
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Filled.Forward,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(stringResource(R.string.approve_and_forward))
                                                    }

                                                    OutlinedButton(
                                                        onClick = {
                                                            onReviewRequest(
                                                                req.id,
                                                                RequestStatus.REJECTED,
                                                                reviewNote
                                                            )
                                                        },
                                                        enabled = !actionState.isSubmitting,
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("dept_reject_${req.id}"),
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Close,
                                                            contentDescription = null,
                                                            tint = StatusRejected,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = stringResource(R.string.reject_request),
                                                            color = StatusRejected
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    } else null
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerScreen(
    requestsState: UiState<List<WorkRequest>>,
    actionState: ActionState,
    onClearFeedback: () -> Unit,
    onReviewRequest: (requestId: String, newStatus: RequestStatus, note: String) -> Unit,
    onBack: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf<RequestStatus?>(RequestStatus.PENDING_MANAGER) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionState.successMessage, actionState.errorMessage) {
        val msg = actionState.successMessage ?: actionState.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onClearFeedback()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.manager_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("manager_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_cd)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (requestsState is UiState.Success) {
                    val all = requestsState.data
                    val pendingMgr = all.count { it.parsedStatus == RequestStatus.PENDING_MANAGER }
                    val pendingDept = all.count { it.parsedStatus == RequestStatus.PENDING_DEPT_HEAD }
                    val approved = all.count { it.parsedStatus == RequestStatus.APPROVED }
                    val rejected = all.count { it.parsedStatus == RequestStatus.REJECTED }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ManagerStatCard("محال للمدير", pendingMgr, StatusPendingManager, Modifier.weight(1f))
                            ManagerStatCard("بانتظار القسم", pendingDept, StatusPendingDept, Modifier.weight(1f))
                            ManagerStatCard("معتمد", approved, StatusApproved, Modifier.weight(1f))
                            ManagerStatCard("مرفوض", rejected, StatusRejected, Modifier.weight(1f))
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == RequestStatus.PENDING_MANAGER,
                            onClick = { selectedFilter = RequestStatus.PENDING_MANAGER },
                            label = { Text(RequestStatus.PENDING_MANAGER.arabicLabel) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                        FilterChip(
                            selected = selectedFilter == null,
                            onClick = { selectedFilter = null },
                            label = { Text(stringResource(R.string.filter_all)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                        FilterChip(
                            selected = selectedFilter == RequestStatus.PENDING_DEPT_HEAD,
                            onClick = { selectedFilter = RequestStatus.PENDING_DEPT_HEAD },
                            label = { Text(RequestStatus.PENDING_DEPT_HEAD.arabicLabel) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                        FilterChip(
                            selected = selectedFilter == RequestStatus.APPROVED,
                            onClick = { selectedFilter = RequestStatus.APPROVED },
                            label = { Text(RequestStatus.APPROVED.arabicLabel) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                        FilterChip(
                            selected = selectedFilter == RequestStatus.REJECTED,
                            onClick = { selectedFilter = RequestStatus.REJECTED },
                            label = { Text(RequestStatus.REJECTED.arabicLabel) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                when (requestsState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = requestsState.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        val filtered = requestsState.data.filter {
                            selectedFilter == null || it.parsedStatus == selectedFilter
                        }

                        if (filtered.isEmpty()) {
                            item { EmptyRequestsBox() }
                        } else {
                            items(filtered, key = { it.id }) { req ->
                                val canDecide = req.parsedStatus == RequestStatus.PENDING_MANAGER ||
                                    req.parsedStatus == RequestStatus.PENDING_DEPT_HEAD
                                var managerNote by remember(req.id) { mutableStateOf("") }

                                WorkRequestCard(
                                    request = req,
                                    footerContent = if (canDecide) {
                                        {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                OutlinedTextField(
                                                    value = managerNote,
                                                    onValueChange = { managerNote = it },
                                                    label = { Text(stringResource(R.string.review_note_hint)) },
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                )

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Button(
                                                        onClick = {
                                                            onReviewRequest(
                                                                req.id,
                                                                RequestStatus.APPROVED,
                                                                managerNote
                                                            )
                                                        },
                                                        enabled = !actionState.isSubmitting,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("manager_approve_${req.id}"),
                                                        shape = RoundedCornerShape(12.dp),
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = StatusApproved
                                                        )
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Check,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(stringResource(R.string.approve_final))
                                                    }

                                                    OutlinedButton(
                                                        onClick = {
                                                            onReviewRequest(
                                                                req.id,
                                                                RequestStatus.REJECTED,
                                                                managerNote
                                                            )
                                                        },
                                                        enabled = !actionState.isSubmitting,
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("manager_reject_${req.id}"),
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Close,
                                                            contentDescription = null,
                                                            tint = StatusRejected,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = stringResource(R.string.reject_request),
                                                            color = StatusRejected
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    } else null
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ManagerStatCard(
    label: String,
    count: Int,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyRequestsBox() {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Inbox,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(38.dp)
            )
            Text(
                text = stringResource(R.string.no_requests_yet),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
