package com.smartrent.manager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartrent.manager.data.local.LeaseDocumentEntity
import com.smartrent.manager.data.local.TenantEntity
import java.time.LocalDate

@Composable
fun DocumentsScreen(
    documents: List<LeaseDocumentEntity>,
    tenants: List<TenantEntity>,
    isAdmin: Boolean,
    currentTenantId: Long?,
    onSaveDocument: (LeaseDocumentEntity) -> Unit,
    onDeleteDocument: (LeaseDocumentEntity) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val visibleDocs = if (isAdmin) documents else documents.filter { it.tenantId == currentTenantId }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Digital documentation",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isAdmin) "Track all uploaded leases & IDs" else "Your submitted paperwork.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f, fill = true),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (visibleDocs.isEmpty()) {
                    item {
                        Text("No documents yet. Tap the + button to upload.", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    items(visibleDocs) { doc ->
                        DocumentRow(
                            doc = doc,
                            tenantName = tenants.firstOrNull { it.id == doc.tenantId }?.fullName ?: "Unknown tenant",
                            isAdmin = isAdmin,
                            onDelete = { onDeleteDocument(doc) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            onClick = { showDialog = true }
        ) {
            Icon(Icons.AutoMirrored.Outlined.Article, contentDescription = null)
        }
    }

    if (showDialog) {
        DocumentDialog(
            tenants = tenants,
            isAdmin = isAdmin,
            currentTenantId = currentTenantId,
            onDismiss = { showDialog = false },
            onSubmit = {
                onSaveDocument(it)
                showDialog = false
            }
        )
    }
}

@Composable
private fun DocumentRow(
    doc: LeaseDocumentEntity,
    tenantName: String,
    isAdmin: Boolean,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(doc.title, fontWeight = FontWeight.SemiBold)
                Text("${doc.documentType} • ${doc.status}", style = MaterialTheme.typography.bodySmall)
                Text("Tenant: $tenantName", style = MaterialTheme.typography.bodySmall)
                Text("Submitted ${doc.submittedDate}", style = MaterialTheme.typography.bodySmall)
            }
            if (isAdmin) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Delete document")
                }
            }
        }
    }
}

@Composable
private fun DocumentDialog(
    tenants: List<TenantEntity>,
    isAdmin: Boolean,
    currentTenantId: Long?,
    onDismiss: () -> Unit,
    onSubmit: (LeaseDocumentEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var docType by remember { mutableStateOf("Lease addendum") }
    var reference by remember { mutableStateOf("") }
    var tenantIdInput by remember {
        mutableStateOf(
            (currentTenantId ?: tenants.firstOrNull()?.id)?.toString().orEmpty()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val tenantId = tenantIdInput.toLongOrNull()
                        ?: currentTenantId
                        ?: tenants.firstOrNull()?.id
                        ?: return@Button
                    val tenant = tenants.firstOrNull { it.id == tenantId } ?: return@Button
                    onSubmit(
                        LeaseDocumentEntity(
                            tenantId = tenant.id,
                            propertyId = tenant.propertyId,
                            title = title.ifBlank { "Tenant upload" },
                            documentType = docType,
                            submittedDate = LocalDate.now().toString(),
                            fileReference = reference.ifBlank { "Provided offline" },
                            status = "Submitted"
                        )
                    )
                },
                enabled = title.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        title = { Text(if (isAdmin) "Add document" else "Upload document") },
        text = {
            Column {
                if (isAdmin) {
                    OutlinedTextField(
                        value = tenantIdInput,
                        onValueChange = { tenantIdInput = it.filter { char -> char.isDigit() } },
                        label = { Text("Tenant ID") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = docType,
                    onValueChange = { docType = it },
                    label = { Text("Type / category") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reference,
                    onValueChange = { reference = it },
                    label = { Text("Reference link or note") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}

