package com.example.ui.screens.errors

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ThumbUp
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ErrorEntryEntity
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
import com.example.viewmodel.ErrorKnowledgeUiState

@Composable
fun ErrorKnowledgeScreen(
    uiState: ErrorKnowledgeUiState,
    onSearchChange: (String) -> Unit,
    onLanguageSelect: (String) -> Unit,
    onAddError: () -> Unit,
    onOpenError: (Long) -> Unit,
    onToggleHelpful: (ErrorEntryEntity) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddError,
                containerColor = NavyPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_error_fab")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Log Technical Error")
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
                            text = "Error Knowledge Base",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Verified root causes and reproducible lab fixes across languages",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search error title, exception, or root cause…") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("error_search_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.availableLanguages) { lang ->
                            FilterChip(
                                selected = uiState.selectedLanguage == lang,
                                onClick = { onLanguageSelect(lang) },
                                label = { Text(lang) }
                            )
                        }
                    }
                }

                if (uiState.errors.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Outlined.BugReport,
                            title = "No Errors Found",
                            description = "Try clearing the language filter or tap + to document a new technical error and verified fix."
                        )
                    }
                } else {
                    items(uiState.errors, key = { it.id }) { error ->
                        ErrorSummaryCard(
                            error = error,
                            onClick = { onOpenError(error.id) },
                            onToggleHelpful = { onToggleHelpful(error) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }
}

@Composable
private fun ErrorSummaryCard(
    error: ErrorEntryEntity,
    onClick: () -> Unit,
    onToggleHelpful: () -> Unit
) {
    val status = VerificationStatus.fromString(error.verificationStatus)

    CampusCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("error_card_${error.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TechTagChip(label = error.programmingLanguage)
                TechTagChip(label = error.frameworkContext)
            }
            VerificationBadge(status = status)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = error.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = error.rootCause,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "By ${error.createdBy}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                onClick = onToggleHelpful,
                shape = RoundedCornerShape(8.dp),
                color = if (error.markedHelpfulByUser) RoyalSecondary.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.testTag("helpful_button_${error.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (error.markedHelpfulByUser) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = "Mark solution helpful",
                        tint = if (error.markedHelpfulByUser) RoyalSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${error.helpfulCount} Helpful",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (error.markedHelpfulByUser) RoyalSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ErrorDetailScreen(
    error: ErrorEntryEntity?,
    currentUser: UserEntity?,
    onBack: () -> Unit,
    onToggleHelpful: (ErrorEntryEntity) -> Unit,
    onUpdateVerification: (ErrorEntryEntity, VerificationStatus) -> Unit
) {
    val role = UserRole.fromString(currentUser?.role ?: UserRole.STUDENT.name)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Error & Solution Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        if (error == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Error entry not found.")
            }
            return@Scaffold
        }

        val status = VerificationStatus.fromString(error.verificationStatus)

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
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TechTagChip(label = error.programmingLanguage)
                            TechTagChip(label = error.frameworkContext)
                        }
                        VerificationBadge(status = status)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = error.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Documented by ${error.createdBy}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                CodeSnippetBlock(
                    title = "Observed Error / Stack Trace",
                    code = error.symptom
                )

                CampusCard {
                    Text(
                        text = "Root Cause Analysis",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = error.rootCause,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                CampusCard {
                    Text(
                        text = "Verified Technical Solution",
                        style = MaterialTheme.typography.titleMedium,
                        color = SuccessGreen
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error.verifiedSolution,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { onToggleHelpful(error) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (error.markedHelpfulByUser) SuccessGreen else RoyalSecondary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (error.markedHelpfulByUser) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (error.markedHelpfulByUser) "Marked Helpful (${error.helpfulCount})"
                            else "Mark Solution Helpful (${error.helpfulCount})"
                        )
                    }
                }

                if (role.canVerifyKnowledge) {
                    CampusCard {
                        Text(
                            text = "${role.displayName} Solution Verification",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onUpdateVerification(error, VerificationStatus.VERIFIED) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                Text("Verify Solution")
                            }
                            OutlinedButton(
                                onClick = { onUpdateVerification(error, VerificationStatus.NEEDS_REVISION) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Needs Revision", color = WarningAmber)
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
fun AddErrorScreen(
    currentUser: UserEntity?,
    onSave: (ErrorEntryEntity) -> Unit,
    onBack: () -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var language by rememberSaveable { mutableStateOf(InstitutionalConstants.languages.first()) }
    var frameworkContext by rememberSaveable { mutableStateOf("") }
    var symptom by rememberSaveable { mutableStateOf("") }
    var rootCause by rememberSaveable { mutableStateOf("") }
    var solution by rememberSaveable { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    var langExpanded by remember { mutableStateOf(false) }
    val userRole = UserRole.fromString(currentUser?.role ?: UserRole.STUDENT.name)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Add Technical Error") },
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
                        label = { Text("Error Title *") },
                        placeholder = { Text("e.g., Spring Boot CORS Pre-Flight 403") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("error_title_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = langExpanded,
                            onExpandedChange = { langExpanded = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = language,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Language") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = langExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(expanded = langExpanded, onDismissRequest = { langExpanded = false }) {
                                InstitutionalConstants.languages.forEach { lang ->
                                    DropdownMenuItem(text = { Text(lang) }, onClick = { language = lang; langExpanded = false })
                                }
                            }
                        }

                        OutlinedTextField(
                            value = frameworkContext,
                            onValueChange = { frameworkContext = it },
                            label = { Text("Framework / Tool") },
                            placeholder = { Text("Spring, Room, Git") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = symptom,
                        onValueChange = { symptom = it },
                        label = { Text("Error Message / Symptom *") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = rootCause,
                        onValueChange = { rootCause = it },
                        label = { Text("Root Cause *") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = solution,
                        onValueChange = { solution = it },
                        label = { Text("Verified Solution Steps *") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (validationError != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = validationError!!, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (title.isBlank() || symptom.isBlank() || rootCause.isBlank() || solution.isBlank()) {
                                validationError = "Please fill in Title, Symptom, Root Cause, and Solution."
                            } else {
                                val initialStatus = if (userRole.canVerifyKnowledge) {
                                    VerificationStatus.VERIFIED
                                } else {
                                    VerificationStatus.PENDING_REVIEW
                                }
                                onSave(
                                    ErrorEntryEntity(
                                        title = title.trim(),
                                        programmingLanguage = language,
                                        frameworkContext = frameworkContext.trim().ifBlank { "General" },
                                        symptom = symptom.trim(),
                                        rootCause = rootCause.trim(),
                                        verifiedSolution = solution.trim(),
                                        verificationStatus = initialStatus.name,
                                        helpfulCount = 1,
                                        createdBy = currentUser?.fullName ?: "Campus Member"
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_error_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save to Error Knowledge Base", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
