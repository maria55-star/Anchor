package com.example.anchor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Jurnalul = partea de READ din CRUD (lista), cu acces la UPDATE (apeși pe card) și DELETE (butonul Șterge)
@Composable
fun EcranJurnal(
    lista: List<Checkin>,
    onAdauga: () -> Unit,
    onEditeaza: (Checkin) -> Unit,
    onSterge: (Checkin) -> Unit
) {
    val format = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Jurnal", fontSize = 28.sp, fontFamily = FontFamily.Serif)
                Text("Check-in-urile tale", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(onClick = onAdauga) { Text("+ Nou") }
        }
        Spacer(Modifier.height(12.dp))

        if (lista.isEmpty()) {
            Text("Nu ai încă niciun check-in. Apasă „+ Nou”.")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(lista, key = { it.id }) { c ->
                CardSticla(modifier = Modifier.fillMaxWidth(), onClick = { onEditeaza(c) }) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${c.cuvant} · intensitate ${c.intensitate}/5", fontWeight = FontWeight.SemiBold)
                            Text(c.cadran, fontSize = 13.sp)
                            if (c.nota.isNotBlank()) Text("„${c.nota}”", fontSize = 13.sp)
                            Text(
                                format.format(Date(c.data)),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { onSterge(c) }) { Text("Șterge") }
                    }
                }
            }
        }
    }
}