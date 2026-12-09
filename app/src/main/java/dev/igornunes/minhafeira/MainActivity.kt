package dev.igornunes.minhafeira

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dev.igornunes.minhafeira.ui.ShoppingListScreen
import dev.igornunes.minhafeira.ui.theme.MinhaFeiraTheme
import dev.igornunes.minhafeira.viewmodel.ProductViewModel

class MainActivity : ComponentActivity() {
    private val productViewModel: ProductViewModel by viewModels {
        val app = application as MinhaFeiraApplication
        ProductViewModel.Factory(app.productRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            MinhaFeiraTheme {
                ShoppingListScreen(viewModel = productViewModel)
            }
        }
    }
}
