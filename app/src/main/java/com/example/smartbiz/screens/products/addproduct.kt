package com.example.smartbiz.screens.products

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Inventory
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    navController: NavHostController,
    onSuccess: () -> Unit = {}
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Products") }
    var categoryExpanded by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var stockError by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Products", "Services")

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
            text = "Add Product / Service",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF000843),
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Name
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                nameError = if (it.isBlank()) "Name is required" else null
            },
            label = { Text("Product / Service Name") },
            leadingIcon = {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color(0xFF000843))
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = nameError != null,
            colors = textFieldColors,
            enabled = !isLoading
        )
        if (nameError != null) {
            Text(
                nameError!!, color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Price
        OutlinedTextField(
            value = price,
            onValueChange = {
                price = it
                priceError = if (it.toDoubleOrNull() == null) "Enter a valid price" else null
            },
            label = { Text("Price (KES)") },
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

        // Stock (hidden for Services)
        if (selectedCategory == "Products") {
            OutlinedTextField(
                value = stock,
                onValueChange = {
                    stock = it
                    stockError = if (it.toIntOrNull() == null) "Enter a valid quantity" else null
                },
                label = { Text("Stock Quantity") },
                leadingIcon = {
                    Icon(Icons.Default.Inventory, contentDescription = null, tint = Color(0xFF000843))
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = stockError != null,
                colors = textFieldColors,
                enabled = !isLoading
            )
            if (stockError != null) {
                Text(
                    stockError!!, color = Color.Red,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
        } else {
            Spacer(modifier = Modifier.height(16.dp))
        }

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
                    nameError = if (name.isBlank()) "Name is required" else null
                    priceError = if (price.toDoubleOrNull() == null) "Enter a valid price" else null
                    if (selectedCategory == "Products") {
                        stockError = if (stock.toIntOrNull() == null) "Enter a valid quantity" else null
                    }

                    val hasErrors = nameError != null || priceError != null ||
                            (selectedCategory == "Products" && stockError != null)

                    if (!hasErrors) {
                        isLoading = true
                        errorMessage = null
                        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: run {
                            isLoading = false
                            return@Button
                        }
                        val productData = hashMapOf(
                            "name" to name,
                            "price" to price.toDouble(),
                            "category" to selectedCategory,
                            "stock" to if (selectedCategory == "Products") stock.toInt() else 0,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                        FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(uid)
                            .collection("products")
                            .add(productData)
                            .addOnSuccessListener {
                                Log.d("ADD_PRODUCT", "Product saved")
                                isLoading = false
                                onSuccess()
                            }
                            .addOnFailureListener { e ->
                                Log.e("ADD_PRODUCT", "Error: ${e.message}")
                                isLoading = false
                                errorMessage = e.message ?: "Failed to save product"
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
fun AddProductScreenPreview() {
    AddProductScreen(rememberNavController())
}