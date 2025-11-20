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
import com.smartrent.manager.data.local.RentalUnitEntity
import com.smartrent.manager.data.local.TenantEntity
import com.smartrent.manager.ui.format.formatCurrency

@Composable
fun UnitsScreen(
    units: List<RentalUnitEntity>,
    tenants: List<TenantEntity>,
    onSaveUnit: (RentalUnitEntity) -> Unit,
    onDeleteUnit: (RentalUnitEntity) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var editingUnit by remember { mutableStateOf<RentalUnitEntity?>(null) }

    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(units) { unit ->
                val occupant = tenants.firstOrNull { it.unitId == unit.id }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(unit.name, style = MaterialTheme.typography.titleMedium)
                                Text("${unit.unitType} • ${formatCurrency(unit.monthlyRent)}/month")
                            }
                            Row {
                                IconButton(onClick = {
                                    editingUnit = unit
                                    showDialog = true
                                }) { Icon(Icons.Outlined.Edit, null) }
                                IconButton(onClick = { onDeleteUnit(unit) }) { Icon(Icons.Outlined.Delete, null) }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Bedrooms ${unit.bedrooms} • Baths ${unit.bathrooms}")
                        Text(
                            text = if (unit.isOccupied) "Occupied by ${occupant?.fullName ?: "tenant"}"
                            else "Vacant",
                            color = if (unit.isOccupied) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                        if (unit.notes.isNotBlank()) {
                            Text(unit.notes, style = MaterialTheme.typography.bodySmall)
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
                editingUnit = null
                showDialog = true
            }
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null)
        }
    }

    if (showDialog) {
        UnitDialog(
            initial = editingUnit,
            onDismiss = { showDialog = false },
            onSave = {
                onSaveUnit(it)
                showDialog = false
            }
        )
    }
}

@Composable
private fun UnitDialog(
    initial: RentalUnitEntity?,
    onDismiss: () -> Unit,
    onSave: (RentalUnitEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var type by remember { mutableStateOf(initial?.unitType ?: "") }
    var rent by remember { mutableStateOf(initial?.monthlyRent?.toString() ?: "") }
    var bedrooms by remember { mutableStateOf(initial?.bedrooms?.toString() ?: "1") }
    var baths by remember { mutableStateOf(initial?.bathrooms?.toString() ?: "1") }
    var propertyId by remember { mutableStateOf(initial?.propertyId?.toString() ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        RentalUnitEntity(
                            id = initial?.id ?: 0,
                            propertyId = propertyId.toLongOrNull() ?: 0,
                            name = name,
                            unitType = type,
                            monthlyRent = rent.toDoubleOrNull() ?: 0.0,
                            bedrooms = bedrooms.toIntOrNull() ?: 1,
                            bathrooms = baths.toIntOrNull() ?: 1,
                            isOccupied = initial?.isOccupied ?: false,
                            notes = notes
                        )
                    )
                },
                enabled = name.isNotBlank() && propertyId.isNotBlank()
            ) { Text("Save unit") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text(if (initial == null) "New rental unit" else "Edit rental unit") },
        text = {
            Column {
                OutlinedTextField(value = propertyId, onValueChange = { propertyId = it }, label = { Text("Property ID") })
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Unit name/code") })
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Unit type") })
                OutlinedTextField(value = rent, onValueChange = { rent = it }, label = { Text("Monthly rent") })
                OutlinedTextField(value = bedrooms, onValueChange = { bedrooms = it }, label = { Text("Bedrooms") })
                OutlinedTextField(value = baths, onValueChange = { baths = it }, label = { Text("Bathrooms") })
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") })
            }
        }
    )
}

