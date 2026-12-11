package com.example.ui.screens.transfer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.HandoverEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.UserEntity
import com.example.model.InstitutionalConstants
import com.example.model.TransferStatus
import com.example.model.UserRole
import com.example.ui.components.CampusCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.TransferStatusBadge
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalContainer
import com.example.ui.theme.RoyalSecondary
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.BatchTransferUiState

@Composable
fun BatchTransferScreen(
    uiState: BatchTransferUiState,
    currentUser: UserEntity?,
    onCreateHandover: () -> Unit,
    onUpdateStatus: (HandoverEntity, TransferStatus) -> Unit
) {
    val role = UserRole.fromString(currentUser?.role ?: UserRole.STUDENT.name)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateHandover,
                containerColor = RoyalSecondary,
                contentColor = Color.White,
                modifier = Modifier.testTag("create_handover_fab")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Create Handover Record")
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
                            text = "Batch Knowledge Transfer",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Structured senior-to-junior handover records, project docs, and lessons learned",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (uiState.handovers.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Outlined.SwapHoriz,
                            title = "No Batch Handovers Yet",
                            description = "Tap + to create a knowledge transfer pack from an outgoing batch to an incoming batch."
                        )
                    }
                } else {
                    items(uiState.handovers, key = { it.id }) { handover ->
                        HandoverRecordCard(
                            handover = handover,
                            role = role,
                            onUpdateStatus = { newStatus -> onUpdateStatus(handover, newStatus) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }
}

@Composable
private fun HandoverRecordCard(
    handover: HandoverEntity,
    role: UserRole,
    onUpdateStatus: (TransferStatus) -> Unit
) {
    val status = TransferStatus.fromString(handover.status)

    CampusCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("handover_card_${handover.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = RoyalContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = handover.sourceBatch,
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = "to",
                        tint = RoyalSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = handover.destinationBatch,
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            TransferStatusBadge(status = status)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = handover.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${handover.department} • Prepared by ${handover.createdBy}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (handover.attachedProjectTitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = RoyalSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Attached Doc: ${handover.attachedProjectTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Documentation Summary",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = handover.documentationSummary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Important Lessons Learned",
            style = MaterialTheme.typography.labelLarge,
            color = NavyPrimary
        )
        Text(
            text = handover.lessonsLearned,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (status != TransferStatus.VERIFIED_BY_HOD) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (status != TransferStatus.COMPLETED) {
                    OutlinedButton(
                        onClick = { onUpdateStatus(TransferStatus.COMPLETED) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Mark Completed")
                    }
                }
                if (role.canApproveTransfer) {
                    Button(
                        onClick = { onUpdateStatus(TransferStatus.VERIFIED_BY_HOD) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                    ) {
                        Text("Certify Handover")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateHandoverScreen(
    availableProjects: List<ProjectEntity>,
    currentUser: UserEntity?,
    onSave: (HandoverEntity) -> Unit,
    onBack: () -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var sourceBatch by rememberSaveable { mutableStateOf(InstitutionalConstants.studentBatches[1]) }
    var destinationBatch by rememberSaveable { mutableStateOf(InstitutionalConstants.studentBatches[2]) }
    var department by rememberSaveable {
        mutableStateOf(currentUser?.department ?: InstitutionalConstants.departments.first())
    }
    var selectedProjectId by rememberSaveable { mutableStateOf<Long?>(availableProjects.firstOrNull()?.id) }
    var selectedProjectTitle by rememberSaveable {
        mutableStateOf(availableProjects.firstOrNull()?.title ?: "Custom Lab Documentation")
    }
    var docSummary by rememberSaveable {
        mutableStateOf(availableProjects.firstOrNull()?.documentation ?: "")
    }
    var lessonsLearned by rememberSaveable { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    var sourceExpanded by remember { mutableStateOf(false) }
    var destExpanded by remember { mutableStateOf(false) }
    var deptExpanded by remember { mutableStateOf(false) }
    var projectExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Create Handover Record") },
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
                        label = { Text("Handover Title *") },
                        placeholder = { Text("e.g., Spring Boot Lab Deployment Handover") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("handover_title_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = sourceExpanded,
                            onExpandedChange = { sourceExpanded = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = sourceBatch,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Source Batch") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sourceExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(expanded = sourceExpanded, onDismissRequest = { sourceExpanded = false }) {
                                InstitutionalConstants.studentBatches.forEach { batch ->
                                    DropdownMenuItem(text = { Text(batch) }, onClick = { sourceBatch = batch; sourceExpanded = false })
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = destExpanded,
                            onExpandedChange = { destExpanded = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = destinationBatch,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Destination Batch") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = destExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(expanded = destExpanded, onDismissRequest = { destExpanded = false }) {
                                InstitutionalConstants.studentBatches.forEach { batch ->
                                    DropdownMenuItem(text = { Text(batch) }, onClick = { destinationBatch = batch; destExpanded = false })
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    ExposedDropdownMenuBox(
                        expanded = deptExpanded,
                        onExpandedChange = { deptExpanded = it }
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

                    Spacer(modifier = Modifier.height(10.dp))
                    ExposedDropdownMenuBox(
                        expanded = projectExpanded,
                        onExpandedChange = { projectExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedProjectTitle,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Attach Project Documentation") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = projectExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(expanded = projectExpanded, onDismissRequest = { projectExpanded = false }) {
                            availableProjects.forEach { project ->
                                DropdownMenuItem(
                                    text = { Text("${project.title} (${project.department})") },
                                    onClick = {
                                        selectedProjectId = project.id
                                        selectedProjectTitle = project.title
                                        if (docSummary.isBlank() || availableProjects.any { it.documentation == docSummary }) {
                                            docSummary = project.documentation.ifBlank { project.solution }
                                        }
                                        projectExpanded = false
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Custom Lab Documentation") },
                                onClick = {
                                    selectedProjectId = null
                                    selectedProjectTitle = "Custom Lab Documentation"
                                    projectExpanded = false
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = docSummary,
                        onValueChange = { docSummary = it },
                        label = { Text("Attached Documentation & Setup Notes *") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = lessonsLearned,
                        onValueChange = { lessonsLearned = it },
                        label = { Text("Important Lessons Learned *") },
                        placeholder = { Text("Key architectural takeaways, pitfalls to avoid, lab setup tips…") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("handover_lessons_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (validationError != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = validationError!!, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (title.isBlank() || docSummary.isBlank() || lessonsLearned.isBlank()) {
                                validationError = "Please enter a Handover Title, Documentation Summary, and Lessons Learned."
                            } else if (sourceBatch == destinationBatch) {
                                validationError = "Source Batch and Destination Batch should be different."
                            } else {
                                onSave(
                                    HandoverEntity(
                                        title = title.trim(),
                                        sourceBatch = sourceBatch,
                                        destinationBatch = destinationBatch,
                                        department = department,
                                        attachedProjectId = selectedProjectId,
                                        attachedProjectTitle = selectedProjectTitle,
                                        documentationSummary = docSummary.trim(),
                                        lessonsLearned = lessonsLearned.trim(),
                                        status = TransferStatus.IN_PROGRESS.name,
                                        createdBy = currentUser?.fullName ?: "Senior Batch Member"
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_handover_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Publish Batch Handover Record", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
