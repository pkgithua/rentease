package com.smartrent.manager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartrent.manager.data.local.MaintenanceIssueEntity
import com.smartrent.manager.data.local.TenantEntity

@Composable
fun IssuesScreen(
    issues: List<MaintenanceIssueEntity>,
    tenants: List<TenantEntity>,
    onSaveIssue: (MaintenanceIssueEntity) -> Unit,
    onDeleteIssue: (MaintenanceIssueEntity) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var editingIssue by remember { mutableStateOf<MaintenanceIssueEntity?>(null) }

    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(issues) { issue ->
                val tenant = tenants.firstOrNull { it.id == issue.tenantId }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(issue.title, style = MaterialTheme.typography.titleMedium)
                                Text("Tenant: ${tenant?.fullName ?: "Common area"}")
                            }
                            Row {
                                IconButton(onClick = {
                                    editingIssue = issue
                                    showDialog = true
                                }) { Icon(Icons.Outlined.Edit, null) }
                                IconButton(onClick = { onDeleteIssue(issue) }) { Icon(Icons.Outlined.Delete, null) }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(issue.description)
                        Text("Reported ${issue.reportedDate}")
                        Text(
                            text = issue.status,
                            color = if (issue.status.equals("Resolved", true)) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.error
                        )
                        TextButton(
                            onClick = {
                                onSaveIssue(issue.copy(status = if (issue.status == "Pending") "Resolved" else "Pending"))
                            }
                        ) {
                            Icon(Icons.Outlined.TaskAlt, contentDescription = null)
                            Text("Toggle status", modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomEnd)
                .padding(16.dp),
            onClick = {
                editingIssue = null
                showDialog = true
            }
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null)
        }
    }

    if (showDialog) {
        IssueDialog(
            initial = editingIssue,
            onDismiss = { showDialog = false },
            onSave = {
                onSaveIssue(it)
                showDialog = false
            }
        )
    }
}

@Composable
private fun IssueDialog(
    initial: MaintenanceIssueEntity?,
    onDismiss: () -> Unit,
    onSave: (MaintenanceIssueEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var propertyId by remember { mutableStateOf(initial?.propertyId?.toString() ?: "") }
    var tenantId by remember { mutableStateOf(initial?.tenantId?.toString() ?: "") }
    var date by remember { mutableStateOf(initial?.reportedDate ?: java.time.LocalDate.now().toString()) }
    var status by remember { mutableStateOf(initial?.status ?: "Pending") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        MaintenanceIssueEntity(
                            id = initial?.id ?: 0,
                            propertyId = propertyId.toLongOrNull() ?: 0,
                            tenantId = tenantId.toLongOrNull(),
                            title = title,
                            description = description,
                            reportedDate = date,
                            status = status
                        )
                    )
                },
                enabled = title.isNotBlank() && propertyId.isNotBlank()
            ) { Text("Save issue") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text(if (initial == null) "New maintenance issue" else "Edit issue") },
        text = {
            Column {
                OutlinedTextField(value = propertyId, onValueChange = { propertyId = it }, label = { Text("Property ID") })
                OutlinedTextField(value = tenantId, onValueChange = { tenantId = it }, label = { Text("Tenant ID") })
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Issue title") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Reported date") })
                OutlinedTextField(value = status, onValueChange = { status = it }, label = { Text("Status") })
            }
        }
    )
}

