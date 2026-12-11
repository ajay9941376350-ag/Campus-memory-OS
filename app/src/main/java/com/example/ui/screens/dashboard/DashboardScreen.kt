package com.example.ui.screens.dashboard

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityEntity
import com.example.data.local.UserEntity
import com.example.model.UserRole
import com.example.ui.components.CampusCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LocalDemoBanner
import com.example.ui.components.RoleBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalContainer
import com.example.ui.theme.RoyalSecondary
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealTertiary
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer
import com.example.viewmodel.DashboardUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    user: UserEntity,
    uiState: DashboardUiState,
    onOpenVault: () -> Unit,
    onOpenErrors: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenGraph: () -> Unit,
    onOpenTransfer: () -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onLogout: () -> Unit
) {
    val role = UserRole.fromString(user.role)
    var showAccountMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Institutional Header + Welcome Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NavyPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "CAMPUS MEMORY OS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF93C5FD)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Welcome back, ${user.fullName}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${user.department} • ${user.academicBatch}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCBD5E1)
                                )
                            }
                            Box {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RoleBadge(role = role)
                                    IconButton(
                                        onClick = { showAccountMenu = true },
                                        modifier = Modifier.testTag("dashboard_account_menu_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                                            contentDescription = "Account & Role Switcher",
                                            tint = Color.White
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = showAccountMenu,
                                    onDismissRequest = { showAccountMenu = false }
                                ) {
                                    UserRole.entries.forEach { targetRole ->
                                        DropdownMenuItem(
                                            text = { Text("Switch Demo: ${targetRole.displayName}") },
                                            onClick = {
                                                showAccountMenu = false
                                                onSwitchRole(targetRole)
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Sign Out (Local Demo)") },
                                        onClick = {
                                            showAccountMenu = false
                                            onLogout()
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        // Search bar shortcut inside hero header
                        Surface(
                            onClick = onOpenSearch,
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dashboard_search_bar")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = "Smart Search",
                                    tint = Color(0xFFCBD5E1),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Search projects, errors, solutions, or lab docs…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE2E8F0),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            item {
                LocalDemoBanner(
                    subtitle = "Local-Only Demo Mode (${role.displayName}) • Stored on device in Room & DataStore"
                )
            }

            // Role-specific Governance Banner for Faculty / HOD / Admin
            if (role.canVerifyKnowledge || role.canApproveTransfer) {
                item {
                    CampusCard(
                        onClick = if (role.canApproveTransfer) onOpenTransfer else onOpenVault
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(WarningContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PendingActions,
                                    contentDescription = null,
                                    tint = WarningAmber
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${role.displayName} Governance Queue",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${uiState.pendingReviews} record(s) awaiting review, solution verification, or HOD transfer certification.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // KPI Metrics Row: Total Projects, Verified Knowledge, Saved Solutions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        label = "Total Projects",
                        value = uiState.totalProjects.toString(),
                        icon = Icons.Outlined.FolderSpecial,
                        accentBg = RoyalContainer,
                        accentTint = RoyalSecondary,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenVault
                    )
                    MetricCard(
                        label = "Verified Knowledge",
                        value = uiState.verifiedKnowledge.toString(),
                        icon = Icons.Outlined.Verified,
                        accentBg = SuccessContainer,
                        accentTint = SuccessGreen,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenErrors
                    )
                    MetricCard(
                        label = "Saved Solutions",
                        value = uiState.savedSolutions.toString(),
                        icon = Icons.Outlined.BookmarkAdded,
                        accentBg = TealContainer,
                        accentTint = TealTertiary,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenErrors
                    )
                }
            }

            // Quick-Action Cards (All 5 required)
            item {
                SectionHeader(
                    title = "Quick Actions",
                    subtitle = "Core institutional knowledge modules"
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionCard(
                            title = "Project Vault",
                            subtitle = "${uiState.totalProjects} archived builds",
                            icon = Icons.Outlined.FolderSpecial,
                            tint = RoyalSecondary,
                            onClick = onOpenVault,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_action_vault")
                        )
                        QuickActionCard(
                            title = "Error Knowledge Base",
                            subtitle = "${uiState.totalErrors} debugged issues",
                            icon = Icons.Outlined.BugReport,
                            tint = Color(0xFFB91C1C),
                            onClick = onOpenErrors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_action_errors")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionCard(
                            title = "Smart Search",
                            subtitle = "Local keyword index",
                            icon = Icons.Outlined.Search,
                            tint = NavyPrimary,
                            onClick = onOpenSearch,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_action_search")
                        )
                        QuickActionCard(
                            title = "Knowledge Graph",
                            subtitle = "Visual node explorer",
                            icon = Icons.Outlined.AccountTree,
                            tint = TealTertiary,
                            onClick = onOpenGraph,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_action_graph")
                        )
                    }
                    QuickActionCard(
                        title = "Batch Transfer",
                        subtitle = "${uiState.totalHandovers} senior-to-junior handover packs & lessons learned",
                        icon = Icons.Outlined.SwapHoriz,
                        tint = WarningAmber,
                        onClick = onOpenTransfer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_action_transfer")
                    )
                }
            }

            // Recent Activities Feed
            item {
                SectionHeader(
                    title = "Recent Activities",
                    subtitle = "Latest knowledge updates across departments"
                )
            }

            if (uiState.recentActivities.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Outlined.History,
                        title = "No Recent Activity",
                        description = "Add a project, error fix, or batch handover to record institutional activity."
                    )
                }
            } else {
                items(uiState.recentActivities.take(8), key = { it.id }) { activity ->
                    ActivityRowCard(activity = activity)
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    accentBg: Color,
    accentTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CampusCard(
        onClick = onClick,
        contentPadding = PaddingValues(12.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(accentBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CampusCard(
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
        modifier = modifier
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ActivityRowCard(activity: ActivityEntity) {
    val formatter = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }
    CampusCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = activity.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(
                text = activity.category,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = activity.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${activity.actorName} (${activity.actorRole}) • ${formatter.format(Date(activity.timestamp))}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
