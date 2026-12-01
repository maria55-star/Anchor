package com.example.anchor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

// Ecranele aplicației. Navigarea se face schimbând o singură variabilă de stare.
enum class Ecran { ACASA, JURNAL, ASISTENT, SETARI, CHECKIN, SESIUNE }

// Pe acestea se vede bara de jos
private val ECRANE_CU_BARA = setOf(Ecran.ACASA, Ecran.JURNAL, Ecran.ASISTENT, Ecran.SETARI)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = CheckinDb(this)
        val depozit = DepozitSetari(this)

        setContent {
            // setările se citesc o singură dată; la fiecare schimbare se salvează
            var setari by remember { mutableStateOf(depozit.citeste()) }

            AnchorTheme(setari) {
                AplicatiaAnchor(
                    db = db,
                    setari = setari,
                    onSetari = {
                        setari = it
                        depozit.salveaza(it)
                    }
                )
            }
        }
    }
}

@Composable
fun AplicatiaAnchor(db: CheckinDb, setari: Setari, onSetari: (Setari) -> Unit) {
    // starea aplicației: ecranul curent, check-in-ul editat (null = nou) și lista din baza de date
    var ecran by remember { mutableStateOf(Ecran.ACASA) }
    var deEditat by remember { mutableStateOf<Checkin?>(null) }
    var lista by remember { mutableStateOf(db.toate()) }

    fun reincarca() { lista = db.toate() }

    // butonul Înapoi al telefonului duce la Acasă
    if (ecran != Ecran.ACASA) {
        BackHandler { ecran = Ecran.ACASA }
    }

    FundalAplicatie(aura = setari.paleta.aura) {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {

            // zona de sus: ecranul curent
            Box(modifier = Modifier.weight(1f)) {
                when (ecran) {
                    Ecran.ACASA -> EcranAcasa(
                        ultimul = lista.firstOrNull(),
                        setari = setari,
                        onCheckin = { deEditat = null; ecran = Ecran.CHECKIN }
                    )

                    Ecran.JURNAL -> EcranJurnal(
                        lista = lista,
                        onAdauga = { deEditat = null; ecran = Ecran.CHECKIN },
                        onEditeaza = { deEditat = it; ecran = Ecran.CHECKIN },
                        onSterge = { db.sterge(it.id); reincarca() }          // DELETE
                    )

                    Ecran.CHECKIN -> EcranCheckin(
                        initial = deEditat,
                        onSalveaza = { c ->
                            if (c.id == 0L) db.adauga(c) else db.modifica(c)    // CREATE sau UPDATE
                            reincarca()
                            ecran = Ecran.JURNAL
                        },
                        onAnuleaza = { ecran = Ecran.ACASA }
                    )

                    Ecran.SESIUNE -> EcranSesiune(
                        setari = setari,
                        onInchide = { ecran = Ecran.ACASA }
                    )

                    Ecran.ASISTENT -> EcranAsistent(setari)

                    Ecran.SETARI -> EcranSetari(setari, onSetari)
                }
            }

            // zona de jos: bara de navigare
            if (ecran in ECRANE_CU_BARA) {
                BaraJos(
                    ecran = ecran,
                    onAlege = { ecran = it },
                    onRespira = { ecran = Ecran.SESIUNE }
                )
            }
        }
    }
}