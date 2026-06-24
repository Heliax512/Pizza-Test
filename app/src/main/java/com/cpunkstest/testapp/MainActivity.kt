package com.cpunkstest.testapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.cpunkstest.testapp.ui.navigation.AppNavHost
import com.cpunkstest.testapp.ui.theme.PizzaTestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzaTestTheme {
                AppNavHost(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
