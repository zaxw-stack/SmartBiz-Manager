package com.example.smartbiz.screens.splashscreen

import androidx.compose.foundation.Image
import com.example.smartbiz.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.smartbiz.navigation.Routes.ROUTES_DASHBOARD
import com.example.smartbiz.navigation.Routes.ROUTES_LOGIN
import com.example.smartbiz.navigation.Routes.ROUTES_SPLASH
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavHostController){
    LaunchedEffect(Unit) {
        delay(3000)
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            navController.navigate(ROUTES_DASHBOARD) {
                popUpTo(ROUTES_SPLASH) { inclusive = true }
            }
        } else {
            navController.navigate(
                ROUTES_LOGIN) {
                popUpTo(ROUTES_SPLASH) { inclusive = true }
            }
        }
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color.White),
        contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = "Splash Screen",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.applogo),
                contentDescription = "SmartBiz Logo",
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text("SmartBiz",
                fontSize = 50.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF000843))
            Spacer(modifier = Modifier.height(30.dp))

            Text("Manage Smarter, Save Time",
                fontSize = 30.sp,
                fontStyle = FontStyle.Italic,
                color = Color(0xFF000843)
                )
        }
    }

}
@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    SplashScreen(rememberNavController())
}