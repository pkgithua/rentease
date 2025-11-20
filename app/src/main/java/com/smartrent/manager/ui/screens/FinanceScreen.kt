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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import com.smartrent.manager.data.local.PropertyExpenseEntity
import com.smartrent.manager.data.local.RentPaymentEntity
import com.smartrent.manager.ui.format.formatCurrency

@Composable
fun FinanceScreen(
    payments: List<RentPaymentEntity>,
    expenses: List<PropertyExpenseEntity>,
    invoices: List<InvoiceSummary>,
    billingMonth: String,
    onBillingMonthChange: (String) -> Unit,
    onSavePayment: (RentPaymentEntity) -> Unit,
    onDeletePayment: (RentPaymentEntity) -> Unit,
    onSaveExpense: (PropertyExpenseEntity) -> Unit,
    onDeleteExpense: (PropertyExpenseEntity) -> Unit,
    canEdit: Boolean
) {
    var selectedTab by remember { mutableStateOf(0) }
    var showDialog by remember { mutableStateOf(false) }

    val fabVisible = canEdit && selectedTab != 2

    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Finance & billing center",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp),
                fontWeight = FontWeight.SemiBold
            )
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                    Text("Payments", modifier = Modifier.padding(12.dp))
                }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                    Text("Expenses", modifier = Modifier.padding(12.dp))
                }
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                    Text("Invoices", modifier = Modifier.padding(12.dp))
                }
            }

            when (selectedTab) {
                0 -> PaymentList(payments = payments, canEdit = canEdit, onDelete = onDeletePayment)
                1 -> ExpenseList(expenses = expenses, canEdit = canEdit, onDelete = onDeleteExpense)
                2 -> InvoiceList(
                    invoices = invoices,
                    billingMonth = billingMonth,
                    onBillingMonthChange = onBillingMonthChange
                )
            }
        }

        if (fabVisible) {
            FloatingActionButton(
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.BottomEnd)
                    .padding(16.dp),
                onClick = { showDialog = true }
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
            }
        }
    }

    if (showDialog && canEdit) {
        if (selectedTab == 0) {
            PaymentDialog(
                onDismiss = { showDialog = false },
                onSave = {
                    onSavePayment(it)
                    showDialog = false
                }
            )
        } else {
            ExpenseDialog(
                onDismiss = { showDialog = false },
                onSave = {
                    onSaveExpense(it)
                    showDialog = false
                }
            )
        }
    }
}

@Composable
private fun PaymentList(
    payments: List<RentPaymentEntity>,
    canEdit: Boolean,
    onDelete: (RentPaymentEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(payments) { payment ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tenant #${payment.tenantId}", fontWeight = FontWeight.SemiBold)
                    Text("Month: ${payment.billingMonth} • Status: ${payment.status}")
                    Text(
                        "Rent ${formatCurrency(payment.amount)} • Water ${formatCurrency(payment.waterCharge)} • Power ${formatCurrency(payment.electricityCharge)}"
                    )
                    Text("Paid on ${payment.paymentDate}")
                    if (canEdit) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { onDelete(payment) }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseList(
    expenses: List<PropertyExpenseEntity>,
    canEdit: Boolean,
    onDelete: (PropertyExpenseEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(expenses) { expense ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("${expense.category} - ${expense.billingMonth}", fontWeight = FontWeight.SemiBold)
                    Text("Amount ${formatCurrency(expense.amount)} for property #${expense.propertyId}")
                    Text(expense.notes)
                    if (canEdit) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { onDelete(expense) }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InvoiceList(
    invoices: List<InvoiceSummary>,
    billingMonth: String,
    onBillingMonthChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            value = billingMonth,
            onValueChange = onBillingMonthChange,
            label = { Text("Billing month (YYYY-MM)") }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(invoices) { invoice ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(invoice.tenantName, fontWeight = FontWeight.SemiBold)
                        Text("Property: ${invoice.propertyName}")
                        Text("Billing month: ${invoice.billingMonth}")
                        Text(
                        "Rent ${formatCurrency(invoice.rentPortion)} • Water ${formatCurrency(invoice.waterPortion)} • Power ${formatCurrency(invoice.electricityPortion)}"
                        )
                    Text("Total due: ${formatCurrency(invoice.totalDue)}")
                        Text("Status: ${invoice.status}")
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentDialog(
    onDismiss: () -> Unit,
    onSave: (RentPaymentEntity) -> Unit
) {
    var tenantId by remember { mutableStateOf("") }
    var propertyId by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var water by remember { mutableStateOf("0") }
    var electricity by remember { mutableStateOf("0") }
    var month by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Paid") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                onSave(
                    RentPaymentEntity(
                        tenantId = tenantId.toLongOrNull() ?: 0,
                        propertyId = propertyId.toLongOrNull() ?: 0,
                        amount = amount.toDoubleOrNull() ?: 0.0,
                        waterCharge = water.toDoubleOrNull() ?: 0.0,
                        electricityCharge = electricity.toDoubleOrNull() ?: 0.0,
                        billingMonth = month,
                        paymentDate = date,
                        status = status
                    )
                )
            }, enabled = tenantId.isNotBlank() && month.isNotBlank()) { Text("Save payment") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Record rent payment") },
        text = {
            Column {
                OutlinedTextField(value = tenantId, onValueChange = { tenantId = it }, label = { Text("Tenant ID") })
                OutlinedTextField(value = propertyId, onValueChange = { propertyId = it }, label = { Text("Property ID") })
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Rent amount") })
                OutlinedTextField(value = water, onValueChange = { water = it }, label = { Text("Water charge") })
                OutlinedTextField(
                    value = electricity,
                    onValueChange = { electricity = it },
                    label = { Text("Electricity charge") }
                )
                OutlinedTextField(value = month, onValueChange = { month = it }, label = { Text("Billing month (YYYY-MM)") })
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Payment date (YYYY-MM-DD)") })
                OutlinedTextField(value = status, onValueChange = { status = it }, label = { Text("Status") })
            }
        }
    )
}

@Composable
private fun ExpenseDialog(
    onDismiss: () -> Unit,
    onSave: (PropertyExpenseEntity) -> Unit
) {
    var propertyId by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Water") }
    var amount by remember { mutableStateOf("") }
    var month by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        PropertyExpenseEntity(
                            propertyId = propertyId.toLongOrNull() ?: 0,
                            category = category,
                            amount = amount.toDoubleOrNull() ?: 0.0,
                            billingMonth = month,
                            notes = notes
                        )
                    )
                },
                enabled = propertyId.isNotBlank() && month.isNotBlank()
            ) { Text("Save expense") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Map property expense") },
        text = {
            Column {
                OutlinedTextField(value = propertyId, onValueChange = { propertyId = it }, label = { Text("Property ID") })
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount") })
                OutlinedTextField(value = month, onValueChange = { month = it }, label = { Text("Billing month (YYYY-MM)") })
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") })
            }
        }
    )
}

