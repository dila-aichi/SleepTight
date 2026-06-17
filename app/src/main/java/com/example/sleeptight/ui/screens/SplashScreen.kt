package com.example.sleeptight.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Recreating the pixel-art moon design from the icon
            // For now, using a placeholder icon or simple text if resource is missing
            /*
            Image(
                painter = painterResource(id = R.drawable.ic_moon_pixel),
                contentDescription = null,
                modifier = Modifier.size(120.dp)
            )
            */
            // Text representation of the icon for now
            Text(
                text = "🌙",
                fontSize = 100.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "SleepTight",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.ui.graphics.Color.Black
            )
        }
    }
}
