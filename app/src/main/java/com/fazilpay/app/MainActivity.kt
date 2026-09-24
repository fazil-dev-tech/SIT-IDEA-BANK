package com.fazilpay.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.fazilpay.app.navigation.AppNavigation
import com.fazilpay.app.ui.theme.FazilPayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge to edge for glass UI
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        setContent {
            FazilPayTheme {
                AppNavigation()
            }
        }
    }
}
