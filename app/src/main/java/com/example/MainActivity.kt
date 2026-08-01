package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.DeliViewModel
import com.example.ui.Screen
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge-to-edge support
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                val viewModel: DeliViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (val screen = currentScreen) {
                        is Screen.Splash -> SplashScreen(viewModel)
                        is Screen.Home -> HomeScreen(viewModel)
                        is Screen.Search -> SearchScreen(viewModel)
                        is Screen.Cart -> CartScreen(viewModel)
                        is Screen.CustomerClub -> CustomerClubScreen(viewModel)
                        is Screen.Branches -> BranchesScreen(viewModel)
                        is Screen.Profile -> ProfileScreen(viewModel)
                        is Screen.Notifications -> NotificationsScreen(viewModel)
                        is Screen.ProductDetail -> ProductDetailScreen(
                            productId = screen.productId,
                            viewModel = viewModel
                        )
                        else -> HomeScreen(viewModel)
                    }
                }
            }
        }
    }
}
