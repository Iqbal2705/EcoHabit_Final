
package com.example.mobile_iqbal.Activity

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ActivityStore {

    private const val PREF_NAME = "activity_store"
    private const val KEY_FAVORITES = "favorites"
    private const val KEY_HISTORY = "history_urut"
    private const val KEY_POIN = "poin"
    private const val KEY_CHECKLIST = "checklist"
    private const val KEY_TANGGAL_CHECKLIST = "tanggal_checklist"
    private const val KEY_CHALLENGE_HARI = "challenge_hari"
    private const val KEY_CHALLENGE_TANGGAL = "challenge_tanggal"

    private const val PEMISAH = "|"

    // Poin yang didapat setiap satu aktivitas diselesaikan
    const val POIN_PER_AKTIVITAS = 10

    // Jumlah poin untuk naik satu level
    const val POIN_PER_LEVEL = 250

    private fun preferences(context: Context) =
        context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

    // Tanggal hari ini, dipakai untuk mengatur ulang data harian
    private fun tanggalHariIni(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).format(Date())
    }

    // ===================== FAVORIT =====================

    fun getFavorites(context: Context): Set<String> {
        return preferences(context)
            .getStringSet(KEY_FAVORITES, emptySet())
            ?.toSet() ?: emptySet()
    }

    fun isFavorite(context: Context, nama: String): Boolean {
        return nama in getFavorites(context)
    }

    fun toggleFavorite(context: Context, nama: String) {
        val prefs = preferences(context)
        val favorites = getFavorites(context).toMutableSet()

        if (favorites.contains(nama)) {
            favorites.remove(nama)
        } else {
            favorites.add(nama)
        }

        prefs.edit()
            .putStringSet(KEY_FAVORITES, favorites)
            .apply()
    }

    // ===================== RIWAYAT =====================

    // Riwayat disimpan sebagai satu teks agar urutannya tetap terjaga,
    // sehingga aktivitas terbaru selalu berada di urutan pertama
    fun getHistory(context: Context): List<String> {
        val teks = preferences(context)
            .getString(KEY_HISTORY, "") ?: ""

        if (teks.isBlank()) return emptyList()

        return teks.split(PEMISAH)
            .filter { it.isNotBlank() }
    }

    fun addHistory(context: Context, nama: String) {
        val riwayat = getHistory(context).toMutableList()

        // Aktivitas yang diulang dipindahkan ke urutan teratas
        riwayat.remove(nama)
        riwayat.add(0, nama)

        preferences(context).edit()
            .putString(KEY_HISTORY, riwayat.joinToString(PEMISAH))
            .apply()
    }

    // ===================== POIN & LEVEL =====================

    fun getPoin(context: Context): Int {
        return preferences(context).getInt(KEY_POIN, 0)
    }

    fun tambahPoin(context: Context, jumlah: Int) {
        val poin = (getPoin(context) + jumlah).coerceAtLeast(0)

        preferences(context).edit()
            .putInt(KEY_POIN, poin)
            .apply()
    }

    fun getLevel(context: Context): Int {
        return getPoin(context) / POIN_PER_LEVEL + 1
    }

    // Poin yang sudah terkumpul pada level yang sedang berjalan
    fun getPoinLevel(context: Context): Int {
        return getPoin(context) % POIN_PER_LEVEL
    }

    // ===================== CHECKLIST HARIAN =====================

    // Checklist hanya berlaku untuk hari ini.
    // Jika tanggal sudah berganti, checklist dikosongkan kembali
    private fun getChecklist(context: Context): MutableSet<String> {
        val prefs = preferences(context)

        val tanggalTersimpan = prefs.getString(
            KEY_TANGGAL_CHECKLIST,
            ""
        )

        if (tanggalTersimpan != tanggalHariIni()) {
            prefs.edit()
                .putString(KEY_TANGGAL_CHECKLIST, tanggalHariIni())
                .remove(KEY_CHECKLIST)
                .apply()

            return mutableSetOf()
        }

        return prefs.getStringSet(KEY_CHECKLIST, emptySet())
            ?.toMutableSet() ?: mutableSetOf()
    }

    fun isChecklistSelesai(context: Context, kode: String): Boolean {
        return kode in getChecklist(context)
    }

    // Mengubah status checklist, lalu mengembalikan status terbarunya
    fun toggleChecklist(context: Context, kode: String): Boolean {
        val checklist = getChecklist(context)
        val selesai: Boolean

        if (checklist.contains(kode)) {
            checklist.remove(kode)
            selesai = false
            tambahPoin(context, -POIN_PER_AKTIVITAS)
        } else {
            checklist.add(kode)
            selesai = true
            tambahPoin(context, POIN_PER_AKTIVITAS)
        }

        preferences(context).edit()
            .putStringSet(KEY_CHECKLIST, checklist)
            .apply()

        return selesai
    }

    // Jumlah checklist yang sudah diselesaikan hari ini
    fun jumlahChecklistSelesai(context: Context): Int {
        return getChecklist(context).size
    }

    // ===================== CHALLENGE =====================

    fun getChallengeHari(context: Context): Int {
        return preferences(context).getInt(KEY_CHALLENGE_HARI, 0)
    }

    // Challenge hanya boleh diselesaikan satu kali dalam sehari
    fun isChallengeSelesaiHariIni(context: Context): Boolean {
        val tanggal = preferences(context)
            .getString(KEY_CHALLENGE_TANGGAL, "")

        return tanggal == tanggalHariIni()
    }

    // Menyimpan progress challenge,
    // lalu mengembalikan jumlah hari terbaru
    fun selesaikanChallenge(context: Context, targetHari: Int): Int {
        val hari = (getChallengeHari(context) + 1)
            .coerceAtMost(targetHari)

        preferences(context).edit()
            .putInt(KEY_CHALLENGE_HARI, hari)
            .putString(KEY_CHALLENGE_TANGGAL, tanggalHariIni())
            .apply()

        return hari
    }
}
