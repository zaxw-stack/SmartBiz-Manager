package com.example.smartbiz.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.smartbiz.navigation.Routes.ROUTES_CUSTOMERS
import com.example.smartbiz.navigation.Routes.ROUTES_DASHBOARD
import com.example.smartbiz.navigation.Routes.ROUTES_EXPENSES
import com.example.smartbiz.navigation.Routes.ROUTES_LOGIN
import com.example.smartbiz.navigation.Routes.ROUTES_PRODUCTS
import com.example.smartbiz.navigation.Routes.ROUTES_REGISTER
import com.example.smartbiz.navigation.Routes.ROUTES_REPORTS
import com.example.smartbiz.navigation.Routes.ROUTES_SALES
import com.example.smartbiz.navigation.Routes.ROUTES_SPLASH
import com.example.smartbiz.screens.profile.ProfileScreen
import com.example.smartbiz.screens.settings.SettingsScreen
import com.example.smartbiz.screens.choice.AddChoiceScreen
import com.example.smartbiz.screens.customer.AddCustomerScreen
import com.example.smartbiz.screens.customer.CustomersScreen
import com.example.smartbiz.screens.dashboard.DashboardScreen
import com.example.smartbiz.screens.expenses.AddExpenseScreen
import com.example.smartbiz.screens.expenses.ExpensesScreen
import com.example.smartbiz.screens.login.LoginScreen
import com.example.smartbiz.screens.products.AddProductScreen
import com.example.smartbiz.screens.products.EditProductScreen
import com.example.smartbiz.screens.products.ProductsScreen
import com.example.smartbiz.screens.register.RegisterScreen
import com.example.smartbiz.screens.reportscreen.ReportsScreen
import com.example.smartbiz.screens.sales.AddSaleScreen
import com.example.smartbiz.screens.sales.EditSaleScreen
import com.example.smartbiz.screens.sales.SalesScreen
import com.example.smartbiz.screens.splashscreen.SplashScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTES_SPLASH,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit
) {
    val auth = FirebaseAuth.getInstance()

    NavHost(
        navController = navController,
        modifier = modifier,
        startDestination = startDestination
    ) {
        // Splash Screen
        composable(ROUTES_SPLASH) {
            SplashScreen(navController)
        }

        // Login Screen
        composable(ROUTES_LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(ROUTES_DASHBOARD) {
                        popUpTo(ROUTES_LOGIN) { inclusive = true }
                    }
                },
                onRegisterClick = { navController.navigate(ROUTES_REGISTER) },
                onForgotPasswordClick = { email ->
                    if (email.isNotEmpty()) {
                        auth.sendPasswordResetEmail(email)
                    }
                },
                onGoogleSignInClick = {
                    navController.navigate(ROUTES_DASHBOARD) {
                        popUpTo(ROUTES_LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // Register Screen
        composable(ROUTES_REGISTER) {
            RegisterScreen(
                onRegisterClick = { bizname, name, email, password, onError ->
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnSuccessListener {
                            val uid = auth.currentUser?.uid ?: return@addOnSuccessListener
                            val userData = hashMapOf(
                                "uid" to uid,
                                "bizname" to bizname,
                                "fullname" to name,
                                "email" to email,
                                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                            )
                            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(uid)
                                .set(userData)
                                .addOnSuccessListener {
                                    navController.navigate(ROUTES_DASHBOARD) {
                                        popUpTo(ROUTES_REGISTER) { inclusive = true }
                                    }
                                }
                                .addOnFailureListener { e ->
                                    onError(e.message ?: "Failed to save profile")
                                }
                        }
                        .addOnFailureListener { e ->
                            onError(e.message ?: "Registration failed")
                        }
                },
                onBackToLoginClick = {
                    navController.navigate(ROUTES_LOGIN)
                }
            )
        }
        // Dashboard Screen
        composable(ROUTES_DASHBOARD) {
            DashboardScreen(navController)
        }

        // Customers Screen
        composable(ROUTES_CUSTOMERS) {
            CustomersScreen(navController)
        }

        // Products Screen
        composable(ROUTES_PRODUCTS) {
            ProductsScreen(navController)
        }

        // Sales Screen
        composable(ROUTES_SALES) {
            SalesScreen(navController)
        }

        // Expenses Screen
        composable(ROUTES_EXPENSES) {
            ExpensesScreen(navController)
        }

        // Reports Screen
        composable(ROUTES_REPORTS) {
            ReportsScreen(navController)
        }
        composable(Routes.ROUTES_ADDCUSTOMER) {
            AddCustomerScreen(navController)
        }
        composable(Routes.ROUTES_ADDPRODUCT) {
            AddProductScreen(navController)
        }
        composable(Routes.ROUTES_ADDSALE) {
            AddSaleScreen(navController)
        }
        composable(Routes.ROUTES_ADDEXPENSE) {
            AddExpenseScreen(navController)
        }
        composable(Routes.ROUTES_ADDCHOICE) {
            AddChoiceScreen(navController)
        }
        composable("${Routes.ROUTES_EDITPRODUCT}/{productId}") { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")
            if (productId != null) {
                EditProductScreen(navController, productId)
            }
        }
        composable(Routes.ROUTES_SETTINGS) {
            SettingsScreen(
                navController = navController,
                isDarkMode = isDarkMode,
                onToggleDarkMode = onToggleDarkMode
            )
        }
        composable(Routes.ROUTES_PROFILE) {
            ProfileScreen(navController)
        }
        composable("${Routes.ROUTES_EDITSALE}/{saleId}") { backStackEntry ->
            val saleId = backStackEntry.arguments?.getString("saleId")
            if (saleId != null) {
                EditSaleScreen(navController, saleId)
            }
        }





    }
}












