package com.example.temizgaleri.data

import android.net.Uri
import java.text.DecimalFormat

enum class FolderCategory(val label: String) {
    ALL("Tümü"),
    CAMERA("Kamera"),
    WHATSAPP("WhatsApp"),
    SCREENSHOTS("Ekran Görüntüsü"),
    DOWNLOADS("İndirilenler"),
    OTHER("Diğer")
}

data class PhotoItem(
    val id: Long,
    val uri: Uri,
    val displayName: String,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val dateTakenMs: Long,
    val bucketName: String,
    val relativePath: String,
    val folderCategory: FolderCategory,
    val sha256: String = ""
) {
    val pixelCount: Long get() = width.toLong() * height.toLong()
    val resolutionText: String
        get() = if (width > 0 && height > 0) "${width}×${height}" else "—"
}

data class DuplicateGroup(
    val id: String,
    val sha256: String,
    val items: List<PhotoItem>,
    val keptPhotoId: Long,
    val selectedForDeleteIds: Set<Long>
) {
    val reclaimableBytes: Long
        get() = items.filter { it.id in selectedForDeleteIds }.sumOf { it.sizeBytes }

    val totalDuplicateBytes: Long
        get() = items.filter { it.id != keptPhotoId }.sumOf { it.sizeBytes }
}

enum class ScanPhase(val title: String) {
    IDLE("Taramaya Hazır"),
    INDEXING("Galeri taranıyor..."),
    HASHING("Birebir kopyalar doğrulanıyor..."),
    DONE("Tarama Tamamlandı")
}

data class ScanProgress(
    val phase: ScanPhase = ScanPhase.IDLE,
    val processed: Int = 0,
    val total: Int = 0,
    val candidateCount: Int = 0
) {
    val fraction: Float
        get() = if (total > 0) (processed.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    val df = DecimalFormat("#,##0.#")
    return when {
        gb >= 1.0 -> "${DecimalFormat("#,##0.00").format(gb)} GB"
        mb >= 1.0 -> "${df.format(mb)} MB"
        else -> "${df.format(kb)} KB"
    }
}
