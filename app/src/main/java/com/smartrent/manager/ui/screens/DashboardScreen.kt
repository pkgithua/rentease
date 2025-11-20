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
import androidx.compose.material.icons.outlined.AddBusiness
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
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
import com.smartrent.manager.data.InvoiceSummary
import com.smartrent.manager.data.DashboardSnapshot
import com.smartrent.manager.data.local.LeaseDocumentEntity
import com.smartrent.manager.data.local.MaintenanceIssueEntity
import com.smartrent.manager.data.local.PropertyEntity
import com.smartrent.manager.data.local.PropertyExpenseEntity
import com.smartrent.manager.data.local.RentalUnitEntity
import com.smartrent.manager.data.local.TenantEntity
import com.smartrent.manager.ui.format.formatCurrency

@Composable
fun DashboardScreen(
    snapshot: DashboardSnapshot,
    properties: List<PropertyEntity>,
    units: List<RentalUnitEntity>,
    issues: List<MaintenanceIssueEntity>,
    expenses: List<PropertyExpenseEntity>,
    invoices: List<InvoiceSummary>,
    documents: List<LeaseDocumentEntity>,
    currentTenant: TenantEntity?,
    isAdmin: Boolean,
    onSaveProperty: (PropertyEntity) -> Unit,
    onDeleteProperty: (PropertyEntity) -> Unit
) {
    var showPropertyDialog by remember { mutableStateOf(false) }
    var editingProperty by remember { mutableStateOf<PropertyEntity?>(null) }

    val activeProperty = currentTenant?.let { tenant ->
        properties.firstOrNull { it.id == tenant.propertyId }
    }

    if (isAdmin) {
        AdminDashboardContent(
            snapshot = snapshot,
            properties = properties,
            units = units,
            issues = issues,
            expenses = expenses,
            onEditProperty = { editingProperty = it; showPropertyDialog = true },
            onAddProperty = {
                editingProperty = null
                showPropertyDialog = true
            },
            onDeleteProperty = onDeleteProperty
        )
    } else {
        TenantDashboardContent(
            tenant = currentTenant,
            property = activeProperty,
            invoices = invoices,
            documents = documents
        )
    }

    if (showPropertyDialog) {
        PropertyDialog(
            initial = editingProperty,
            onDismiss = { showPropertyDialog = false },
            onSave = {
                onSaveProperty(it)
                showPropertyDialog = false
            }
        )
    }
}

@Composable
private fun AdminDashboardContent(
    snapshot: DashboardSnapshot,
    properties: List<PropertyEntity>,
    units: List<RentalUnitEntity>,
    issues: List<MaintenanceIssueEntity>,
    expenses: List<PropertyExpenseEntity>,
    onEditProperty: (PropertyEntity) -> Unit,
    onAddProperty: () -> Unit,
    onDeleteProperty: (PropertyEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        item {
            Text(
                text = "Impact dashboard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard(
                    title = "Total units",
                    value = snapshot.totalUnits.toString(),
                    icon = Icons.Outlined.Apartment,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Occupied",
                    value = snapshot.occupiedUnits.toString(),
                    icon = Icons.Outlined.Build,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard(
                    title = "Pending issues",
                    value = snapshot.pendingIssues.toString(),
                    icon = Icons.Outlined.Assessment,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Outstanding (KES)",
                    value = formatCurrency(snapshot.outstandingInvoices),
                    icon = Icons.Outlined.Assessment,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Sustainable cities insight",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Track inclusive housing stock, utilities and maintenance to keep SDG 11 promises on resilient, affordable communities.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Properties (${properties.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = onAddProperty) {
                    Icon(Icons.Outlined.AddBusiness, contentDescription = null)
                    Text("Add property", modifier = Modifier.padding(start = 6.dp))
                }
            }
        }
        items(properties) { property ->
            PropertyCard(
                property = property,
                units = units.filter { it.propertyId == property.id },
                issues = issues.filter { it.propertyId == property.id },
                expenses = expenses.filter { it.propertyId == property.id },
                onEdit = { onEditProperty(property) },
                onDelete = { onDeleteProperty(property) }
            )
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(120.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = null)
            Text(text = value, style = MaterialTheme.typography.headlineMedium)
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun PropertyCard(
    property: PropertyEntity,
    units: List<RentalUnitEntity>,
    issues: List<MaintenanceIssueEntity>,
    expenses: List<PropertyExpenseEntity>,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(property.name, style = MaterialTheme.typography.titleMedium)
                    Text(property.location, style = MaterialTheme.typography.bodySmall)
                }
                Row {
                    TextButton(onClick = onEdit) { Text("Edit") }
                    TextButton(onClick = onDelete) { Text("Delete") }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Units: ${units.size} | Occupied: ${units.count { it.isOccupied }}")
            Text("Issues pending: ${issues.count { it.status.equals("Pending", true) }}")
            val utilities = expenses
                .filter { it.category.equals("Water", true) || it.category.equals("Electricity", true) }
                .sumOf { it.amount }
            Text("Utility spend (latest): ${formatCurrency(utilities)}")
            Text("Owner: ${property.owner} • ${property.contact}")
        }
    }
}

@Composable
private fun TenantDashboardContent(
    tenant: TenantEntity?,
    property: PropertyEntity?,
    invoices: List<InvoiceSummary>,
    documents: List<LeaseDocumentEntity>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Resident overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(tenant?.fullName ?: "Tenant profile unavailable")
                    property?.let {
                        Text("Property: ${it.name} • ${it.location}")
                        Text("Owner contact: ${it.owner} • ${it.contact}")
                    }
                    tenant?.unitId?.let {
                        Text("Assigned unit: ${it}")
                    }
                    tenant?.moveInDate?.let {
                        Text("Move-in date: $it")
                    }
                }
            }
        }
        item {
            val outstanding = invoices.filter { it.status.contains("Pending", true) || it.status.contains("Ready", true) }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Billing summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    val totalDue = outstanding.sumOf { it.totalDue }
                    Text("Outstanding balance: ${formatCurrency(totalDue)}", style = MaterialTheme.typography.titleLarge)
                    outstanding.take(3).forEach { invoice ->
                        Text("${invoice.billingMonth}: ${formatCurrency(invoice.totalDue)} • ${invoice.status}")
                    }
                    if (outstanding.isEmpty()) {
                        Text("All caught up! 🎉")
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Documents", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (documents.isEmpty()) {
                        Text("No digital files yet. Upload a lease or ID document from the Docs tab.")
                    } else {
                        documents.take(4).forEach { doc ->
                            Text("${doc.title} • ${doc.status} • ${doc.submittedDate}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PropertyDialog(
    initial: PropertyEntity?,
    onDismiss: () -> Unit,
    onSave: (PropertyEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var code by remember { mutableStateOf(initial?.code ?: "") }
    var location by remember { mutableStateOf(initial?.location ?: "") }
    var owner by remember { mutableStateOf(initial?.owner ?: "") }
    var contact by remember { mutableStateOf(initial?.contact ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        PropertyEntity(
                            id = initial?.id ?: 0,
                            name = name,
                            code = code,
                            location = location,
                            owner = owner,
                            contact = contact,
                            notes = notes
                        )
                    )
                },
                enabled = name.isNotBlank() && code.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        title = { Text(if (initial == null) "New property" else "Edit property") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Code") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = owner,
                    onValueChange = { owner = it },
                    label = { Text("Owner") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = { Text("Contact") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}

