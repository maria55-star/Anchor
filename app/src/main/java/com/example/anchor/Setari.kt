package com.example.anchor

import android.content.Context
import androidx.compose.ui.graphics.Color

// ---------- Opțiunile pe care utilizatorul le alege în Setări ----------

enum class ModTema(val eticheta: String) {
    TELEFON("Ca telefonul"),
    ZI("Zi"),
    NOAPTE("Noapte")
}

enum class FormaLumi(val eticheta: String) {
    SFERA("Sferă"),
    STEA("Stea"),
    NOR("Nor"),
    PICATURA("Picătură"),
    ROMB("Romb"),
    FLOARE("Floare"),
    INIMA("Inimă")
}

// O paletă = trei culori: accentul pentru noapte, accentul pentru zi și aura lui Lumi
enum class Paleta(
    val eticheta: String,
    val accentNoapte: Color,
    val accentZi: Color,
    val aura: Color
) {
    APUS("Apus", Color(0xFFF4B8A0), Color(0xFF8E3A55), Color(0xFFE08FA0)),
    OCEAN("Ocean", Color(0xFF8EC5F2), Color(0xFF2F6FA3), Color(0xFF6FA8DC)),
    NISIP("Nisip", Color(0xFFE3C48E), Color(0xFF8A6A2F), Color(0xFFD9B26F)),
    CEATA("Ceață", Color(0xFFB9C2D6), Color(0xFF56607A), Color(0xFF9AA6C4)),
    TRANDAFIR("Trandafir", Color(0xFFF1A7BD), Color(0xFFA3305A), Color(0xFFE57A9C))
}

// Toate setările la un loc. data class ne dă gratis funcția copy(),
// cu care schimbăm o singură valoare: setari.copy(paleta = Paleta.OCEAN)
data class Setari(
    val modTema: ModTema = ModTema.TELEFON,
    val paleta: Paleta = Paleta.APUS,
    val forma: FormaLumi = FormaLumi.SFERA,
    val lumiPeAcasa: Boolean = true
)

// Salvează setările în SharedPreferences: un fișier mic, cu perechi cheie -> valoare.
// Așa alegerile rămân și după ce închizi aplicația.
class DepozitSetari(context: Context) {

    private val prefs = context.getSharedPreferences("anchor_setari", Context.MODE_PRIVATE)

    fun citeste(): Setari {
        // valueOf poate da eroare dacă textul salvat nu mai există, de aceea runCatching
        val mod = runCatching {
            ModTema.valueOf(prefs.getString("mod_tema", null) ?: ModTema.TELEFON.name)
        }.getOrDefault(ModTema.TELEFON)

        val paleta = runCatching {
            Paleta.valueOf(prefs.getString("paleta", null) ?: Paleta.APUS.name)
        }.getOrDefault(Paleta.APUS)

        val forma = runCatching {
            FormaLumi.valueOf(prefs.getString("forma", null) ?: FormaLumi.SFERA.name)
        }.getOrDefault(FormaLumi.SFERA)

        return Setari(
            modTema = mod,
            paleta = paleta,
            forma = forma,
            lumiPeAcasa = prefs.getBoolean("lumi_pe_acasa", true)
        )
    }

    fun salveaza(s: Setari) {
        prefs.edit()
            .putString("mod_tema", s.modTema.name)
            .putString("paleta", s.paleta.name)
            .putString("forma", s.forma.name)
            .putBoolean("lumi_pe_acasa", s.lumiPeAcasa)
            .apply()
    }
}