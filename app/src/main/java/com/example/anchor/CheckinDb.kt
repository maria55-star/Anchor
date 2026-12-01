package com.example.anchor

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Un check-in = o înregistrare din jurnal (un rând din tabel)
data class Checkin(
    val id: Long = 0,                  // 0 = încă nesalvat în baza de date
    val cadran: String,                // ex. "Energie mare · neplăcut"
    val cuvant: String,                // ex. "încordat"
    val intensitate: Int,              // 1..5
    val nota: String,                  // context / notiță (opțional)
    val data: Long = System.currentTimeMillis()
)

// Baza de date locală (SQLite) -> datele rămân salvate și după închiderea aplicației
class CheckinDb(context: Context) : SQLiteOpenHelper(context, "banda.db", null, 1) {

    // Se apelează o singură dată, când baza de date nu există încă: creează tabelul
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE checkin (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "cadran TEXT NOT NULL, " +
                    "cuvant TEXT NOT NULL, " +
                    "intensitate INTEGER NOT NULL, " +
                    "nota TEXT, " +
                    "data INTEGER NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS checkin")
        onCreate(db)
    }

    // Transformă un Checkin în perechi coloană -> valoare
    private fun valori(c: Checkin) = ContentValues().apply {
        put("cadran", c.cadran)
        put("cuvant", c.cuvant)
        put("intensitate", c.intensitate)
        put("nota", c.nota)
        put("data", c.data)
    }

    // CREATE
    fun adauga(c: Checkin): Long =
        writableDatabase.insert("checkin", null, valori(c))

    // READ
    fun toate(): List<Checkin> {
        val lista = mutableListOf<Checkin>()
        readableDatabase.rawQuery(
            "SELECT id, cadran, cuvant, intensitate, nota, data FROM checkin ORDER BY data DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(
                    Checkin(
                        id = cursor.getLong(0),
                        cadran = cursor.getString(1),
                        cuvant = cursor.getString(2),
                        intensitate = cursor.getInt(3),
                        nota = cursor.getString(4) ?: "",
                        data = cursor.getLong(5)
                    )
                )
            }
        }
        return lista
    }

    // UPDATE
    fun modifica(c: Checkin): Int =
        writableDatabase.update("checkin", valori(c), "id = ?", arrayOf(c.id.toString()))

    // DELETE
    fun sterge(id: Long): Int =
        writableDatabase.delete("checkin", "id = ?", arrayOf(id.toString()))
}
