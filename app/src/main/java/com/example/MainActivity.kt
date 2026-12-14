package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.WorkRequestRepository
import com.example.model.RequestType
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.screens.DeptHeadScreen
import com.example.ui.screens.EmployeeTypeSelectionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ManagerScreen
import com.example.ui.screens.RequestFormScreen
import com.example.ui.theme.WorkRequestsTheme
import com.example.viewmodel.WorkRequestsViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_EMPLOYEE_SELECT = "employee_select"
const val ROUTE_REQUEST_FORM = "request_form/{requestType}"
const val ROUTE_DEPT_HEAD = "dept_head"
const val ROUTE_MANAGER = "manager"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WorkRequestsTheme {
                    AppContent()
                }
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedAppNavigation(
                currentUserId = uid,
                userDisplayName = user.displayName,
                userEmail = user.email,
                isEmailVerified = user.isEmailVerified
            )
        }
    }
}

@Composable
private fun AuthenticatedAppNavigation(
    currentUserId: String,
    userDisplayName: String?,
    userEmail: String?,
    isEmailVerified: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: WorkRequestsViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                WorkRequestsViewModel(
                    repository = WorkRequestRepository(db),
                    currentUserId = currentUserId,
                    userEmail = userEmail,
                    isEmailVerified = isEmailVerified
                )
            }
        }
    )

    val requestsState by viewModel.requestsState.collectAsStateWithLifecycle()
    val actionState by viewModel.actionState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ROUTE_HOME
    ) {
        composable(ROUTE_HOME) {
            HomeScreen(
                userDisplayName = userDisplayName,
                userEmail = userEmail,
                requestsState = requestsState,
                onEmployeeClick = { navController.navigate(ROUTE_EMPLOYEE_SELECT) },
                onDeptHeadClick = { navController.navigate(ROUTE_DEPT_HEAD) },
                onManagerClick = { navController.navigate(ROUTE_MANAGER) },
                onSignOutClick = {
                    signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }

        composable(ROUTE_EMPLOYEE_SELECT) {
            EmployeeTypeSelectionScreen(
                currentUserId = currentUserId,
                requestsState = requestsState,
                actionState = actionState,
                onClearFeedback = viewModel::clearFeedback,
                onRequestTypeSelected = { selectedType ->
                    navController.navigate("request_form/${selectedType.name}")
                },
                onDeletePendingRequest = viewModel::deletePendingRequest,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = ROUTE_REQUEST_FORM,
            arguments = listOf(navArgument("requestType") { type = NavType.StringType })
        ) { backStackEntry ->
            val rawType = backStackEntry.arguments?.getString("requestType") ?: RequestType.OTHER.name
            val requestType = RequestType.fromRaw(rawType)
            RequestFormScreen(
                requestType = requestType,
                defaultFullName = userDisplayName.orEmpty(),
                actionState = actionState,
                onClearFeedback = viewModel::clearFeedback,
                onSubmitRequest = { fullName, deptName, reqDate, startTime, endTime, reason, notes ->
                    viewModel.submitRequest(
                        employeeFullName = fullName,
                        departmentName = deptName,
                        requestType = requestType,
                        requestDate = reqDate,
                        startTime = startTime,
                        endTime = endTime,
                        reason = reason,
                        notes = notes,
                        onSuccess = { navController.popBackStack() }
                    )
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(ROUTE_DEPT_HEAD) {
            DeptHeadScreen(
                requestsState = requestsState,
                actionState = actionState,
                onClearFeedback = viewModel::clearFeedback,
                onReviewRequest = viewModel::reviewByDeptHead,
                onBack = { navController.popBackStack() }
            )
        }

        composable(ROUTE_MANAGER) {
            ManagerScreen(
                requestsState = requestsState,
                actionState = actionState,
                onClearFeedback = viewModel::clearFeedback,
                onReviewRequest = viewModel::reviewByManager,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
