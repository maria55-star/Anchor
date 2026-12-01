package com.example.anchor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val CuloareCorp = Color(0xFFFBEDE6)
private val CuloareOchi = Color(0xFF5B4A4E)

// Lumi, companionul aplicației: o aură luminoasă + un corp (forma aleasă) + doi ochi mici.
// scala = cât de mare e corpul (o folosim ca să "respire")
@Composable
fun Lumi(
    forma: FormaLumi,
    aura: Color,
    modifier: Modifier = Modifier,
    marime: Dp = 110.dp,
    scala: Float = 1f,
    ochiiInchisi: Boolean = false
) {
    Canvas(modifier = modifier.size(marime)) {
        val centru = center
        val raza = size.minDimension * 0.27f * scala

        // 1. aura: un cerc cu gradient care se stinge spre margine
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(aura.copy(alpha = 0.6f), Color.Transparent),
                center = centru,
                radius = size.minDimension / 2
            ),
            radius = size.minDimension / 2,
            center = centru
        )

        // 2. corpul
        deseneazaCorp(forma, CuloareCorp, centru, raza)

        // 3. ochii
        val distanta = raza * 0.32f
        for (semn in listOf(-1f, 1f)) {
            if (ochiiInchisi) {
                // ochi închis = un arc mic
                drawArc(
                    color = CuloareOchi,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(centru.x + semn * distanta - raza * 0.1f, centru.y - raza * 0.05f),
                    size = Size(raza * 0.2f, raza * 0.12f),
                    style = Stroke(width = raza * 0.05f, cap = StrokeCap.Round)
                )
            } else {
                drawCircle(
                    color = CuloareOchi.copy(alpha = 0.8f),
                    radius = raza * 0.06f,
                    center = Offset(centru.x + semn * distanta, centru.y)
                )
            }
        }
    }
}

// Desenează corpul în funcție de forma aleasă. c = centrul, r = raza
private fun DrawScope.deseneazaCorp(forma: FormaLumi, culoare: Color, c: Offset, r: Float) {
    when (forma) {
        FormaLumi.SFERA -> drawCircle(culoare, r, c)

        FormaLumi.ROMB -> {
            val traseu = Path()
            traseu.moveTo(c.x, c.y - r)
            traseu.lineTo(c.x + r, c.y)
            traseu.lineTo(c.x, c.y + r)
            traseu.lineTo(c.x - r, c.y)
            traseu.close()
            deseneazaRotunjit(traseu, culoare, r * 0.3f)
        }

        FormaLumi.STEA -> {
            // 10 puncte, din două în două: unul departe de centru, unul aproape
            val traseu = Path()
            for (i in 0 until 10) {
                val unghi = -PI / 2 + i * PI / 5
                val razaPunct = if (i % 2 == 0) r * 1.05f else r * 0.5f
                val x = c.x + (cos(unghi) * razaPunct).toFloat()
                val y = c.y + (sin(unghi) * razaPunct).toFloat()
                if (i == 0) traseu.moveTo(x, y) else traseu.lineTo(x, y)
            }
            traseu.close()
            deseneazaRotunjit(traseu, culoare, r * 0.3f)
        }

        FormaLumi.NOR -> {
            drawCircle(culoare, r * 0.55f, Offset(c.x - r * 0.45f, c.y + r * 0.1f))
            drawCircle(culoare, r * 0.55f, Offset(c.x + r * 0.45f, c.y + r * 0.1f))
            drawCircle(culoare, r * 0.65f, Offset(c.x, c.y - r * 0.25f))
            drawRoundRect(
                color = culoare,
                topLeft = Offset(c.x - r * 0.95f, c.y + r * 0.05f),
                size = Size(r * 1.9f, r * 0.6f),
                cornerRadius = CornerRadius(r * 0.3f)
            )
        }

        FormaLumi.PICATURA -> {
            // jos un cerc, sus un "vârf" desenat cu curbe
            drawCircle(culoare, r * 0.8f, Offset(c.x, c.y + r * 0.2f))
            val varf = Path()
            varf.moveTo(c.x, c.y - r)
            varf.quadraticTo(c.x + r * 0.55f, c.y - r * 0.45f, c.x + r * 0.72f, c.y + r * 0.05f)
            varf.lineTo(c.x - r * 0.72f, c.y + r * 0.05f)
            varf.quadraticTo(c.x - r * 0.55f, c.y - r * 0.45f, c.x, c.y - r)
            varf.close()
            drawPath(varf, culoare)
        }

        FormaLumi.FLOARE -> {
            // 5 petale (cercuri) puse în jurul centrului
            for (i in 0 until 5) {
                val unghi = -PI / 2 + i * 2 * PI / 5
                val x = c.x + (cos(unghi) * r * 0.55f).toFloat()
                val y = c.y + (sin(unghi) * r * 0.55f).toFloat()
                drawCircle(culoare, r * 0.45f, Offset(x, y))
            }
            drawCircle(culoare, r * 0.5f, c)
        }

        FormaLumi.INIMA -> {
            drawCircle(culoare, r * 0.55f, Offset(c.x - r * 0.45f, c.y - r * 0.25f))
            drawCircle(culoare, r * 0.55f, Offset(c.x + r * 0.45f, c.y - r * 0.25f))
            val jos = Path()
            jos.moveTo(c.x - r * 0.95f, c.y - r * 0.05f)
            jos.lineTo(c.x, c.y + r)
            jos.lineTo(c.x + r * 0.95f, c.y - r * 0.05f)
            jos.close()
            drawPath(jos, culoare)
        }
    }
}

// Trucul pentru colțuri rotunjite: umplem forma, apoi o conturăm cu aceeași culoare
// și cu capete rotunde (StrokeJoin.Round). Contur gros = colțuri rotunjite.
private fun DrawScope.deseneazaRotunjit(traseu: Path, culoare: Color, grosime: Float) {
    drawPath(traseu, culoare)
    drawPath(traseu, culoare, style = Stroke(width = grosime, join = StrokeJoin.Round))
}