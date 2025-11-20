package com.smartrent.manager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.smartrent.manager.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    adminError: Boolean,
    tenantError: Boolean,
    onLogin: (String, String, UserRole) -> Unit
) {
    var selectedRole by remember { mutableStateOf(UserRole.Admin) }
    var adminUsername by remember { mutableStateOf("") }
    var adminPassword by remember { mutableStateOf("") }
    var tenantEmail by remember { mutableStateOf("") }
    var tenantPin by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "SmartRent Manager",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Empowering SDG 11 through inclusive housing data.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = selectedRole == UserRole.Admin,
                onClick = { selectedRole = UserRole.Admin },
                label = { Text("Admin") }
            )
            FilterChip(
                selected = selectedRole == UserRole.Tenant,
                onClick = { selectedRole = UserRole.Tenant },
                label = { Text("Tenant") }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        when (selectedRole) {
            UserRole.Admin -> {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = adminUsername,
                    onValueChange = { adminUsername = it },
                    label = { Text("Admin username") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = adminPassword,
                    onValueChange = { adminPassword = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                val adminMessage = if (adminError) {
                    "Credentials invalid. Hint: admin / SmartRent#11"
                } else {
                    "Use the credentials shared with the property owner."
                }
                Text(
                    text = adminMessage,
                    color = if (adminError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onLogin(adminUsername.trim(), adminPassword, UserRole.Admin) },
                    enabled = adminUsername.isNotBlank() && adminPassword.isNotBlank()
                ) {
                    Text("Sign in as owner")
                }
                TextButton(onClick = {
                    adminUsername = "admin"
                    adminPassword = "SmartRent#11"
                }) {
                    Text("Autofill demo credentials")
                }
            }

            UserRole.Tenant -> {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = tenantEmail,
                    onValueChange = { tenantEmail = it },
                    label = { Text("Tenant email") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = tenantPin,
                    onValueChange = { tenantPin = it.filter { char -> char.isDigit() }.take(6) },
                    label = { Text("Portal PIN") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                val tenantMessage = if (tenantError) {
                    "Portal PIN incorrect. Request a reset from your property manager."
                } else {
                    "Use the PIN shared with you at onboarding."
                }
                Text(
                    text = tenantMessage,
                    color = if (tenantError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onLogin(tenantEmail.trim(), tenantPin.trim(), UserRole.Tenant) },
                    enabled = tenantEmail.isNotBlank() && tenantPin.length >= 4
                ) {
                    Text("Access tenant portal")
                }
                TextButton(onClick = {
                    tenantEmail = "amahle@civicmail.org"
                    tenantPin = "4321"
                }) {
                    Text("Use demo tenant")
                }
            }
        }
    }
}

