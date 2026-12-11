package com.example.ui.screens.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GraphNode
import com.example.model.GraphNodeType
import com.example.ui.components.CampusCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealTertiary
import com.example.viewmodel.KnowledgeGraphUiState
import kotlin.math.hypot

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KnowledgeGraphScreen(
    uiState: KnowledgeGraphUiState,
    onSelectCluster: (String) -> Unit,
    onSelectNode: (String) -> Unit,
    onOpenProject: (Long) -> Unit,
    onOpenError: (Long) -> Unit
) {
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val textMeasurer = rememberTextMeasurer()

    val nodeColors = remember {
        mapOf(
            GraphNodeType.LANGUAGE to NavyPrimary,
            GraphNodeType.TECHNOLOGY to RoyalSecondary,
            GraphNodeType.PROJECT to TealTertiary,
            GraphNodeType.ERROR to ErrorRed,
            GraphNodeType.SOLUTION to SuccessGreen
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "Knowledge Graph",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Drag to pan • Tap any node to inspect Language → Stack → Project → Error → Solution chains",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Cluster Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(uiState.graphData.clusters) { cluster ->
                    FilterChip(
                        selected = uiState.selectedCluster == cluster,
                        onClick = {
                            onSelectCluster(cluster)
                            panOffset = Offset.Zero
                        },
                        label = { Text(cluster) }
                    )
                }
            }

            // Legend Row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GraphNodeType.entries.forEach { type ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(nodeColors[type] ?: NavyPrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = type.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Interactive Canvas Card
            CampusCard(
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val selectedId = uiState.selectedNode?.id
                    val nodePositions = remember(uiState.visibleNodes, canvasSize, panOffset, zoomScale) {
                        computeNodePositions(uiState.visibleNodes, panOffset, zoomScale)
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF8FAFC))
                            .onSizeChanged { canvasSize = it }
                            .pointerInput(uiState.visibleNodes) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    panOffset += dragAmount
                                }
                            }
                            .pointerInput(uiState.visibleNodes, panOffset, zoomScale) {
                                detectTapGestures { tapOffset ->
                                    val positions = computeNodePositions(uiState.visibleNodes, panOffset, zoomScale)
                                    val hitRadius = 38f * zoomScale.coerceIn(0.8f, 1.4f)
                                    val hit = uiState.visibleNodes.firstOrNull { node ->
                                        val center = positions[node.id] ?: return@firstOrNull false
                                        hypot(tapOffset.x - center.x, tapOffset.y - center.y) <= hitRadius
                                    }
                                    if (hit != null) {
                                        onSelectNode(hit.id)
                                    }
                                }
                            }
                            .testTag("knowledge_graph_canvas")
                    ) {
                        // Subtle architectural dot grid
                        val step = 44f * zoomScale
                        var gx = (panOffset.x % step)
                        while (gx < size.width) {
                            var gy = (panOffset.y % step)
                            while (gy < size.height) {
                                drawCircle(
                                    color = Color(0xFFCBD5E1).copy(alpha = 0.55f),
                                    radius = 1.6f,
                                    center = Offset(gx, gy)
                                )
                                gy += step
                            }
                            gx += step
                        }

                        // Draw Edges
                        uiState.visibleEdges.forEach { edge ->
                            val start = nodePositions[edge.fromId] ?: return@forEach
                            val end = nodePositions[edge.toId] ?: return@forEach
                            val isHighlighted = selectedId != null && (edge.fromId == selectedId || edge.toId == selectedId)

                            drawLine(
                                color = if (isHighlighted) RoyalSecondary else Color(0xFF94A3B8).copy(alpha = 0.65f),
                                start = start,
                                end = end,
                                strokeWidth = if (isHighlighted) 5f else 2.5f,
                                pathEffect = if (isHighlighted) null else PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                            )

                            val mid = Offset((start.x + end.x) / 2f, (start.y + end.y) / 2f - 14f)
                            if (zoomScale >= 0.75f) {
                                val edgeLayout = textMeasurer.measure(
                                    text = edge.relationship,
                                    style = TextStyle(
                                        fontSize = 10.sp,
                                        color = if (isHighlighted) RoyalSecondary else Color(0xFF64748B),
                                        fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                )
                                drawText(
                                    textLayoutResult = edgeLayout,
                                    topLeft = Offset(mid.x - edgeLayout.size.width / 2f, mid.y)
                                )
                            }
                        }

                        // Draw Nodes
                        uiState.visibleNodes.forEach { node ->
                            val center = nodePositions[node.id] ?: return@forEach
                            val isSelected = node.id == selectedId
                            val baseColor = nodeColors[node.type] ?: NavyPrimary
                            val radius = (if (isSelected) 28f else 22f) * zoomScale.coerceIn(0.75f, 1.3f)

                            if (isSelected) {
                                drawCircle(
                                    color = baseColor.copy(alpha = 0.2f),
                                    radius = radius + 10f,
                                    center = center
                                )
                                drawCircle(
                                    color = baseColor,
                                    radius = radius + 4f,
                                    center = center,
                                    style = Stroke(width = 3f)
                                )
                            }

                            drawCircle(
                                color = baseColor,
                                radius = radius,
                                center = center
                            )

                            // Node short tag inside circle
                            val badgeChar = when (node.type) {
                                GraphNodeType.LANGUAGE -> "L"
                                GraphNodeType.TECHNOLOGY -> "T"
                                GraphNodeType.PROJECT -> "P"
                                GraphNodeType.ERROR -> "E"
                                GraphNodeType.SOLUTION -> "S"
                            }
                            val badgeLayout = textMeasurer.measure(
                                text = badgeChar,
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            drawText(
                                textLayoutResult = badgeLayout,
                                topLeft = Offset(
                                    center.x - badgeLayout.size.width / 2f,
                                    center.y - badgeLayout.size.height / 2f
                                )
                            )

                            // Node Label below circle
                            val labelLayout = textMeasurer.measure(
                                text = node.label,
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = Color(0xFF172033)
                                )
                            )
                            drawText(
                                textLayoutResult = labelLayout,
                                topLeft = Offset(
                                    center.x - labelLayout.size.width / 2f,
                                    center.y + radius + 6f
                                )
                            )
                        }
                    }

                    // Zoom & Reset Controls
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        shadowElevation = 2.dp
                    ) {
                        Row {
                            IconButton(onClick = { zoomScale = (zoomScale + 0.15f).coerceAtMost(1.5f) }) {
                                Icon(Icons.Outlined.ZoomIn, contentDescription = "Zoom In", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { zoomScale = (zoomScale - 0.15f).coerceAtLeast(0.65f) }) {
                                Icon(Icons.Outlined.ZoomOut, contentDescription = "Zoom Out", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = {
                                zoomScale = 1f
                                panOffset = Offset.Zero
                            }) {
                                Icon(Icons.Outlined.CenterFocusStrong, contentDescription = "Reset Graph View", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Selected Node Details Panel
            val selected = uiState.selectedNode
            if (selected != null) {
                val nodeColor = nodeColors[selected.type] ?: NavyPrimary
                val connectedEdges = uiState.visibleEdges.filter { it.fromId == selected.id || it.toId == selected.id }
                val nodeLookup = uiState.visibleNodes.associateBy { it.id }

                CampusCard(modifier = Modifier.testTag("graph_selected_node_card")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = selected.type.label,
                            containerColor = nodeColor.copy(alpha = 0.14f),
                            contentColor = nodeColor
                        )
                        Text(
                            text = selected.cluster,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = selected.label,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = selected.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (selected.metadata.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            selected.metadata.forEach { (k, v) ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "$k: $v",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (connectedEdges.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Connected Relationships",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            connectedEdges.forEach { edge ->
                                val otherId = if (edge.fromId == selected.id) edge.toId else edge.fromId
                                val otherNode = nodeLookup[otherId]
                                if (otherNode != null) {
                                    val directionLabel = if (edge.fromId == selected.id) {
                                        "→ ${edge.relationship} → ${otherNode.label}"
                                    } else {
                                        "${otherNode.label} → ${edge.relationship} → (this)"
                                    }
                                    Surface(
                                        onClick = { onSelectNode(otherNode.id) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = directionLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = RoyalSecondary,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (selected.linkedProjectId != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onOpenProject(selected.linkedProjectId) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Open Linked Project in Vault")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    } else if (selected.linkedErrorId != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onOpenError(selected.linkedErrorId) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Open Error & Verified Solution")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun computeNodePositions(
    nodes: List<GraphNode>,
    panOffset: Offset,
    zoomScale: Float
): Map<String, Offset> {
    val startX = 95f
    val colSpacing = 185f
    val startY = 85f
    val rowSpacing = 120f

    return nodes.associate { node ->
        val x = (startX + node.columnIndex * colSpacing) * zoomScale + panOffset.x
        val y = (startY + node.rowWeight * rowSpacing) * zoomScale + panOffset.y
        node.id to Offset(x, y)
    }
}
