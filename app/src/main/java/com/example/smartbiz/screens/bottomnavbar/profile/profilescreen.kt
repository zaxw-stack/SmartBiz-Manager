package com.example.smartbiz.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavHostController) {

    var bizname by remember { mutableStateOf("") }
    var fullname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var isEditing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    var biznameError by remember { mutableStateOf<String?>(null) }
    var fullnameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: run {
            isLoading = false
            return@LaunchedEffect
        }
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                bizname = doc.getString("bizname") ?: ""
                fullname = doc.getString("fullname") ?: ""
                email = doc.getString("email")
                    ?: FirebaseAuth.getInstance().currentUser?.email ?: ""
                phone = doc.getString("phone") ?: ""
                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
            }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("My Profile") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { isEditing = !isEditing }) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = Color(0xFF000843)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF000843))
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(Color(0xFF000843), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = fullname.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = bizname,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                color = Color(0xFF4682B4)
            )

            Text(
                text = if (isEditing) "Tap fields to edit" else "Tap ✏️ to edit profile",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Fields
            ProfileField(
                icon = Icons.Default.Business,
                label = "Business Name",
                value = bizname,
                isEditing = isEditing,
                error = biznameError,
                onValueChange = {
                    bizname = it
                    biznameError = if (it.isBlank()) "Required" else null
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ProfileField(
                icon = Icons.Default.Person,
                label = "Full Name",
                value = fullname,
                isEditing = isEditing,
                error = fullnameError,
                onValueChange = {
                    fullname = it
                    fullnameError = if (it.isBlank()) "Required" else null
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ProfileField(
                icon = Icons.Default.Email,
                label = "Email",
                value = email,
                isEditing = false, // email is always read-only
                error = null,
                onValueChange = {}
            )

            Spacer(modifier = Modifier.height(16.dp))

            ProfileField(
                icon = Icons.Default.Phone,
                label = "Phone Number",
                value = phone,
                isEditing = isEditing,
                error = phoneError,
                onValueChange = {
                    phone = it
                    phoneError = if (it.isNotBlank() && it.length < 9) "Invalid phone number" else null
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Save Button
            if (isEditing) {
                Button(
                    onClick = {
                        biznameError = if (bizname.isBlank()) "Required" else null
                        fullnameError = if (fullname.isBlank()) "Required" else null
                        phoneError = if (phone.isNotBlank() && phone.length < 9) "Invalid phone number" else null

                        if (biznameError == null && fullnameError == null && phoneError == null) {
                            isSaving = true
                            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@Button
                            val updates = hashMapOf<String, Any>(
                                "bizname" to bizname,
                                "fullname" to fullname,
                                "phone" to phone
                            )
                            FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(uid)
                                .update(updates)
                                .addOnSuccessListener {
                                    isSaving = false
                                    isEditing = false
                                }
                                .addOnFailureListener {
                                    isSaving = false
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor =Color(0xFF4682B4)),
                    enabled = !isSaving
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Save Changes", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { isEditing = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel", color = Color(0xFF000843))
                }
            }
        }
    }
}

@Composable
fun ProfileField(
    icon: ImageVector,
    label: String,
    value: String,
    isEditing: Boolean,
    error: String?,
    onValueChange: (String) -> Unit
) {
    if (isEditing) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = { Icon(icon, contentDescription = null, tint = Color(0xFF000843)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = error != null
        )
        if (error != null) {
            Text(error, color = Color.Red, style = MaterialTheme.typography.bodySmall)
        }
    } else {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = Color(0xFF000843), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(
                        text = value.ifBlank { "Not set" },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (value.isBlank()) Color.LightGray else Color(0xFF000843)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen(rememberNavController())
}