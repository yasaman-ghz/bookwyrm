
package com.example.bookwyrm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.bookwyrm.ui.screens.SplashScreen
import com.example.bookwyrm.ui.theme.BookWyrmTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            BookWyrmTheme {

                var showSplash by remember {
                    mutableStateOf(true)
                }

                if (showSplash) {
                    SplashScreen(
                        onSplashFinished = {
                            showSplash = false
                        }
                    )
                } else {
                    Navigation()
                }
            }
        }
    }
}
