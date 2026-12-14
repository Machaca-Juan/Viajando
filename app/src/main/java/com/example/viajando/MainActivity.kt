package com.example.viajando

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.viajando.navigation.AppNavHost
import com.example.viajando.ui.components.ViajandoSplashScreen
import com.example.viajando.ui.theme.ModoApariencia
import com.example.viajando.ui.theme.PreferenciaApariencia
import com.example.viajando.ui.theme.ViajandoTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.lifecycle.lifecycleScope
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val preferenciaApariencia by lazy { PreferenciaApariencia(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val modo by preferenciaApariencia.modo.collectAsState(initial = ModoApariencia.SISTEMA)
            val temaOscuro = when (modo) {
                ModoApariencia.SISTEMA -> isSystemInDarkTheme()
                ModoApariencia.CLARO -> false
                ModoApariencia.OSCURO -> true
            }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !temaOscuro
                    isAppearanceLightNavigationBars = !temaOscuro
                }
            }
            ViajandoTheme(modoApariencia = modo) {
                var mostrandoInicio by rememberSaveable { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(1100)
                    mostrandoInicio = false
                }

                if (mostrandoInicio) {
                    ViajandoSplashScreen()
                } else {
                    AppNavHost(
                        modoApariencia = modo,
                        onCambiarApariencia = { nuevoModo ->
                            lifecycleScope.launch { preferenciaApariencia.guardar(nuevoModo) }
                        }
                    )
                }
            }
        }
    }
}
