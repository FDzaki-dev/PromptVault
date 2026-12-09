package com.elprompter.promptvault.util

/**
 * [Batch 1.0.134] Hasil urai pesan log pemindahan file: [fileName] tanpa tanda kutip dan [destination] apa adanya
 * ("PromptVault/Gambar/", "folder tujuan kustom/Sortify project/", "folder Shizuku/Video/").
 */
data class SortedMoveParts(val fileName: String, val destination: String)

/** Pemisah antara nama file berkutip dan tujuan pada pesan log pemindahan (kutip penutup, spasi, panah, spasi). */
private const val SORTED_MOVE_SEPARATOR = "\" -> "

/**
 * [Batch 1.0.134] Mengurai pesan log pemindahan file `"<nama file>" -> <tujuan>` (ditulis `FileSorter` untuk tujuan lokal, SAF,
 * dan Shizuku) agar layar Riwayat Aktivitas bisa menampilkan nama file dan tujuan di baris sendiri-sendiri, tidak satu kalimat
 * yang patah di tengah. Hanya untuk tampilan: pesan di penyimpanan, pencarian, dan ekspor salin TIDAK berubah.
 *
 * Pemisah dicari dari belakang: nama folder rule tidak boleh memuat tanda kutip ([validateRuleFolderName]), jadi kemunculan
 * TERAKHIR `" -> ` pasti batas nama file dan tujuan walau nama file memuat potongan serupa. Pesan lain (ringkasan scan, undo,
 * galat) mengembalikan `null` supaya layar menampilkannya utuh seperti sebelumnya.
 */
fun parseSortedMoveMessage(message: String): SortedMoveParts? {
    if (!message.startsWith("\"")) return null
    val separatorIndex = message.lastIndexOf(SORTED_MOVE_SEPARATOR)
    if (separatorIndex <= 1) return null
    val fileName = message.substring(1, separatorIndex)
    val destination = message.substring(separatorIndex + SORTED_MOVE_SEPARATOR.length).trim()
    if (fileName.isBlank() || destination.isEmpty()) return null
    return SortedMoveParts(fileName, destination)
}
