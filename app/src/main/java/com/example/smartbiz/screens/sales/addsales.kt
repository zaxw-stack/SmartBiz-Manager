package com.example.smartbiz.screens.sales

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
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
fun AddSaleScreen(
    navController: NavHostController,
    onSuccess: () -> Unit = {}
) {
    var productName by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var pricePerUnit by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var selectedPayment by remember { mutableStateOf("Cash") }
    var paymentExpanded by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var productError by remember { mutableStateOf<String?>(null) }
    var quantityError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }

    val paymentMethods = listOf("Cash", "Mpesa", "Credit")
    val total = (quantity.toDoubleOrNull() ?: 0.0) * (pricePerUnit.toDoubleOrNull() ?: 0.0)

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
            text = "Record New Sale",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF000843),
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Product Name
        OutlinedTextField(
            value = productName,
            onValueChange = {
                productName = it
                productError = if (it.isBlank()) "Product name is required" else null
            },
            label = { Text("Product / Service Name") },
            leadingIcon = {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color(0xFF000843))
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = productError != null,
            colors = textFieldColors,
            enabled = !isLoading
        )
        if (productError != null) {
            Text(
                productError!!, color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Customer Name
        OutlinedTextField(
            value = customerName,
            onValueChange = { customerName = it },
            label = { Text("Customer Name (Optional)") },
            leadingIcon = {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF000843))
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = textFieldColors,
            enabled = !isLoading
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Quantity
        OutlinedTextField(
            value = quantity,
            onValueChange = {
                quantity = it
                quantityError = if (it.toDoubleOrNull() == null) "Enter valid quantity" else null
            },
            label = { Text("Quantity") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = quantityError != null,
            colors = textFieldColors,
            enabled = !isLoading
        )
        if (quantityError != null) {
            Text(
                quantityError!!, color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Price Per Unit
        OutlinedTextField(
            value = pricePerUnit,
            onValueChange = {
                pricePerUnit = it
                priceError = if (it.toDoubleOrNull() == null) "Enter valid price" else null
            },
            label = { Text("Price per Unit (KES)") },
            leadingIcon = {
                Icon(Icons.Default.AttachMoney, contentDescription = null, tint = Color(0xFF000843))
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = priceError != null,
            colors = textFieldColors,
            enabled = !isLoading
        )
        if (priceError != null) {
            Text(
                priceError!!, color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Payment Method Dropdown
        ExposedDropdownMenuBox(
            expanded = paymentExpanded,
            onExpandedChange = { if (!isLoading) paymentExpanded = !paymentExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedPayment,
                onValueChange = {},
                readOnly = true,
                label = { Text("Payment Method") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = paymentExpanded) },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
                colors = textFieldColors,
                enabled = !isLoading
            )
            ExposedDropdownMenu(
                expanded = paymentExpanded,
                onDismissRequest = { paymentExpanded = false }
            ) {
                paymentMethods.forEach { method ->
                    DropdownMenuItem(
                        text = { Text(method) },
                        onClick = {
                            selectedPayment = method
                            paymentExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Total Preview
        if (total > 0.0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Amount:", fontWeight = FontWeight.Bold, color = Color(0xFF000843))
                    Text(
                        "KES ${"%.2f".format(total)}",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF000843)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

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

        Spacer(modifier = Modifier.height(8.dp))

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
                    productError = if (productName.isBlank()) "Product name is required" else null
                    quantityError = if (quantity.toDoubleOrNull() == null) "Enter valid quantity" else null
                    priceError = if (pricePerUnit.toDoubleOrNull() == null) "Enter valid price" else null

                    if (productError == null && quantityError == null && priceError == null) {
                        isLoading = true
                        errorMessage = null
                        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: run {
                            isLoading = false
                            return@Button
                        }
                        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                        val invoiceNumber = "INV-${System.currentTimeMillis() % 100000}"
                        val saleData = hashMapOf(
                            "invoiceNumber" to invoiceNumber,
                            "productName" to productName,
                            "customerName" to customerName,
                            "quantity" to quantity.toDouble(),
                            "pricePerUnit" to pricePerUnit.toDouble(),
                            "totalAmount" to total,
                            "status" to selectedPayment,
                            "date" to sdf.format(Date()),
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                        FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(uid)
                            .collection("sales")
                            .add(saleData)
                            .addOnSuccessListener {
                                Log.d("ADD_SALE", "Sale recorded")
                                isLoading = false
                                onSuccess()
                            }
                            .addOnFailureListener { e ->
                                Log.e("ADD_SALE", "Error: ${e.message}")
                                isLoading = false
                                errorMessage = e.message ?: "Failed to save sale"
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
fun AddSaleScreenPreview() {
    AddSaleScreen(rememberNavController())
}