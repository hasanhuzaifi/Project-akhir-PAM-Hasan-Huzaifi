package com.example.projectakhirpam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.projectakhirpam.data.WishlistRepository
import com.example.projectakhirpam.navigation.AppNavigation
import com.example.projectakhirpam.ui.theme.WishVaultTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = WishlistRepository()
        setContent {
            WishVaultTheme {
                AppNavigation(repository = repository)
            }
        }
    }
}