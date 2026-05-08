package com.example.smartbiz.screens.products

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProductScreen(navController: NavHostController, productId: String) {

    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Products") }
    var categoryExpanded by remember { mutableStateOf(false) }
    val isPreview = LocalInspectionMode.current
    var isLoading by remember { mutableStateOf(!isPreview) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var stockError by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Products", "Services")

    // Load existing product data
    LaunchedEffect(productId) {
        if (isPreview) {
            name = "Sample Product"
            price = "1500.0"
            selectedCategory = "Products"
            stock = "10"
            return@LaunchedEffect
        }
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("products")
            .document(productId)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    name = doc.getString("name") ?: ""
                    price = doc.getDouble("price")?.toString() ?: ""
                    selectedCategory = doc.getString("category") ?: "Products"
                    stock = doc.getLong("stock")?.toString() ?: "0"
                }
                isLoading = false
            }
            .addOnFailureListener { e ->
                Log.e("EDIT_PRODUCT", "Failed to load: ${e.message}")
                isLoading = false
            }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF000843))
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Edit Product / Service",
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
            label = { Text("Product / Service Name", color = Color.Black) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = nameError != null
        )
        if (nameError != null) Text(nameError!!, color = Color.Red, style = MaterialTheme.typography.bodySmall)

        Spacer(modifier = Modifier.height(16.dp))

        // Price
        OutlinedTextField(
            value = price,
            onValueChange = {
                price = it
                priceError = if (it.toDoubleOrNull() == null) "Enter a valid price" else null
            },
            label = { Text("Price (KES)", color = Color.Black) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = priceError != null
        )
        if (priceError != null) Text(priceError!!, color = Color.Red, style = MaterialTheme.typography.bodySmall)

        Spacer(modifier = Modifier.height(16.dp))

        // Category Dropdown
        ExposedDropdownMenuBox(
            expanded = categoryExpanded,
            onExpandedChange = { categoryExpanded = !categoryExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedCategory,
                onValueChange = {},
                readOnly = true,
                label = { Text("Category", color = Color.Black) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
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
                label = { Text("Stock Quantity", color = Color.Black) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = stockError != null
            )
            if (stockError != null) Text(stockError!!, color = Color.Red, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(32.dp))
        } else {
            Spacer(modifier = Modifier.height(16.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel", color = Color.Black)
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
                        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@Button
                        val updatedData = hashMapOf<String, Any>(
                            "name" to name,
                            "price" to price.toDouble(),
                            "category" to selectedCategory,
                            "stock" to if (selectedCategory == "Products") stock.toInt() else 0
                        )
                        FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(uid)
                            .collection("products")
                            .document(productId)
                            .update(updatedData)
                            .addOnSuccessListener {
                                Log.d("EDIT_PRODUCT", "Product updated")
                                navController.popBackStack()
                            }
                            .addOnFailureListener { e ->
                                Log.e("EDIT_PRODUCT", "Error: ${e.message}")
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

@Preview(showBackground = true)
@Composable
fun EditProductScreenPreview() {
    EditProductScreen(rememberNavController(), productId = "preview_id")
}