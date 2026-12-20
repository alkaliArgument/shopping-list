package com.example.shoppinglist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.shoppinglist.data.AppPreferences
import com.example.shoppinglist.data.ShoppingRepository
import com.example.shoppinglist.ui.AppNavigation
import com.example.shoppinglist.ui.theme.ShoppingListTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = ShoppingRepository(AppPreferences(applicationContext))
        setContent {
            ShoppingListTheme {
                AppNavigation(repository)
            }
        }
    }
}