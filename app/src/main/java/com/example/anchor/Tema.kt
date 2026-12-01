package com.example.anchor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val FundalNoapte = Color(0xFF171214)
private val FundalZi = Color(0xFFF8F0EC)
private val TextNoapte = Color(0xFFF3E9E4)
private val TextZi = Color(0xFF2A1D20)

// Tema aplicației: alege culorile după setări (zi/noapte + paleta aleasă).
// Restul codului ia culorile din MaterialTheme.colorScheme, deci nu scrie culori direct.
@Composable
fun AnchorTheme(setari: Setari, continut: @Composable () -> Unit) {
    val noapte = when (setari.modTema) {
        ModTema.TELEFON -> isSystemInDarkTheme()   // urmează setarea telefonului
        ModTema.ZI -> false
        ModTema.NOAPTE -> true
    }
    val accent = if (noapte) setari.paleta.accentNoapte else setari.paleta.accentZi

    val culori = if (noapte) {
        darkColorScheme(
            primary = accent,
            onPrimary = FundalNoapte,
            background = FundalNoapte,
            onBackground = TextNoapte,
            // "sticla": un alb foarte transparent peste fundal
            surface = Color.White.copy(alpha = 0.07f),
            onSurface = TextNoapte,
            onSurfaceVariant = TextNoapte.copy(alpha = 0.65f),
            outlineVariant = Color.White.copy(alpha = 0.12f),
            secondaryContainer = accent.copy(alpha = 0.25f),
            onSecondaryContainer = TextNoapte
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            background = FundalZi,
            onBackground = TextZi,
            surface = Color.White.copy(alpha = 0.75f),
            onSurface = TextZi,
            onSurfaceVariant = TextZi.copy(alpha = 0.65f),
            outlineVariant = Color.Black.copy(alpha = 0.08f),
            secondaryContainer = accent.copy(alpha = 0.18f),
            onSecondaryContainer = TextZi
        )
    }

    MaterialTheme(colorScheme = culori, content = continut)
}

// Fundalul întregii aplicații: culoarea de fundal + o lumină difuză (aura) în colțul de sus
@Composable
fun FundalAplicatie(aura: Color, continut: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(aura.copy(alpha = 0.25f), Color.Transparent),
                            center = Offset(size.width * 0.3f, size.height * 0.1f),
                            radius = size.width * 1.1f
                        )
                    )
                }
        ) {
            continut()
        }
    }
}

// Cardul folosit peste tot în aplicație: colțuri rotunjite, margine subțire, aspect de sticlă.
// Dacă primește onClick, cardul se poate apăsa.
@Composable
fun CardSticla(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    continut: @Composable ColumnScope.() -> Unit
) {
    val forma = RoundedCornerShape(22.dp)
    val culori = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    val margine = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

    if (onClick == null) {
        Card(modifier = modifier, shape = forma, colors = culori, border = margine, content = continut)
    } else {
        Card(onClick = onClick, modifier = modifier, shape = forma, colors = culori, border = margine, content = continut)
    }
}