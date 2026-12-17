package hr.ferit.grillpizza.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import hr.ferit.grillpizza.ui.navigation.AppNavGraph
import hr.ferit.grillpizza.ui.theme.GrillPizzaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GrillPizzaTheme {
                AppNavGraph()
            }
        }
    }
}