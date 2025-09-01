package com.mohsin.dailytaskmanager.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mohsin.dailytaskmanager.dataclass.Task
import com.mohsin.dailytaskmanager.utils.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskItem(
    task: Task,
    onToggleDone: () -> Unit,
    onDelete: () -> Unit,
    onArchive: () -> Unit = {},
    onEdit: () -> Unit = {},
    modifier: Modifier = Modifier,
    showArchive: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }
    
    val cardColor by animateColorAsState(
        targetValue = when {
            task.done -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            task.isArchived -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            else -> MaterialTheme.colorScheme.surface
        },
        label = "cardColor"
    )
    
    val contentAlpha by animateFloatAsState(
        targetValue = if (task.done || task.isArchived) 0.6f else 1f,
        label = "contentAlpha"
    )
    
    val checkboxScale by animateFloatAsState(
        targetValue = if (task.done) 1.1f else 1f,
        label = "checkboxScale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            width = 1.dp,
            color = task.priority.getColor().copy(alpha = 0.3f)
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Main content row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Priority indicator
                Surface(
                    modifier = Modifier.size(4.dp, 40.dp),
                    color = task.priority.getColor(),
                    shape = RoundedCornerShape(2.dp)
                ) {}
                
                // Checkbox
                Checkbox(
                    checked = task.done,
                    onCheckedChange = { onToggleDone() },
                    modifier = Modifier.scale(checkboxScale),
                    enabled = !task.isArchived
                )
                
                // Task content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(contentAlpha)
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = if (expanded) Int.MAX_VALUE else 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (task.done) MaterialTheme.colorScheme.outline 
                               else MaterialTheme.colorScheme.onSurface
                    )
                    
                    if (task.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = if (expanded) Int.MAX_VALUE else 2,
                            overflow = TextOverflow.Ellipsis,
                            color = if (task.done) MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                                   else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    // Category and tags row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Category chip
                        Surface(
                            color = task.category.getColor().copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.wrapContentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = task.category.getIcon(),
                                    contentDescription = null,
                                    tint = task.category.getColor(),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = task.category.getLabel(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = task.category.getColor()
                                )
                            }
                        }
                        
                        // Priority indicator
                        Surface(
                            color = task.priority.getColor().copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.wrapContentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = task.priority.getIcon(),
                                    contentDescription = null,
                                    tint = task.priority.getColor(),
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                    
                    // Due date and timestamps (when expanded)
                    if (expanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        task.dueDate?.let { dueDate ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (dueDate.isOverdue() && !task.done) 
                                        Icons.Default.Warning else Icons.Default.Schedule,
                                    contentDescription = "Due date",
                                    tint = if (dueDate.isOverdue() && !task.done) 
                                        MaterialTheme.colorScheme.error 
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Due: ${dueDate.toFormattedString()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (dueDate.isOverdue() && !task.done) 
                                        MaterialTheme.colorScheme.error 
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        
                        Text(
                            text = "Created: ${task.createdAt.toFormattedString()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        if (task.tags.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(task.tags.size) { index ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "#${task.tags[index]}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                // Action buttons
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!task.isArchived) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit task",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        
                        if (showArchive) {
                            IconButton(
                                onClick = onArchive,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Archive,
                                    contentDescription = "Archive task",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete task",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
