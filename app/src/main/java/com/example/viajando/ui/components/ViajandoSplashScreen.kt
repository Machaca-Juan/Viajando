package com.example.viajando.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.viajando.ui.theme.ViajandoEspacios

/** Pantalla breve de entrada mientras se restaura la sesión y se prepara la navegación. */
@Composable
fun ViajandoSplashScreen(modifier: Modifier = Modifier) {
    val esquema = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        esquema.background,
                        esquema.tertiaryContainer.copy(alpha = 0.40f),
                        esquema.secondaryContainer.copy(alpha = 0.28f),
                        esquema.background,
                    )
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            ViajandoIcono(Icons.Outlined.Explore, tamano = 76.dp)

            Spacer(Modifier.height(ViajandoEspacios.contenido))
            Text(
                text = "Viajando",
                style = MaterialTheme.typography.headlineLarge,
                color = esquema.onBackground,
            )
            Spacer(Modifier.height(ViajandoEspacios.grande))
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = esquema.tertiary,
                strokeWidth = 3.dp,
            )
        }
    }
}
