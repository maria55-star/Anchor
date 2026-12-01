package com.example.anchor

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private const val DURATA_SESIUNE = 120   // secunde

// Sesiunea de respirație lentă: inspir 4 secunde, expir 6 secunde (ca în diagrama de stări).
// Mai târziu, aceleași momente vor fi trimise benzii prin Bluetooth, ca vibrația să fie în ritm.
@Composable
fun EcranSesiune(setari: Setari, onInchide: () -> Unit) {
    val scala = remember { Animatable(0.6f) }
    var faza by remember { mutableStateOf("Inspiră") }
    var ramase by remember { mutableIntStateOf(DURATA_SESIUNE) }

    // buclă pentru respirație: LaunchedEffect rulează o corutină cât timp ecranul e vizibil
    LaunchedEffect(Unit) {
        while (true) {
            faza = "Inspiră"
            scala.animateTo(1f, tween(durationMillis = 4000, easing = LinearEasing))
            faza = "Expiră"
            scala.animateTo(0.6f, tween(durationMillis = 6000, easing = LinearEasing))
        }
    }

    // a doua buclă: numără secundele rămase, apoi închide sesiunea
    LaunchedEffect(Unit) {
        while (ramase > 0) {
            delay(1000)
            ramase--
        }
        onInchide()
    }

    // pulsul e SIMULAT: scade de la 92 la 84 pe durata sesiunii (până avem banda)
    val puls = 92 - (DURATA_SESIUNE - ramase) / 15
    val timp = String.format("%d:%02d", ramase / 60, ramase % 60)

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Respirație lentă", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$timp rămase", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Spacer(Modifier.weight(1f))

        Lumi(
            forma = setari.forma,
            aura = setari.paleta.aura,
            marime = 280.dp,
            scala = scala.value,
            ochiiInchisi = true
        )

        Text("$faza…", fontSize = 32.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Lumi crește când inspiri și se micșorează când expiri.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.weight(1f))

        CardSticla(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Pulsul tău (simulat)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$puls bpm", fontSize = 22.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = onInchide, modifier = Modifier.fillMaxWidth()) { Text("Oprește") }
    }
}