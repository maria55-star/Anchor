package com.example.anchor

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// O întrebare scurtă, cu un glisor între două capete
private data class Intrebare(val text: String, val capatMic: String, val capatMare: String)

private val INTREBARI = listOf(
    Intrebare("Cât de bine ai dormit?", "puțin", "foarte bine"),
    Intrebare("Câtă energie simți?", "sleită", "plină de energie"),
    Intrebare("Cât de bine te simți acum?", "deloc", "foarte bine")
)

@Composable
fun EcranAcasa(ultimul: Checkin?, setari: Setari, onCheckin: () -> Unit) {
    // starea ecranului: la ce întrebare suntem și unde e glisorul
    var index by remember { mutableIntStateOf(0) }
    var raspuns by remember { mutableFloatStateOf(0.5f) }

    // salutul depinde de ora din zi
    val ora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val salut = when {
        ora < 12 -> "Bună dimineața."
        ora < 18 -> "Bună ziua."
        else -> "Bună seara."
    }
    val data = SimpleDateFormat("EEEE, d MMMM", Locale("ro", "RO"))
        .format(Date())
        .replaceFirstChar { it.uppercase() }

    // animația lui Lumi: scala crește și scade încet, ca o respirație
    val tranzitie = rememberInfiniteTransition(label = "respiratie")
    val scala by tranzitie.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scala"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(data, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(salut, fontSize = 30.sp, fontFamily = FontFamily.Serif)
        }

        // Lumi + balonul cu mesaj (poate fi ascuns din Setări)
        if (setari.lumiPeAcasa) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Lumi(forma = setari.forma, aura = setari.paleta.aura, marime = 130.dp, scala = scala)
                CardSticla(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("LUMI", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                        Text(
                            if (index < INTREBARI.size) "Salut! Am câteva întrebări scurte pentru tine."
                            else "Gata, mulțumesc! Poți face și un check-in complet.",
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // cardul cu întrebarea zilei
        CardSticla(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (index < INTREBARI.size) {
                    val intrebare = INTREBARI[index]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(intrebare.text, fontFamily = FontFamily.Serif, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Text("${index + 1} / ${INTREBARI.size}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Slider(value = raspuns, onValueChange = { raspuns = it })
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(intrebare.capatMic, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(intrebare.capatMare, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                    // deocamdată răspunsurile nu se salvează; le vom salva într-un tabel nou
                    Button(onClick = { index++; raspuns = 0.5f }) { Text("Următoarea") }
                } else {
                    Text("Mulțumesc pentru răspunsuri!", fontSize = 16.sp)
                }
            }
        }

        // două carduri mici: pulsul (simulat) și ultimul check-in (din baza de date)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CardSticla(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Pulsul acum", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("74 bpm", fontSize = 22.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                    Text("date simulate, banda vine la M2", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            CardSticla(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Ultimul check-in", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(ultimul?.cuvant ?: "–", fontSize = 22.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                    Text(
                        if (ultimul != null) "intensitate ${ultimul.intensitate}/5" else "încă niciunul",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // butonul care duce la check-in
        CardSticla(modifier = Modifier.fillMaxWidth(), onClick = onCheckin) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Numește ce simți", fontWeight = FontWeight.SemiBold)
                    Text("check-in în 2 pași", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("›", fontSize = 26.sp)
            }
        }
    }
}