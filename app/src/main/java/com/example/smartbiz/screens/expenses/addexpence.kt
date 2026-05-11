package com.example.smartbiz.screens.expenses

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    navController: NavHostController,
    onSuccess: () -> Unit = {}
) {
    var vendor by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Food & Drinks") }
    var categoryExpanded by remember { mutableStateOf(false) }
    var date by remember {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        mutableStateOf(sdf.format(Date()))
    }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var vendorError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Food & Drinks", "Rent", "Utilities", "Supplies", "Transport", "Other")

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color(0xFF000843),
        unfocusedTextColor = Color(0xFF000843),
        focusedBorderColor = Color(0xFF000843),
        unfocusedBorderColor = Color.LightGray,
        cursorColor = Color(0xFF000843),
        focusedLabelColor = Color(0xFF000843),
        unfocusedLabelColor = Color.Gray
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Add Expense",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF000843),
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Vendor
        OutlinedTextField(
            value = vendor,
            onValueChange = {
                vendor = it
                vendorError = if (it.isBlank()) "Vendor name is required" else null
            },
            label = { Text("Vendor / Paid To") },
            leadingIcon = {
                Icon(Icons.Default.Store, contentDescription = null, tint = Color(0xFF000843))
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = vendorError != null,
            colors = textFieldColors,
            enabled = !isLoading
        )
        if (vendorError != null) {
            Text(
                vendorError!!, color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Category Dropdown
        ExposedDropdownMenuBox(
            expanded = categoryExpanded,
            onExpandedChange = { if (!isLoading) categoryExpanded = !categoryExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedCategory,
                onValueChange = {},
                readOnly = true,
                label = { Text("Category") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
                colors = textFieldColors,
                enabled = !isLoading
            )
            ExposedDropdownMenu(
                expanded = categoryExpanded,
                onDismissRequest = { categoryExpanded = false }
            ) {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category) },
                        onClick = {
                            selectedCategory = category
                            categoryExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Amount
        OutlinedTextField(
            value = amount,
            onValueChange = {
                amount = it
                amountError = if (it.toDoubleOrNull() == null) "Enter a valid amount" else null
            },
            label = { Text("Amount (KES)") },
            leadingIcon = {
                Icon(Icons.Default.AttachMoney, contentDescription = null, tint = Color(0xFF000843))
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = amountError != null,
            colors = textFieldColors,
            enabled = !isLoading
        )
        if (amountError != null) {
            Text(
                amountError!!, color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Date
        OutlinedTextField(
            value = date,
            onValueChange = { date = it },
            label = { Text("Date (dd/MM/yyyy)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            trailingIcon = {
                Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color(0xFF000843))
            },
            colors = textFieldColors,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Error Message
        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.weight(1f),
                enabled = !isLoading
            ) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    vendorError = if (vendor.isBlank()) "Vendor name is required" else null
                    amountError = if (amount.toDoubleOrNull() == null) "Enter a valid amount" else null

                    if (vendorError == null && amountError == null) {
                        isLoading = true
                        errorMessage = null
                        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: run {
                            isLoading = false
                            return@Button
                        }
                        val expenseData = hashMapOf(
                            "vendor" to vendor,
                            "category" to selectedCategory,
                            "amount" to amount.toDouble(),
                            "date" to date,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                        FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(uid)
                            .collection("expenses")
                            .add(expenseData)
                            .addOnSuccessListener {
                                Log.d("ADD_EXPENSE", "Expense saved")
                                isLoading = false
                                onSuccess()
                            }
                            .addOnFailureListener { e ->
                                Log.e("ADD_EXPENSE", "Error: ${e.message}")
                                isLoading = false
                                errorMessage = e.message ?: "Failed to save expense"
                            }
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF000843))
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Save", color = Color.White)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddExpenseScreenPreview() {
    AddExpenseScreen(rememberNavController())
}