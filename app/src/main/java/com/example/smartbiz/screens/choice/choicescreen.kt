package com.example.smartbiz.screens.choice

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.smartbiz.navigation.Routes


@Composable
fun AddChoiceScreen(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("What would you like to add?", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        // Customer Card
        StyledChoiceCard(
            label = "Customer",
            icon = Icons.Default.Person,
            backgroundColor = Color(0xFFE3F2FD) // light blue
        ) { navController.navigate(Routes.ROUTES_ADDCUSTOMER) }

        // Product Card
        StyledChoiceCard(
            label = "Product",
            icon = Icons.Default.ShoppingCart,
            backgroundColor = Color(0xFFFFF9C4) // light yellow
        ) { navController.navigate(Routes.ROUTES_ADDPRODUCT) }

        // Sale Card
        StyledChoiceCard(
            label = "Sale",
            icon = Icons.Default.AttachMoney,
            backgroundColor = Color(0xFFC8E6C9) // light green
        ) { navController.navigate(Routes.ROUTES_ADDSALE) }

        // Expense Card
        StyledChoiceCard(
            label = "Expense",
            icon = Icons.Default.Receipt,
            backgroundColor = Color(0xFFFFCDD2) // light red
        ) { navController.navigate(Routes.ROUTES_ADDEXPENSE) }
    }
}

@Composable
fun StyledChoiceCard(
    label: String,
    icon: ImageVector,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Color.Black)
            Spacer(modifier = Modifier.width(16.dp))
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddChoiceScreenPreview(){
    AddChoiceScreen(rememberNavController())
}
