package com.example.smartbiz.screens.reportscreen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.util.*

data class ReportSale(
    val productName: String = "",
    val customerName: String = "",
    val total: Double = 0.0,
    val status: String = "",
    val date: String = "",
    val timestamp: Date? = null
)

data class ReportExpense(
    val vendor: String = "",
    val category: String = "",
    val amount: Double = 0.0,
    val date: String = "",
    val timestamp: Date? = null
)

@Composable
fun ReportsScreen(navController: NavHostController) {

    var selectedPeriod by remember { mutableStateOf("Monthly") }
    val periods = listOf("Daily", "Weekly", "Monthly")

    val sales = remember { mutableStateListOf<ReportSale>() }
    val expenses = remember { mutableStateListOf<ReportExpense>() }
    var salesLoaded by remember { mutableStateOf(false) }
    var expensesLoaded by remember { mutableStateOf(false) }
    val isLoading = !salesLoaded || !expensesLoaded

    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: run {
            salesLoaded = true
            expensesLoaded = true
            return@LaunchedEffect
        }
        val userDoc = FirebaseFirestore.getInstance().collection("users").document(uid)

        userDoc.collection("sales")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null || snapshot == null) {
                    salesLoaded = true
                    return@addSnapshotListener
                }
                sales.clear()
                snapshot.documents.forEach { doc ->
                    sales.add(
                        ReportSale(
                            productName = doc.getString("productName") ?: "",
                            customerName = doc.getString("customerName") ?: "",
                            total = doc.getDouble("totalAmount") ?: 0.0,
                            status = doc.getString("status") ?: "Cash",
                            date = doc.getString("date") ?: "",
                            timestamp = doc.getTimestamp("createdAt")?.toDate()
                        )
                    )
                }
                salesLoaded = true
            }

        userDoc.collection("expenses")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null || snapshot == null) {
                    expensesLoaded = true
                    return@addSnapshotListener
                }
                expenses.clear()
                snapshot.documents.forEach { doc ->
                    expenses.add(
                        ReportExpense(
                            vendor = doc.getString("vendor") ?: "",
                            category = doc.getString("category") ?: "",
                            amount = doc.getDouble("amount") ?: 0.0,
                            date = doc.getString("date") ?: "",
                            timestamp = doc.getTimestamp("createdAt")?.toDate()
                        )
                    )
                }
                expensesLoaded = true
            }
    }

    // Filter by selected period
    val now = Calendar.getInstance()

    fun isInPeriod(timestamp: Date?): Boolean {
        // No timestamp = always show
        if (timestamp == null) return true
        val cal = Calendar.getInstance().apply { time = timestamp }
        return when (selectedPeriod) {
            "Daily" -> cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR) &&
                    cal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
            "Weekly" -> cal.get(Calendar.WEEK_OF_YEAR) == now.get(Calendar.WEEK_OF_YEAR) &&
                    cal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
            "Monthly" -> cal.get(Calendar.MONTH) == now.get(Calendar.MONTH) &&
                    cal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
            else -> true
        }
    }

    val filteredSales = sales.filter { isInPeriod(it.timestamp) }
    val filteredExpenses = expenses.filter { isInPeriod(it.timestamp) }

    // Computed KPIs
    val totalSales = filteredSales.sumOf { it.total }
    val totalExpenses = filteredExpenses.sumOf { it.amount }
    val netProfit = totalSales - totalExpenses
    val totalCash = filteredSales.filter { it.status == "Cash" }.sumOf { it.total }
    val totalMpesa = filteredSales.filter { it.status == "Mpesa" }.sumOf { it.total }
    val totalCredit = filteredSales.filter { it.status == "Credit" }.sumOf { it.total }

    val topProducts = filteredSales
        .groupBy { it.productName }
        .mapValues { entry -> entry.value.sumOf { it.total } }
        .entries.sortedByDescending { it.value }
        .take(5)

    Scaffold { paddingValues ->
        if (isLoading) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color =Color(0xFF4682B4))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Loading reports...", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                item {
                    Text(
                        text = "Reports",
                        style = MaterialTheme.typography.headlineMedium,
                        color =Color(0xFF4682B4),
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Black
                    )
                }

                // Period Selector
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        periods.forEach { period ->
                            FilterChip(
                                selected = selectedPeriod == period,
                                onClick = { selectedPeriod = period },
                                label = { Text(period) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF000843),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // Summary Cards
                item {
                    Text(
                        "Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color =Color(0xFF4682B4)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReportKpiCard(
                            title = "Revenue",
                            value = "KES ${"%.0f".format(totalSales)}",
                            color = Color(0xFF0000FF),
                            modifier = Modifier.weight(1f)
                        )
                        ReportKpiCard(
                            title = "Expenses",
                            value = "KES ${"%.0f".format(totalExpenses)}",
                            color = Color(0xFF4682B4),
                            modifier = Modifier.weight(1f)
                        )
                        ReportKpiCard(
                            title = "Net Profit",
                            value = "KES ${"%.0f".format(netProfit)}",
                            color = if (netProfit >= 0) Color(0xFF00FF00) else Color(0xFFB71C1C),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Payment Breakdown
                item {
                    Text(
                        "Sales by Payment",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color =Color(0xFF4682B4)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF000843)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PaymentBreakdownItem("Cash", totalCash, Color(0xFF4CAF50))
                            PaymentBreakdownItem("Mpesa", totalMpesa, Color(0xFF2196F3))
                            PaymentBreakdownItem("Credit", totalCredit, Color(0xFFFF5722))
                        }
                    }
                }

                // Top Products
                if (topProducts.isNotEmpty()) {
                    item {
                        Text(
                            "Top Products",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color =Color(0xFF4682B4)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    items(topProducts) { (product, amount) ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = product.ifBlank { "Unknown" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF000843)
                                )
                                Text(
                                    text = "KES ${"%.0f".format(amount)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Sales Detail
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Sales Detail",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color =Color(0xFF4682B4)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (filteredSales.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No sales for this period.", color = Color.Gray)
                        }
                    }
                } else {
                    items(filteredSales) { sale ->
                        ReportSaleRow(sale)
                    }
                }

                // Expenses Detail
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Expenses Detail",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color =Color(0xFF4682B4)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (filteredExpenses.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No expenses for this period.", color = Color.Gray)
                        }
                    }
                } else {
                    items(filteredExpenses) { expense ->
                        ReportExpenseRow(expense)
                    }
                }

                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
}

@Composable
fun ReportKpiCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor =Color(0xFF4682B4)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = Color.White)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PaymentBreakdownItem(label: String, amount: Double, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
        Text("KES ${"%.0f".format(amount)}", style = MaterialTheme.typography.bodySmall, color = Color.White)
    }
}

@Composable
fun ReportSaleRow(sale: ReportSale) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sale.productName.ifBlank { "Unknown Product" },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF000843)
                )
                Text(
                    text = sale.customerName.ifBlank { "Walk-in" },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Text(
                    text = sale.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "KES ${"%.0f".format(sale.total)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                Text(
                    text = sale.status,
                    style = MaterialTheme.typography.bodySmall,
                    color = when (sale.status) {
                        "Cash" -> Color(0xFF4CAF50)
                        "Mpesa" -> Color(0xFF2196F3)
                        "Credit" -> Color(0xFFFF5722)
                        else -> Color.Gray
                    }
                )
            }
        }
    }
}

@Composable
fun ReportExpenseRow(expense: ReportExpense) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.vendor,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF000843)
                )
                Text(
                    text = expense.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Text(
                    text = expense.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray
                )
            }
            Text(
                text = "KES ${"%.0f".format(expense.amount)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB71C1C)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ReportsScreenPreview() {
    ReportsScreen(rememberNavController())
}