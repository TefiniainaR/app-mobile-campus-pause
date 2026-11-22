package ca.uqac.campuspause

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ca.uqac.campuspause.navigation.CampusNavigation
import ca.uqac.campuspause.ui.theme.CampusPauseTheme
import org.osmdroid.config.Configuration

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // La carte OpenStreetMap exige que chaque application s'identifie.
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = packageName

        enableEdgeToEdge()
        setContent {
            CampusPauseTheme {
                CampusNavigation()
            }
        }
    }
}
