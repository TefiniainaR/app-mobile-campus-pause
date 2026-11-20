package ca.uqac.campuspause

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ca.uqac.campuspause.ui.lieux.LieuxRoute
import ca.uqac.campuspause.ui.theme.CampusPauseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampusPauseTheme {
                LieuxRoute()
            }
        }
    }
}
