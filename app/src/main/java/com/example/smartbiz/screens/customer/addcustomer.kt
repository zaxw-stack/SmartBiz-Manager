package com.example.smartbiz.screens.customer

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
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

@Composable
fun AddCustomerScreen(
    navController: NavHostController,
    onSuccess: () -> Unit = {}
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }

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
            text = "Add New Customer",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF000843),
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Full Name
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                nameError = if (it.isBlank()) "Name is required" else null
            },
            label = { Text("Full Name") },
            leadingIcon = {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF000843))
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

        // Phone Number
        OutlinedTextField(
            value = phone,
            onValueChange = {
                phone = it
                phoneError = if (it.isBlank()) "Phone number is required" else null
            },
            label = { Text("Phone Number") },
            leadingIcon = {
                Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF000843))
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = phoneError != null,
            colors = textFieldColors,
            enabled = !isLoading
        )
        if (phoneError != null) {
            Text(
                phoneError!!, color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Email Address
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address (Optional)") },
            leadingIcon = {
                Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF000843))
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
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
                    nameError = if (name.isBlank()) "Name is required" else null
                    phoneError = if (phone.isBlank()) "Phone number is required" else null

                    if (nameError == null && phoneError == null) {
                        isLoading = true
                        errorMessage = null
                        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: run {
                            isLoading = false
                            return@Button
                        }
                        val customerData = hashMapOf(
                            "name" to name,
                            "phone" to phone,
                            "email" to email,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                        FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(uid)
                            .collection("customers")
                            .add(customerData)
                            .addOnSuccessListener {
                                Log.d("ADD_CUSTOMER", "Customer saved")
                                isLoading = false
                                onSuccess()
                            }
                            .addOnFailureListener { e ->
                                Log.e("ADD_CUSTOMER", "Error: ${e.message}")
                                isLoading = false
                                errorMessage = e.message ?: "Failed to save customer"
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
fun AddCustomerScreenPreview() {
    AddCustomerScreen(rememberNavController())
}