package com.example.smartbiz.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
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
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.smartbiz.navigation.Routes
import com.example.smartbiz.navigation.Routes.ROUTES_CUSTOMERS
import com.example.smartbiz.navigation.Routes.ROUTES_DASHBOARD
import com.example.smartbiz.navigation.Routes.ROUTES_EXPENSES
import com.example.smartbiz.navigation.Routes.ROUTES_PRODUCTS
import com.example.smartbiz.navigation.Routes.ROUTES_REPORTS
import com.example.smartbiz.navigation.Routes.ROUTES_SALES
import com.example.smartbiz.screens.Card.HomeCard
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun DashboardScreen(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // KPI state
    var totalRevenue by remember { mutableStateOf(0.0) }
    var creditInvoices by remember { mutableStateOf(0) }
    var totalExpenses by remember { mutableStateOf(0.0) }

    // Fetch KPI data from Firestore
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        val firestore = FirebaseFirestore.getInstance()
        val userDoc = firestore.collection("users").document(uid)

        // Listen to sales — compute revenue and credit invoices
        userDoc.collection("sales")
            .addSnapshotListener { snapshot, e ->
                if (e != null || snapshot == null) return@addSnapshotListener
                var revenue = 0.0
                var invoiceCount = 0
                snapshot.documents.forEach { doc ->
                    revenue += doc.getDouble("totalAmount") ?: 0.0
                    invoiceCount++
                }
                totalRevenue = revenue
                creditInvoices = invoiceCount
            }

        // Listen to expenses — compute total
        userDoc.collection("expenses")
            .addSnapshotListener { snapshot, e ->
                if (e != null || snapshot == null) return@addSnapshotListener
                var expenses = 0.0
                snapshot.documents.forEach { doc ->
                    expenses += doc.getDouble("amount") ?: 0.0
                }
                totalExpenses = expenses
            }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == ROUTES_DASHBOARD,
                    onClick = { navController.navigate(ROUTES_DASHBOARD) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = currentRoute == Routes.ROUTES_SETTINGS,
                    onClick = { navController.navigate(Routes.ROUTES_SETTINGS) },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") }
                )
                NavigationBarItem(
                    selected = currentRoute == Routes.ROUTES_PROFILE,
                    onClick = { navController.navigate(Routes.ROUTES_PROFILE) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Routes.ROUTES_ADDCHOICE) },
                containerColor = Color(0xFF000843)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Welcome to SmartBiz",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFF4682B4),
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Black
            )
            Text("Your Trusted Business Manager")

            Spacer(modifier = Modifier.height(16.dp))

            // KPI Cards — now showing real data
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DashboardCard(
                    title = "Revenue",
                    value = "KES ${"%.0f".format(totalRevenue)}"
                )
                DashboardCard(
                    title = "Invoices",
                    value = "$creditInvoices"
                )
                DashboardCard(
                    title = "Expenses",
                    value = "KES ${"%.0f".format(totalExpenses)}"
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Modules", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HomeCard(
                    title = "Customers",
                    background = Color(0xFF000843),
                    onClick = { navController.navigate(ROUTES_CUSTOMERS) }
                )
                HomeCard(
                    title = "Product List",
                    background = Color(0xFF000843),
                    onClick = { navController.navigate(ROUTES_PRODUCTS) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HomeCard(
                    title = "Sales",
                    background = Color(0xFF000843),
                    onClick = { navController.navigate(ROUTES_SALES) }
                )
                HomeCard(
                    title = "My Expenses",
                    background = Color(0xFF000843),
                    onClick = { navController.navigate(ROUTES_EXPENSES) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                HomeCard(
                    title = "Reports",
                    background = Color(0xFF000843),
                    onClick = { navController.navigate(ROUTES_REPORTS) }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun RowScope.DashboardCard(title: String, value: String) {
    Card(
        modifier = Modifier
            .padding(3.dp)
            .weight(1f),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall)
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    DashboardScreen(rememberNavController())
}