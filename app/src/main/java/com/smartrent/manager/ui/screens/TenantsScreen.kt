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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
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
import com.smartrent.manager.data.local.LeaseDocumentEntity
import com.smartrent.manager.data.local.RentalUnitEntity
import com.smartrent.manager.data.local.TenantEntity

@Composable
fun TenantsScreen(
    tenants: List<TenantEntity>,
    units: List<RentalUnitEntity>,
    documents: List<LeaseDocumentEntity>,
    activePropertyId: Long?,
    searchQuery: String,
    onSearchChanged: (String) -> Unit,
    onSaveTenant: (TenantEntity) -> Unit,
    onDeleteTenant: (TenantEntity) -> Unit,
    onSaveLeaseDocument: (LeaseDocumentEntity) -> Unit,
    onDeleteLeaseDocument: (LeaseDocumentEntity) -> Unit,
    onLeaseStatusChange: (Long, Boolean, String, String) -> Unit
) {
    var showTenantDialog by remember { mutableStateOf(false) }
    var editingTenant by remember { mutableStateOf<TenantEntity?>(null) }
    var showLeaseDialog by remember { mutableStateOf(false) }
    var tenantForLease by remember { mutableStateOf<TenantEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                value = searchQuery,
                onValueChange = onSearchChanged,
                label = { Text("Search tenants") },
                trailingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) }
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tenants) { tenant ->
                    val tenantDocs = documents.filter { it.tenantId == tenant.id }
                    TenantCard(
                        tenant = tenant,
                        unit = units.firstOrNull { it.id == tenant.unitId },
                        documents = tenantDocs,
                        onEdit = {
                            editingTenant = tenant
                            showTenantDialog = true
                        },
                        onDelete = { onDeleteTenant(tenant) },
                        onLeaseClick = {
                            tenantForLease = tenant
                            showLeaseDialog = true
                        },
                        onDeleteDocument = onDeleteLeaseDocument
                    )
                }
            }
        }

        FloatingActionButton(
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomEnd)
                .padding(16.dp),
            onClick = {
                editingTenant = null
                showTenantDialog = true
            }
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null)
        }
    }

    if (showTenantDialog) {
        TenantDialog(
            initial = editingTenant,
            units = units,
            activePropertyId = activePropertyId,
            onDismiss = { showTenantDialog = false },
            onSave = {
                onSaveTenant(it)
                showTenantDialog = false
            }
        )
    }

    val tenantLease = tenantForLease
    if (showLeaseDialog && tenantLease != null) {
        LeaseDialog(
            tenant = tenantLease,
            onDismiss = { showLeaseDialog = false },
            onSaveDocument = {
                onSaveLeaseDocument(it)
            },
            onLeaseStatusChange = { signed, docNote, docRef ->
                onLeaseStatusChange(tenantLease.id, signed, docNote, docRef)
                showLeaseDialog = false
            }
        )
    }
}

@Composable
private fun TenantCard(
    tenant: TenantEntity,
    unit: RentalUnitEntity?,
    documents: List<LeaseDocumentEntity>,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onLeaseClick: () -> Unit,
    onDeleteDocument: (LeaseDocumentEntity) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(tenant.fullName, style = MaterialTheme.typography.titleMedium)
                    Text("${tenant.phone} • ${tenant.email}", style = MaterialTheme.typography.bodySmall)
                }
                Row {
                    IconButton(onClick = onEdit) { Icon(Icons.Outlined.Edit, null) }
                    IconButton(onClick = onLeaseClick) { Icon(Icons.AutoMirrored.Outlined.Article, null) }
                    IconButton(onClick = onDelete) { Icon(Icons.Outlined.Delete, null) }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Assigned unit: ${unit?.name ?: "Unassigned"} (${unit?.unitType ?: "--"})")
            Text("Move-in: ${tenant.moveInDate}")
            Text(
                text = if (tenant.leaseSigned) "Lease signed on ${tenant.leaseSignedDate}" else "Lease pending signature",
                color = if (tenant.leaseSigned) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
            )
            if (tenant.personalDocsNote.isNotBlank()) {
                Text("Docs: ${tenant.personalDocsNote}", style = MaterialTheme.typography.bodySmall)
            }
            if (documents.isNotEmpty()) {
                Text(
                    text = "Tenant documents",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp)
                )
                documents.forEach { doc ->
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text("${doc.title} (${doc.documentType})")
                            Text("Status: ${doc.status} | ${doc.submittedDate}", style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = { onDeleteDocument(doc) }) { Text("Remove") }
                    }
                }
            }
        }
    }
}

@Composable
private fun TenantDialog(
    initial: TenantEntity?,
    units: List<RentalUnitEntity>,
    activePropertyId: Long?,
    onDismiss: () -> Unit,
    onSave: (TenantEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.fullName ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var moveIn by remember { mutableStateOf(initial?.moveInDate ?: "") }
    var unitId by remember { mutableStateOf(initial?.unitId?.toString() ?: "") }
    var propertyId by remember { mutableStateOf((initial?.propertyId ?: activePropertyId ?: 0L).toString()) }
    var portalPin by remember { mutableStateOf(initial?.tenantPortalPin ?: "0000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                onSave(
                    TenantEntity(
                        id = initial?.id ?: 0,
                        propertyId = propertyId.toLongOrNull()
                            ?: units.firstOrNull { it.id.toString() == unitId }?.propertyId
                            ?: initial?.propertyId
                            ?: 0,
                        unitId = unitId.toLongOrNull(),
                        fullName = name,
                        phone = phone,
                        email = email,
                        moveInDate = moveIn,
                        leaseSigned = initial?.leaseSigned ?: false,
                        leaseSignedDate = initial?.leaseSignedDate,
                        personalDocsNote = initial?.personalDocsNote ?: "",
                        leaseDocumentUri = initial?.leaseDocumentUri ?: "",
                        tenantPortalPin = portalPin.ifBlank { "0000" }
                    )
                )
            }, enabled = name.isNotBlank() && moveIn.isNotBlank()) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text(if (initial == null) "New tenant" else "Edit tenant") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full name") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") })
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
                OutlinedTextField(
                    value = moveIn,
                    onValueChange = { moveIn = it },
                    label = { Text("Move-in date (YYYY-MM-DD)") }
                )
                OutlinedTextField(
                    value = unitId,
                    onValueChange = { unitId = it },
                    label = { Text("Unit ID (optional)") },
                    placeholder = { Text("e.g. ${units.firstOrNull()?.id ?: 1}") }
                )
                OutlinedTextField(
                    value = propertyId,
                    onValueChange = { propertyId = it },
                    label = { Text("Property ID") }
                )
                OutlinedTextField(
                    value = portalPin,
                    onValueChange = { portalPin = it.filter { char -> char.isDigit() }.take(6) },
                    label = { Text("Tenant portal PIN") },
                    placeholder = { Text("e.g. 1234") }
                )
            }
        }
    )
}

@Composable
private fun LeaseDialog(
    tenant: TenantEntity,
    onDismiss: () -> Unit,
    onSaveDocument: (LeaseDocumentEntity) -> Unit,
    onLeaseStatusChange: (Boolean, String, String) -> Unit
) {
    var signed by remember { mutableStateOf(tenant.leaseSigned) }
    var note by remember { mutableStateOf(tenant.personalDocsNote) }
    var docTitle by remember { mutableStateOf("") }
    var docType by remember { mutableStateOf("ID Document") }
    var docReference by remember { mutableStateOf(tenant.leaseDocumentUri) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                onLeaseStatusChange(signed, note, docReference)
            }) { Text("Save lease status") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        title = { Text("Lease & documents for ${tenant.fullName}") },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Lease signed?")
                    TextButton(onClick = { signed = !signed }) {
                        Text(if (signed) "Signed" else "Pending")
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Document notes") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = docReference,
                    onValueChange = { docReference = it },
                    label = { Text("Lease / doc reference") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Submit supporting document", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = docTitle,
                    onValueChange = { docTitle = it },
                    label = { Text("Document title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = docType,
                    onValueChange = { docType = it },
                    label = { Text("Document type") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    modifier = Modifier.padding(top = 8.dp),
                    onClick = {
                        onSaveDocument(
                            LeaseDocumentEntity(
                                tenantId = tenant.id,
                                propertyId = tenant.propertyId,
                                title = docTitle.ifBlank { "Supporting document" },
                                documentType = docType,
                                submittedDate = java.time.LocalDate.now().toString(),
                                fileReference = docReference,
                                status = if (signed) "Signed" else "Pending Signature"
                            )
                        )
                        docTitle = ""
                    },
                    enabled = docTitle.isNotBlank()
                ) {
                    Text("Attach to digital file")
                }
            }
        }
    )
}

