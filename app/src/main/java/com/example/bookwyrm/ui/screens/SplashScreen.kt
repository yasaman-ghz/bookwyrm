
package com.example.bookwyrm.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookwyrm.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {

    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.2f) }
    val rotation = remember { Animatable(-180f) }

    LaunchedEffect(Unit) {
        // Logo appears, spins, and zooms in
        launch {
            alpha.animateTo(1f, tween(500))
        }

        launch {
            rotation.animateTo(720f, tween(1800))
        }

        launch {
            scale.animateTo(1.3f, tween(700))
            scale.animateTo(0.85f, tween(250))
            scale.animateTo(1.15f, tween(250))
            scale.animateTo(1f, tween(300))
        }

        delay(1900)

        // Small final pause before opening the app
        delay(700)
        onSplashFinished()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF17243A)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Box(
            modifier = Modifier
                .size(200.dp)
                .scale(scale.value)
                .clip(CircleShape)
                .rotate(rotation.value)
                .alpha(alpha.value)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logobookwyrm),
                contentDescription = "BookWyrm Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(1.05f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "BookWyrm",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.alpha(alpha.value)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Discover. Read. Explore. Drink Coffee",
            fontSize = 15.sp,
            color = Color.LightGray,
            modifier = Modifier.alpha(alpha.value)
        )
    }
}
