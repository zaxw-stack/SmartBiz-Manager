package com.example.smartbiz.screens.sales

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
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
import com.example.smartbiz.navigation.Routes
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.util.Date

data class Sale(
    val id: String = "",
    val invoiceNumber: String = "",
    val customerName: String = "",
    val date: String = "",
    val total: Double = 0.0,
    val status: String = "Cash",
    val createdAt: Date? = null
)

@Composable
fun SalesScreen(navController: NavHostController) {
    val isPreview = LocalInspectionMode.current
    val sales = remember {
        if (isPreview) {
            mutableStateListOf(
                Sale("1", "INV-001", "John Doe", "2023-10-01 10:30", 3 * 500.0, "Cash"),
                Sale("2", "INV-002", "Jane Smith", "2023-10-02 14:15", 5 * 500.0, "Credit")
            )
        } else {
            mutableStateListOf<Sale>()
        }
    }
    var isLoading by remember { mutableStateOf(!isPreview) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val totalSales = sales.sumOf { it.total }
    val totalCash = sales.filter { it.status == "Cash" }.sumOf { it.total }
    val totalMpesa = sales.filter { it.status == "Mpesa" }.sumOf { it.total }
    val totalCredit = sales.filter { it.status == "Credit" }.sumOf { it.total }

    LaunchedEffect(Unit) {
        if (isPreview) return@LaunchedEffect
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            errorMessage = "User not logged in."
            isLoading = false
            return@LaunchedEffect
        }

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("sales")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    errorMessage = "Failed to load sales."
                    isLoading = false
                    return@addSnapshotListener
                }
                sales.clear()
                snapshot?.documents?.forEach { doc ->
                    sales.add(
                        Sale(
                            id = doc.id,
                            invoiceNumber = doc.getString("invoiceNumber") ?: "",
                            customerName = doc.getString("customerName") ?: "",
                            date = doc.getString("date") ?: "",
                            total = doc.getDouble("totalAmount") ?: 0.0,
                            status = doc.getString("status") ?: "Cash",
                            createdAt = doc.getTimestamp("createdAt")?.toDate()
                        )
                    )
                }
                isLoading = false
            }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Routes.ROUTES_ADDSALE) },
                containerColor = Color(0xFF000843)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Sale", tint = Color.White)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Sales / Invoices",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFF4682B4),
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Summary Bar
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF000843)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Total Sales: KES ${"%.2f".format(totalSales)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SummaryChip(label = "Cash", amount = totalCash, color = Color(0xFF4CAF50))
                        SummaryChip(label = "Mpesa", amount = totalMpesa, color = Color(0xFF2196F3))
                        SummaryChip(label = "Credit", amount = totalCredit, color = Color(0xFFFF5722))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF000843))
                }
                errorMessage != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
                }
                sales.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.AttachMoney,
                            contentDescription = null,
                            tint = Color.LightGray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No sales yet.", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
                        Text("Tap + to add your first sale.", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                    }
                }
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sales) { sale ->
                        SaleCard(
                            sale = sale,
                            onDelete = { saleToDelete ->
                                val uid = FirebaseAuth.getInstance().currentUser?.uid
                                if (uid != null) {
                                    FirebaseFirestore.getInstance()
                                        .collection("users")
                                        .document(uid)
                                        .collection("sales")
                                        .document(saleToDelete.id)
                                        .delete()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SaleCard(
    sale: Sale,
    onDelete: (Sale) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Sale") },
            text = { Text("Are you sure you want to delete invoice ${sale.invoiceNumber}?") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(sale)
                    showDeleteDialog = false
                }) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {},
                onLongClick = { showDeleteDialog = true }
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF000843))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Invoice: ${sale.invoiceNumber}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text("Customer: ${sale.customerName}", style = MaterialTheme.typography.bodyMedium, color = Color.LightGray)
            Text("Date: ${sale.date}", style = MaterialTheme.typography.bodyMedium, color = Color.LightGray)
            Text("Total Paid: KES ${"%.2f".format(sale.total)}", style = MaterialTheme.typography.bodyMedium, color = Color.LightGray)
            Text(
                "Payment: ${sale.status}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = when (sale.status) {
                    "Cash" -> Color(0xFF4CAF50)
                    "Mpesa" -> Color(0xFF2196F3)
                    "Credit" -> Color(0xFFFF5722)
                    else -> Color.White
                }
            )
        }
    }
}

@Composable
fun SummaryChip(label: String, amount: Double, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
        Text(text = "KES ${"%.0f".format(amount)}", style = MaterialTheme.typography.bodySmall, color = Color.White)
    }
}

@Preview(showBackground = true)
@Composable
fun SalesScreenPreview() {
    SalesScreen(rememberNavController())
}