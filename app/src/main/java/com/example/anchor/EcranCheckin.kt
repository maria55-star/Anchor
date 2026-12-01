package com.example.anchor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Un cadran din modelul circumplex (Russell, 1980): nume, cuvintele lui și o culoare.
// Numele rămân exact cele din baza de date, ca să nu se strice check-in-urile vechi.
data class Cadran(val nume: String, val cuvinte: List<String>, val culoare: Color)

val CADRANE = listOf(
    Cadran("Energie mare · neplăcut", listOf("agitat", "încordat", "iritat", "copleșit"), Color(0xFFE8A0A0)),
    Cadran("Energie mare · plăcut", listOf("entuziasmat", "energic", "emoționat"), Color(0xFFF0CF8E)),
    Cadran("Energie mică · neplăcut", listOf("obosit", "trist", "descurajat", "gol"), Color(0xFF9DB4E0)),
    Cadran("Energie mică · plăcut", listOf("calm", "relaxat", "mulțumit"), Color(0xFFA9D4D0))
)

// Același ecran servește și pentru adăugare (initial == null), și pentru editare.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EcranCheckin(
    initial: Checkin?,
    onSalveaza: (Checkin) -> Unit,
    onAnuleaza: () -> Unit
) {
    var pas by remember { mutableIntStateOf(1) }
    var indexCadran by remember {
        mutableIntStateOf(CADRANE.indexOfFirst { it.nume == initial?.cadran }.coerceAtLeast(0))
    }
    var cuvant by remember { mutableStateOf(initial?.cuvant ?: CADRANE[indexCadran].cuvinte[0]) }
    var intensitate by remember { mutableFloatStateOf((initial?.intensitate ?: 3).toFloat()) }
    var nota by remember { mutableStateOf(initial?.nota ?: "") }

    // în pasul 2, butonul Înapoi al telefonului se întoarce la pasul 1
    BackHandler(enabled = pas == 2) { pas = 1 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (initial == null) "Numește ce simți" else "Editează check-in-ul",
                fontSize = 24.sp,
                fontFamily = FontFamily.Serif
            )
            Text("Pasul $pas din 2", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(16.dp))

        if (pas == 1) {
            // ----- Pasul 1: cadranul și cuvântul exact -----
            Text("Cum e energia ta și cât de plăcut te simți?", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))

            // grila 2x2: două rânduri a câte două cadrane
            for (rand in 0..1) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (coloana in 0..1) {
                        val i = rand * 2 + coloana
                        CadranCard(
                            cadran = CADRANE[i],
                            selectat = i == indexCadran,
                            modifier = Modifier.weight(1f)
                        ) {
                            indexCadran = i
                            cuvant = CADRANE[i].cuvinte[0]   // la schimbarea cadranului, primul cuvânt
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            Text("Ce cuvânt descrie cel mai bine starea?", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CADRANE[indexCadran].cuvinte.forEach { w ->
                    FilterChip(
                        selected = cuvant == w,
                        onClick = { cuvant = w },
                        label = { Text(w) }
                    )
                }
            }
            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onAnuleaza) { Text("Anulează") }
                Button(onClick = { pas = 2 }) { Text("Continuă") }
            }
        } else {
            // ----- Pasul 2: intensitatea și contextul -----
            Text("Starea ta: $cuvant", fontSize = 18.sp, fontFamily = FontFamily.Serif)
            Spacer(Modifier.height(16.dp))

            Text("Cât de intens? ${intensitate.toInt()}/5", fontWeight = FontWeight.SemiBold)
            Slider(
                value = intensitate,
                onValueChange = { intensitate = it },
                valueRange = 1f..5f,
                steps = 3
            )
            Spacer(Modifier.height(16.dp))

            Text("Context (opțional)", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = nota,
                onValueChange = { nota = it },
                placeholder = { Text("ex. examen, somn puțin") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { pas = 1 }) { Text("Înapoi") }
                Button(onClick = {
                    onSalveaza(
                        Checkin(
                            id = initial?.id ?: 0L,
                            cadran = CADRANE[indexCadran].nume,
                            cuvant = cuvant,
                            intensitate = intensitate.toInt(),
                            nota = nota.trim(),
                            data = initial?.data ?: System.currentTimeMillis()
                        )
                    )
                }) { Text("Salvează") }
            }
        }
    }
}

// Un pătrat colorat din grila cadranelor; cel ales are contur gros
@Composable
private fun CadranCard(
    cadran: Cadran,
    selectat: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val forma = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .height(96.dp)
            .clip(forma)
            .background(cadran.culoare.copy(alpha = if (selectat) 1f else 0.55f))
            .then(
                if (selectat) Modifier.border(3.dp, MaterialTheme.colorScheme.onBackground, forma)
                else Modifier
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Text(
            text = cadran.nume.replace(" · ", "\n"),
            color = Color(0xFF2A1D20),
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}