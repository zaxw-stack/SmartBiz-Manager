package com.example.smartbiz.screens.sales

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSaleScreen(navController: NavHostController, saleId: String) {

    var productName by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var pricePerUnit by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var selectedPayment by remember { mutableStateOf("Cash") }
    var paymentExpanded by remember { mutableStateOf(false) }

    var productError by remember { mutableStateOf<String?>(null) }
    var quantityError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }

    val paymentMethods = listOf("Cash", "Mpesa", "Credit")

    val total = (quantity.toDoubleOrNull() ?: 0.0) * (pricePerUnit.toDoubleOrNull() ?: 0.0)

    LaunchedEffect(saleId) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("sales")
            .document(saleId)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    productName = doc.getString("productName") ?: ""
                    customerName = doc.getString("customerName") ?: ""
                    quantity = doc.get("quantity")?.toString() ?: ""
                    pricePerUnit = doc.get("pricePerUnit")?.toString() ?: ""
                    selectedPayment = doc.getString("status") ?: "Cash"
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Edit Sale",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF4682B4),
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = productName,
            onValueChange = {
                productName = it
                productError = if (it.isBlank()) "Product name is required" else null
            },
            label = { Text("Product / Service Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = productError != null
        )
        if (productError != null) Text(productError!!, color = Color.Red, style = MaterialTheme.typography.bodySmall)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = customerName,
            onValueChange = { customerName = it },
            label = { Text("Customer Name (Optional)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = quantity,
            onValueChange = {
                quantity = it
                quantityError = if (it.toDoubleOrNull() == null) "Enter valid quantity" else null
            },
            label = { Text("Quantity") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = quantityError != null
        )
        if (quantityError != null) Text(quantityError!!, color = Color.Red, style = MaterialTheme.typography.bodySmall)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = pricePerUnit,
            onValueChange = {
                pricePerUnit = it
                priceError = if (it.toDoubleOrNull() == null) "Enter valid price" else null
            },
            label = { Text("Price per Unit (KES)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = priceError != null
        )
        if (priceError != null) Text(priceError!!, color = Color.Red, style = MaterialTheme.typography.bodySmall)

        Spacer(modifier = Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = paymentExpanded,
            onExpandedChange = { paymentExpanded = !paymentExpanded },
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
                    .fillMaxWidth()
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
                    Text("KES ${"%.2f".format(total)}", fontWeight = FontWeight.Bold, color = Color(0xFF000843))
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    productError = if (productName.isBlank()) "Product name is required" else null
                    quantityError = if (quantity.toDoubleOrNull() == null) "Enter valid quantity" else null
                    priceError = if (pricePerUnit.toDoubleOrNull() == null) "Enter valid price" else null

                    if (productError == null && quantityError == null && priceError == null) {
                        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@Button
                        
                        val saleData = mapOf(
                            "productName" to productName,
                            "customerName" to customerName,
                            "quantity" to quantity.toDouble(),
                            "pricePerUnit" to pricePerUnit.toDouble(),
                            "totalAmount" to total,
                            "status" to selectedPayment
                        )

                        FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(uid)
                            .collection("sales")
                            .document(saleId)
                            .update(saleData)
                            .addOnSuccessListener {
                                Log.d("EDIT_SALE", "Sale updated")
                                navController.popBackStack()
                            }
                            .addOnFailureListener { e ->
                                Log.e("EDIT_SALE", "Error: ${e.message}")
                            }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF000843))
            ) {
                Text("Update", color = Color.White)
            }
        }
    }
}
