package com.example.ui.screens.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOff
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ProjectEntity
import com.example.data.local.UserEntity
import com.example.model.InstitutionalConstants
import com.example.model.UserRole
import com.example.model.VerificationStatus
import com.example.ui.components.CampusCard
import com.example.ui.components.CodeSnippetBlock
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.TechTagChip
import com.example.ui.components.VerificationBadge
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.viewmodel.ProjectVaultUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProjectVaultScreen(
    uiState: ProjectVaultUiState,
    onSearchChange: (String) -> Unit,
    onDepartmentSelect: (String) -> Unit,
    onTechnologySelect: (String) -> Unit,
    onAddProject: () -> Unit,
    onOpenProject: (Long) -> Unit
) {
    val departments = remember { listOf("All") + InstitutionalConstants.departments }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddProject,
                containerColor = RoyalSecondary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_project_fab")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Add Project")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column {
                        Text(
                            text = "Project Memory Vault",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Permanent institutional archive of capstone architectures & documentation",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search projects, stack, or authors…") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vault_search_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Department",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(departments) { dept ->
                                FilterChip(
                                    selected = uiState.selectedDepartment == dept,
                                    onClick = { onDepartmentSelect(dept) },
                                    label = { Text(dept) }
                                )
                            }
                        }
                        Text(
                            text = "Technology",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.availableTechnologies) { tech ->
                                FilterChip(
                                    selected = uiState.selectedTechnology == tech,
                                    onClick = { onTechnologySelect(tech) },
                                    label = { Text(tech) }
                                )
                            }
                        }
                    }
                }

                if (uiState.projects.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Outlined.FolderOff,
                            title = "No Matching Projects",
                            description = "Adjust your department or technology filters, or tap + to archive a new project."
                        )
                    }
                } else {
                    items(uiState.projects, key = { it.id }) { project ->
                        ProjectSummaryCard(
                            project = project,
                            onClick = { onOpenProject(project.id) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectSummaryCard(
    project: ProjectEntity,
    onClick: () -> Unit
) {
    val status = VerificationStatus.fromString(project.verificationStatus)
    val stackTags = remember(project.technologyStack) {
        project.technologyStack.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    CampusCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("project_card_${project.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = NavyPrimary.copy(alpha = 0.08f)
                ) {
                    Text(
                        text = "${project.department} • ${project.academicYear}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            VerificationBadge(status = status)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = project.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = project.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        if (stackTags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                stackTags.take(5).forEach { tag ->
                    TechTagChip(label = tag)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.PersonOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = project.createdBy,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProjectDetailScreen(
    project: ProjectEntity?,
    currentUser: UserEntity?,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDelete: (ProjectEntity) -> Unit,
    onUpdateVerification: (ProjectEntity, VerificationStatus) -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    val userRole = UserRole.fromString(currentUser?.role ?: UserRole.STUDENT.name)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Project Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (project != null) {
                        IconButton(
                            onClick = { onEdit(project.id) },
                            modifier = Modifier.testTag("edit_project_button")
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit Project")
                        }
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("delete_project_button")
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete Project", tint = ErrorRed)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        if (project == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Project record not found.", style = MaterialTheme.typography.bodyLarge)
            }
            return@Scaffold
        }

        val status = VerificationStatus.fromString(project.verificationStatus)
        val stackTags = project.technologyStack.split(",").map { it.trim() }.filter { it.isNotBlank() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CampusCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${project.department} • ${project.academicYear}",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalSecondary
                        )
                        VerificationBadge(status = status)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = project.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Created by: ${project.createdBy}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        stackTags.forEach { TechTagChip(label = it) }
                    }
                }

                CampusCard {
                    Text(
                        text = "Problem Statement",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = project.problemStatement,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Implemented Solution",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = project.solution,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (project.documentation.isNotBlank()) {
                    CodeSnippetBlock(
                        title = "Technical & Lab Documentation",
                        code = project.documentation
                    )
                }

                if (project.githubUrl.isNotBlank()) {
                    CampusCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Code, contentDescription = null, tint = RoyalSecondary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("GitHub Repository", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = project.githubUrl,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(onClick = {
                                runCatching { uriHandler.openUri(project.githubUrl) }
                            }) {
                                Icon(Icons.Outlined.OpenInNew, contentDescription = "Open Repository URL")
                            }
                        }
                    }
                }

                if (userRole.canVerifyKnowledge) {
                    CampusCard {
                        Text(
                            text = "${userRole.displayName} Verification Controls",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onUpdateVerification(project, VerificationStatus.VERIFIED) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                Text("Verify")
                            }
                            OutlinedButton(
                                onClick = { onUpdateVerification(project, VerificationStatus.NEEDS_REVISION) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Revision", color = WarningAmber)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("Delete Project Record?") },
                text = { Text("This removes \"${project.title}\" permanently from the local Room vault.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteConfirm = false
                            onDelete(project)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectEditorScreen(
    existingProject: ProjectEntity?,
    currentUser: UserEntity?,
    onSave: (ProjectEntity) -> Unit,
    onBack: () -> Unit
) {
    val isEditing = existingProject != null
    var title by rememberSaveable(existingProject?.id) { mutableStateOf(existingProject?.title ?: "") }
    var description by rememberSaveable(existingProject?.id) { mutableStateOf(existingProject?.description ?: "") }
    var department by rememberSaveable(existingProject?.id) {
        mutableStateOf(existingProject?.department ?: currentUser?.department ?: InstitutionalConstants.departments.first())
    }
    var academicYear by rememberSaveable(existingProject?.id) {
        mutableStateOf(existingProject?.academicYear ?: InstitutionalConstants.academicYears.last())
    }
    var techStack by rememberSaveable(existingProject?.id) { mutableStateOf(existingProject?.technologyStack ?: "") }
    var problemStatement by rememberSaveable(existingProject?.id) { mutableStateOf(existingProject?.problemStatement ?: "") }
    var solution by rememberSaveable(existingProject?.id) { mutableStateOf(existingProject?.solution ?: "") }
    var githubUrl by rememberSaveable(existingProject?.id) { mutableStateOf(existingProject?.githubUrl ?: "https://github.com/campus-labs/") }
    var documentation by rememberSaveable(existingProject?.id) { mutableStateOf(existingProject?.documentation ?: "") }
    var createdBy by rememberSaveable(existingProject?.id) {
        mutableStateOf(
            existingProject?.createdBy
                ?: "${currentUser?.fullName ?: "Student"} (${currentUser?.academicBatch ?: "2022-2026"})"
        )
    }
    var verificationStatus by rememberSaveable(existingProject?.id) {
        mutableStateOf(
            VerificationStatus.fromString(existingProject?.verificationStatus ?: VerificationStatus.PENDING_REVIEW.name)
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    var deptExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }
    val userRole = UserRole.fromString(currentUser?.role ?: UserRole.STUDENT.name)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Project" else "Add New Project") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CampusCard {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; validationError = null },
                        label = { Text("Project Title *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("project_title_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description *") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = deptExpanded,
                            onExpandedChange = { deptExpanded = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = department,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Department") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(expanded = deptExpanded, onDismissRequest = { deptExpanded = false }) {
                                InstitutionalConstants.departments.forEach { dept ->
                                    DropdownMenuItem(text = { Text(dept) }, onClick = { department = dept; deptExpanded = false })
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = yearExpanded,
                            onExpandedChange = { yearExpanded = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = academicYear,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Academic Year") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(expanded = yearExpanded, onDismissRequest = { yearExpanded = false }) {
                                InstitutionalConstants.academicYears.forEach { yr ->
                                    DropdownMenuItem(text = { Text(yr) }, onClick = { academicYear = yr; yearExpanded = false })
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = techStack,
                        onValueChange = { techStack = it },
                        label = { Text("Technology Stack (comma-separated) *") },
                        placeholder = { Text("e.g., Java, Spring Boot, PostgreSQL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = problemStatement,
                        onValueChange = { problemStatement = it },
                        label = { Text("Problem Statement *") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = solution,
                        onValueChange = { solution = it },
                        label = { Text("Implemented Solution *") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = githubUrl,
                        onValueChange = { githubUrl = it },
                        label = { Text("GitHub Repository URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = documentation,
                        onValueChange = { documentation = it },
                        label = { Text("Architecture / Lab Documentation") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = createdBy,
                        onValueChange = { createdBy = it },
                        label = { Text("Created By") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    ExposedDropdownMenuBox(
                        expanded = statusExpanded && userRole.canVerifyKnowledge,
                        onExpandedChange = { if (userRole.canVerifyKnowledge) statusExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = verificationStatus.label,
                            onValueChange = {},
                            readOnly = true,
                            enabled = userRole.canVerifyKnowledge,
                            label = {
                                Text(
                                    if (userRole.canVerifyKnowledge) "Verification Status"
                                    else "Verification Status (Faculty/HOD Review)"
                                )
                            },
                            trailingIcon = {
                                if (userRole.canVerifyKnowledge) {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded)
                                }
                            },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                            VerificationStatus.entries.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st.label) },
                                    onClick = { verificationStatus = st; statusExpanded = false }
                                )
                            }
                        }
                    }

                    if (validationError != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = validationError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (title.isBlank() || description.isBlank() || techStack.isBlank() || problemStatement.isBlank() || solution.isBlank()) {
                                validationError = "Please fill in Title, Description, Technology Stack, Problem Statement, and Solution."
                            } else {
                                onSave(
                                    ProjectEntity(
                                        id = existingProject?.id ?: 0L,
                                        title = title.trim(),
                                        description = description.trim(),
                                        department = department,
                                        academicYear = academicYear,
                                        technologyStack = techStack.trim(),
                                        problemStatement = problemStatement.trim(),
                                        solution = solution.trim(),
                                        githubUrl = githubUrl.trim(),
                                        documentation = documentation.trim(),
                                        createdBy = createdBy.trim().ifBlank { "Campus Member" },
                                        verificationStatus = verificationStatus.name
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_project_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isEditing) "Save Project Changes" else "Save to Project Vault", fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
