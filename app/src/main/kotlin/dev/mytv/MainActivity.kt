package dev.mytv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dagger.hilt.android.AndroidEntryPoint
import dev.mytv.ui.navigation.MyTvNavHost
import dev.mytv.ui.theme.MyTvTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var updates: dev.mytv.update.UpdateManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyTvTheme {
                MyTvNavHost()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updates.onAppResumed(this) // retour du réglage « applis inconnues » : l'installation reprend seule
    }
}
