package com.example.anchor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Bara de jos, mereu vizibilă pe ecranele principale:
// Acasă · Jurnal · (buton rotund: Respiră acum) · Asistent · Setări
@Composable
fun BaraJos(ecran: Ecran, onAlege: (Ecran) -> Unit, onRespira: () -> Unit) {
    CardSticla(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ElementBara("Acasă", ecran == Ecran.ACASA, Modifier.weight(1f)) { onAlege(Ecran.ACASA) }
            ElementBara("Jurnal", ecran == Ecran.JURNAL, Modifier.weight(1f)) { onAlege(Ecran.JURNAL) }
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                ButonRespira(onRespira)
            }
            ElementBara("Asistent", ecran == Ecran.ASISTENT, Modifier.weight(1f)) { onAlege(Ecran.ASISTENT) }
            ElementBara("Setări", ecran == Ecran.SETARI, Modifier.weight(1f)) { onAlege(Ecran.SETARI) }
        }
    }
}

// Un text apăsabil din bară; cel curent e îngroșat
@Composable
private fun ElementBara(text: String, selectat: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = if (selectat) FontWeight.Bold else FontWeight.Normal,
            color = if (selectat) MaterialTheme.colorScheme.onBackground
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Butonul rotund din mijloc: pornește direct sesiunea de respirație.
// Pictograma (două cercuri concentrice) e desenată cu Canvas, ca să nu avem nevoie de iconițe.
@Composable
private fun ButonRespira(onClick: () -> Unit) {
    val fundal = MaterialTheme.colorScheme.primary
    val pictograma = MaterialTheme.colorScheme.onPrimary
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(fundal)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            drawCircle(color = pictograma, radius = size.minDimension / 2, style = Stroke(width = 3f))
            drawCircle(color = pictograma, radius = size.minDimension / 6)
        }
    }
}

// Ecranul Asistent: deocamdată doar o pagină de prezentare, asistentul AI vine la licență
@Composable
fun EcranAsistent(setari: Setari) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Lumi(forma = setari.forma, aura = setari.paleta.aura, marime = 150.dp)
        Spacer(Modifier.height(16.dp))
        Text("Asistent", fontSize = 28.sp, fontFamily = FontFamily.Serif)
        Spacer(Modifier.height(8.dp))
        Text(
            "În lucru. Aici va fi asistentul AI, care oferă sprijin și exerciții, " +
                    "fără să pună diagnostic și cu trimitere către o persoană de încredere.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}