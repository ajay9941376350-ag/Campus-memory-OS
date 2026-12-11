package com.example.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.UserEntity
import com.example.data.repository.AppContainer
import com.example.model.SearchCategory
import com.example.model.UserRole
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.RegisterScreen
import com.example.ui.screens.auth.RoleSelectionScreen
import com.example.ui.screens.auth.WelcomeScreen
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.errors.AddErrorScreen
import com.example.ui.screens.errors.ErrorDetailScreen
import com.example.ui.screens.errors.ErrorKnowledgeScreen
import com.example.ui.screens.graph.KnowledgeGraphScreen
import com.example.ui.screens.search.SmartSearchScreen
import com.example.ui.screens.transfer.BatchTransferScreen
import com.example.ui.screens.transfer.CreateHandoverScreen
import com.example.ui.screens.vault.ProjectDetailScreen
import com.example.ui.screens.vault.ProjectEditorScreen
import com.example.ui.screens.vault.ProjectVaultScreen
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalContainer
import com.example.ui.theme.RoyalSecondary
import com.example.viewmodel.AuthViewModel
import com.example.viewmodel.BatchTransferViewModel
import com.example.viewmodel.DashboardViewModel
import com.example.viewmodel.ErrorKnowledgeViewModel
import com.example.viewmodel.KnowledgeGraphViewModel
import com.example.viewmodel.ProjectVaultViewModel
import com.example.viewmodel.SmartSearchViewModel

object AppRoutes {
    const val WELCOME = "welcome"
    const val ROLE_SELECT = "role_select"
    const val LOGIN = "login"
    const val REGISTER = "register"

    const val DASHBOARD = "dashboard"
    const val VAULT = "vault"
    const val ERRORS = "errors"
    const val GRAPH = "graph"
    const val TRANSFER = "transfer"
    const val SEARCH = "search"

    const val PROJECT_DETAIL = "project_detail/{projectId}"
    const val PROJECT_EDITOR = "project_editor?projectId={projectId}"
    const val ERROR_DETAIL = "error_detail/{errorId}"
    const val ADD_ERROR = "add_error"
    const val CREATE_HANDOVER = "create_handover"

    fun projectDetail(id: Long) = "project_detail/$id"
    fun projectEditor(id: Long? = null) = if (id == null) "project_editor" else "project_editor?projectId=$id"
    fun errorDetail(id: Long) = "error_detail/$id"
}

private data class TopLevelNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    TopLevelNavItem(AppRoutes.DASHBOARD, "Home", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    TopLevelNavItem(AppRoutes.VAULT, "Vault", Icons.Filled.FolderSpecial, Icons.Outlined.FolderSpecial),
    TopLevelNavItem(AppRoutes.ERRORS, "Errors", Icons.Filled.BugReport, Icons.Outlined.BugReport),
    TopLevelNavItem(AppRoutes.GRAPH, "Graph", Icons.Filled.AccountTree, Icons.Outlined.AccountTree),
    TopLevelNavItem(AppRoutes.TRANSFER, "Transfer", Icons.Filled.SwapHoriz, Icons.Outlined.SwapHoriz)
)

@Composable
fun CampusMemoryApp(container: AppContainer) {
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory(container))
    val isDbReady by authViewModel.isDbReady.collectAsStateWithLifecycle()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()

    if (!isDbReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NavyPrimary),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(36.dp))
        }
        return
    }

    if (currentUser == null) {
        AuthNavigationFlow(authViewModel = authViewModel)
    } else {
        AuthenticatedWorkspace(
            container = container,
            authViewModel = authViewModel,
            currentUser = currentUser!!
        )
    }
}

@Composable
private fun AuthNavigationFlow(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val selectedRole by authViewModel.selectedRole.collectAsStateWithLifecycle()
    val isLoading by authViewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by authViewModel.errorMessage.collectAsStateWithLifecycle()

    val demoCredsForRole: (UserRole) -> Pair<String, String> = { role ->
        when (role) {
            UserRole.STUDENT -> "aarav.student@campus.edu" to "demo123"
            UserRole.FACULTY -> "meera.faculty@campus.edu" to "demo123"
            UserRole.HOD -> "rajesh.hod@campus.edu" to "demo123"
            UserRole.ADMIN -> "neha.admin@campus.edu" to "demo123"
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.WELCOME,
        enterTransition = { fadeIn(tween(220)) },
        exitTransition = { fadeOut(tween(180)) }
    ) {
        composable(AppRoutes.WELCOME) {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate(AppRoutes.LOGIN) },
                onNavigateToRegister = { navController.navigate(AppRoutes.REGISTER) },
                onNavigateToRoleSelect = { navController.navigate(AppRoutes.ROLE_SELECT) },
                onQuickDemoEnter = { role -> authViewModel.signInAsDemoRole(role) {} }
            )
        }
        composable(AppRoutes.ROLE_SELECT) {
            RoleSelectionScreen(
                selectedRole = selectedRole,
                onSelectRole = authViewModel::selectRole,
                onContinueToLogin = { navController.navigate(AppRoutes.LOGIN) },
                onContinueToRegister = { navController.navigate(AppRoutes.REGISTER) },
                onInstantDemoRole = { role -> authViewModel.signInAsDemoRole(role) {} },
                onBack = { navController.popBackStack() }
            )
        }
        composable(AppRoutes.LOGIN) {
            LoginScreen(
                preselectedRole = selectedRole,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onLogin = { email, pass -> authViewModel.login(email, pass) {} },
                onQuickFillDemo = demoCredsForRole,
                onNavigateToRegister = { navController.navigate(AppRoutes.REGISTER) },
                onClearError = authViewModel::clearError,
                onBack = { navController.popBackStack() }
            )
        }
        composable(AppRoutes.REGISTER) {
            RegisterScreen(
                preselectedRole = selectedRole,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onRegister = { name, email, pass, role, dept, batch ->
                    authViewModel.register(name, email, pass, role, dept, batch) {}
                },
                onClearError = authViewModel::clearError,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun AuthenticatedWorkspace(
    container: AppContainer,
    authViewModel: AuthViewModel,
    currentUser: UserEntity
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val showTopLevelNav = currentRoute in topLevelDestinations.map { it.route }

    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(container.knowledgeRepository)
    )
    val vaultViewModel: ProjectVaultViewModel = viewModel(
        factory = ProjectVaultViewModel.Factory(container.knowledgeRepository)
    )
    val errorViewModel: ErrorKnowledgeViewModel = viewModel(
        factory = ErrorKnowledgeViewModel.Factory(container.knowledgeRepository)
    )
    val searchViewModel: SmartSearchViewModel = viewModel(
        factory = SmartSearchViewModel.Factory(container.searchProvider, container.preferencesRepository)
    )
    val graphViewModel: KnowledgeGraphViewModel = viewModel(
        factory = KnowledgeGraphViewModel.Factory(container.knowledgeRepository, container.preferencesRepository)
    )
    val transferViewModel: BatchTransferViewModel = viewModel(
        factory = BatchTransferViewModel.Factory(container.knowledgeRepository)
    )

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showTopLevelNav && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        topLevelDestinations.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = RoyalSecondary,
                                    selectedTextColor = RoyalSecondary,
                                    indicatorColor = RoyalContainer
                                ),
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelDestinations.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = RoyalSecondary,
                                    selectedTextColor = RoyalSecondary,
                                    indicatorColor = RoyalContainer
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.DASHBOARD,
                    modifier = Modifier.weight(1f),
                    enterTransition = {
                        slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(220)) +
                            fadeIn(tween(200))
                    },
                    exitTransition = { fadeOut(tween(150)) },
                    popEnterTransition = { fadeIn(tween(200)) },
                    popExitTransition = {
                        slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(220)) +
                            fadeOut(tween(150))
                    }
                ) {
                    composable(AppRoutes.DASHBOARD) {
                        val state by dashboardViewModel.uiState.collectAsStateWithLifecycle()
                        DashboardScreen(
                            user = currentUser,
                            uiState = state,
                            onOpenVault = { navigateTopLevel(AppRoutes.VAULT) },
                            onOpenErrors = { navigateTopLevel(AppRoutes.ERRORS) },
                            onOpenSearch = { navController.navigate(AppRoutes.SEARCH) },
                            onOpenGraph = { navigateTopLevel(AppRoutes.GRAPH) },
                            onOpenTransfer = { navigateTopLevel(AppRoutes.TRANSFER) },
                            onSwitchRole = { role -> authViewModel.signInAsDemoRole(role) {} },
                            onLogout = { authViewModel.logout() }
                        )
                    }

                    composable(AppRoutes.VAULT) {
                        val state by vaultViewModel.uiState.collectAsStateWithLifecycle()
                        ProjectVaultScreen(
                            uiState = state,
                            onSearchChange = vaultViewModel::setSearchQuery,
                            onDepartmentSelect = vaultViewModel::setDepartmentFilter,
                            onTechnologySelect = vaultViewModel::setTechnologyFilter,
                            onAddProject = { navController.navigate(AppRoutes.projectEditor(null)) },
                            onOpenProject = { id -> navController.navigate(AppRoutes.projectDetail(id)) }
                        )
                    }

                    composable(
                        route = AppRoutes.PROJECT_DETAIL,
                        arguments = listOf(navArgument("projectId") { type = NavType.LongType })
                    ) { entry ->
                        val projectId = entry.arguments?.getLong("projectId") ?: 0L
                        val project by vaultViewModel.observeProject(projectId).collectAsStateWithLifecycle(initialValue = null)
                        val roleLabel = UserRole.fromString(currentUser.role).displayName
                        ProjectDetailScreen(
                            project = project,
                            currentUser = currentUser,
                            onBack = { navController.popBackStack() },
                            onEdit = { id -> navController.navigate(AppRoutes.projectEditor(id)) },
                            onDelete = { proj ->
                                vaultViewModel.deleteProject(proj, currentUser.fullName, roleLabel) {
                                    navController.popBackStack()
                                }
                            },
                            onUpdateVerification = { proj, status ->
                                vaultViewModel.updateVerificationStatus(proj, status, currentUser.fullName, roleLabel)
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.PROJECT_EDITOR,
                        arguments = listOf(
                            navArgument("projectId") {
                                type = NavType.LongType
                                defaultValue = -1L
                            }
                        )
                    ) { entry ->
                        val projectId = entry.arguments?.getLong("projectId") ?: -1L
                        val existing = if (projectId > 0L) {
                            vaultViewModel.observeProject(projectId).collectAsStateWithLifecycle(initialValue = null).value
                        } else {
                            null
                        }
                        val roleLabel = UserRole.fromString(currentUser.role).displayName
                        ProjectEditorScreen(
                            existingProject = existing,
                            currentUser = currentUser,
                            onSave = { entity ->
                                vaultViewModel.saveProject(entity, currentUser.fullName, roleLabel) {
                                    navController.popBackStack()
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.ERRORS) {
                        val state by errorViewModel.uiState.collectAsStateWithLifecycle()
                        ErrorKnowledgeScreen(
                            uiState = state,
                            onSearchChange = errorViewModel::setSearchQuery,
                            onLanguageSelect = errorViewModel::setLanguageFilter,
                            onAddError = { navController.navigate(AppRoutes.ADD_ERROR) },
                            onOpenError = { id -> navController.navigate(AppRoutes.errorDetail(id)) },
                            onToggleHelpful = errorViewModel::toggleHelpful
                        )
                    }

                    composable(
                        route = AppRoutes.ERROR_DETAIL,
                        arguments = listOf(navArgument("errorId") { type = NavType.LongType })
                    ) { entry ->
                        val errorId = entry.arguments?.getLong("errorId") ?: 0L
                        val error by errorViewModel.observeError(errorId).collectAsStateWithLifecycle(initialValue = null)
                        val roleLabel = UserRole.fromString(currentUser.role).displayName
                        ErrorDetailScreen(
                            error = error,
                            currentUser = currentUser,
                            onBack = { navController.popBackStack() },
                            onToggleHelpful = errorViewModel::toggleHelpful,
                            onUpdateVerification = { err, status ->
                                errorViewModel.updateVerificationStatus(err, status, currentUser.fullName, roleLabel)
                            }
                        )
                    }

                    composable(AppRoutes.ADD_ERROR) {
                        val roleLabel = UserRole.fromString(currentUser.role).displayName
                        AddErrorScreen(
                            currentUser = currentUser,
                            onSave = { entity ->
                                errorViewModel.saveError(entity, currentUser.fullName, roleLabel) {
                                    navController.popBackStack()
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.SEARCH) {
                        val state by searchViewModel.uiState.collectAsStateWithLifecycle()
                        SmartSearchScreen(
                            uiState = state,
                            onQueryChange = searchViewModel::onQueryChange,
                            onSubmitSearch = searchViewModel::onSubmitSearch,
                            onSelectCategory = searchViewModel::onSelectCategory,
                            onClearRecentSearches = searchViewModel::clearRecentSearches,
                            onOpenResult = { result ->
                                when (result.category) {
                                    SearchCategory.PROJECTS -> navController.navigate(AppRoutes.projectDetail(result.recordId))
                                    SearchCategory.ERRORS -> navController.navigate(AppRoutes.errorDetail(result.recordId))
                                    SearchCategory.SOLUTIONS -> {
                                        if (result.id.startsWith("solution_proj_")) {
                                            navController.navigate(AppRoutes.projectDetail(result.recordId))
                                        } else {
                                            navController.navigate(AppRoutes.errorDetail(result.recordId))
                                        }
                                    }
                                    SearchCategory.LAB_DOCS -> {
                                        if (result.id.startsWith("doc_handover_")) {
                                            navigateTopLevel(AppRoutes.TRANSFER)
                                        } else {
                                            navController.navigate(AppRoutes.projectDetail(result.recordId))
                                        }
                                    }
                                    SearchCategory.ALL -> Unit
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.GRAPH) {
                        val state by graphViewModel.uiState.collectAsStateWithLifecycle()
                        KnowledgeGraphScreen(
                            uiState = state,
                            onSelectCluster = graphViewModel::selectCluster,
                            onSelectNode = graphViewModel::selectNode,
                            onOpenProject = { id -> navController.navigate(AppRoutes.projectDetail(id)) },
                            onOpenError = { id -> navController.navigate(AppRoutes.errorDetail(id)) }
                        )
                    }

                    composable(AppRoutes.TRANSFER) {
                        val state by transferViewModel.uiState.collectAsStateWithLifecycle()
                        val roleLabel = UserRole.fromString(currentUser.role).displayName
                        BatchTransferScreen(
                            uiState = state,
                            currentUser = currentUser,
                            onCreateHandover = { navController.navigate(AppRoutes.CREATE_HANDOVER) },
                            onUpdateStatus = { handover, status ->
                                transferViewModel.updateStatus(handover, status, currentUser.fullName, roleLabel)
                            }
                        )
                    }

                    composable(AppRoutes.CREATE_HANDOVER) {
                        val state by transferViewModel.uiState.collectAsStateWithLifecycle()
                        val roleLabel = UserRole.fromString(currentUser.role).displayName
                        CreateHandoverScreen(
                            availableProjects = state.availableProjects,
                            currentUser = currentUser,
                            onSave = { entity ->
                                transferViewModel.createHandover(entity, currentUser.fullName, roleLabel) {
                                    navController.popBackStack()
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
