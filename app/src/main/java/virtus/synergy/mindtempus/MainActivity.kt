package virtus.synergy.mindtempus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import virtus.synergy.design_system.components.atoms.MTSurface
import virtus.synergy.design_system.components.atoms.MTSurfaceTone
import virtus.synergy.design_system.theme.MindTempusTheme
import virtus.synergy.mindtempus.navigation.MainNavigationHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MindTempusTheme {
                val view = LocalView.current
                val isDarkTheme = isSystemInDarkTheme()

                if (!view.isInEditMode) {
                    SideEffect {
                        enableEdgeToEdge(
                            statusBarStyle = SystemBarStyle.auto(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT,
                            ) { isDarkTheme }
                        )
                    }
                }

                MTSurface(
                    modifier = Modifier.fillMaxSize(),
                    tone = MTSurfaceTone.Canvas,
                ) {
                    Box(modifier = Modifier.safeDrawingPadding()) {
                        MainNavigationHost(
                            onOpenExternalActivity = {
                                startActivity(it)
                            },
                            onOpenAd = {

                            }
                        )
                    }
                }
            }
        }
    }
}
