package com.smartrent.manager.ui.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import com.smartrent.manager.data.local.PropertyEntity

@Composable
fun PropertySelector(
    properties: List<PropertyEntity>,
    selectedPropertyId: Long?,
    onPropertySelected: (Long?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedProperty = properties.firstOrNull { it.id == selectedPropertyId }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.wrapContentSize()
    ) {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Outlined.LocationOn, contentDescription = "Select property")
        }
        TextButton(onClick = { expanded = true }) {
            Text(selectedProperty?.name ?: "All properties")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("All properties") },
                onClick = {
                    onPropertySelected(null)
                    expanded = false
                }
            )
            properties.forEach { property ->
                DropdownMenuItem(
                    text = { Text(property.name) },
                    onClick = {
                        onPropertySelected(property.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

