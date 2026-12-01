package com.example.anchor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Orice schimbare cheamă onSetari cu o copie a setărilor; MainActivity o salvează,
// iar tema se actualizează imediat.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EcranSetari(setari: Setari, onSetari: (Setari) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Setări", fontSize = 28.sp, fontFamily = FontFamily.Serif)

        // previzualizare: Lumi cu forma și paleta alese acum
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Lumi(forma = setari.forma, aura = setari.paleta.aura, marime = 130.dp)
        }

        // ----- Zi / noapte -----
        CardSticla(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Zi / noapte", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ModTema.values().forEach { mod ->
                        FilterChip(
                            selected = setari.modTema == mod,
                            onClick = { onSetari(setari.copy(modTema = mod)) },
                            label = { Text(mod.eticheta) }
                        )
                    }
                }
            }
        }

        // ----- Paleta de culori -----
        CardSticla(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Paleta de culori", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Paleta.values().forEach { p ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onSetari(setari.copy(paleta = p)) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(p.accentNoapte, p.aura)))
                                    .then(
                                        if (p == setari.paleta)
                                            Modifier.border(3.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                                        else Modifier
                                    )
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(p.eticheta, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // ----- Forma lui Lumi -----
        CardSticla(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Forma lui Lumi", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormaLumi.values().forEach { f ->
                        FilterChip(
                            selected = setari.forma == f,
                            onClick = { onSetari(setari.copy(forma = f)) },
                            label = { Text(f.eticheta) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Lumi pe ecranul principal")
                    Switch(
                        checked = setari.lumiPeAcasa,
                        onCheckedChange = { onSetari(setari.copy(lumiPeAcasa = it)) }
                    )
                }
            }
        }
    }
}