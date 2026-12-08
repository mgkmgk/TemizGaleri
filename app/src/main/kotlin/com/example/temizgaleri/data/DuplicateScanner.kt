package com.example.temizgaleri.data

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.LruCache
import android.util.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.security.MessageDigest

data class ScanResult(
    val totalPhotosScanned: Int,
    val groups: List<DuplicateGroup>
)

object PhotoBitmapCache {
    private val maxKb = (Runtime.getRuntime().maxMemory() / 1024L / 8L).toInt().coerceIn(8192, 32768)
    private val thumbCache = object : LruCache<Long, Bitmap>(maxKb) {
        override fun sizeOf(key: Long, value: Bitmap): Int = value.byteCount / 1024
    }

    suspend fun getThumbnail(context: Context, id: Long, uri: Uri, sizePx: Int = 340): Bitmap? {
        thumbCache.get(id)?.let { return it }
        return withContext(Dispatchers.IO) {
            val bmp = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    context.contentResolver.loadThumbnail(uri, Size(sizePx, sizePx), null)
                } else {
                    decodeSampledBitmap(context.contentResolver, uri, sizePx, sizePx)
                }
            }.getOrNull()
            if (bmp != null) {
                thumbCache.put(id, bmp)
            }
            bmp
        }
    }

    suspend fun getPreviewBitmap(context: Context, uri: Uri, maxDim: Int = 1280): Bitmap? {
        return withContext(Dispatchers.IO) {
            runCatching {
                decodeSampledBitmap(context.contentResolver, uri, maxDim, maxDim)
            }.getOrNull()
        }
    }

    private fun decodeSampledBitmap(resolver: ContentResolver, uri: Uri, reqW: Int, reqH: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var inSampleSize = 1
        val h = bounds.outHeight
        val w = bounds.outWidth
        if (h > reqH || w > reqW) {
            val halfH = h / 2
            val halfW = w / 2
            while ((halfH / inSampleSize) >= reqH && (halfW / inSampleSize) >= reqW) {
                inSampleSize *= 2
            }
        }
        val opts = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    }
}

class DuplicateScanner(private val context: Context) {

    suspend fun scanExactDuplicates(
        onProgress: (ScanProgress) -> Unit
    ): ScanResult = withContext(Dispatchers.IO) {
        onProgress(ScanProgress(phase = ScanPhase.INDEXING, processed = 0, total = 0))

        val allPhotos = queryAllImages()
        val totalPhotos = allPhotos.size
        if (totalPhotos == 0) {
            onProgress(ScanProgress(phase = ScanPhase.DONE, processed = 0, total = 0))
            return@withContext ScanResult(0, emptyList())
        }

        // Aşama 1: Aynı byte boyutuna sahip adayları grupla (yanlış pozitif sıfır, çok hızlı)
        val sizeBuckets = allPhotos
            .filter { it.sizeBytes > 0L }
            .groupBy { it.sizeBytes }
            .values
            .filter { it.size > 1 }

        val candidates = sizeBuckets.flatten()
        if (candidates.isEmpty()) {
            onProgress(ScanProgress(phase = ScanPhase.DONE, processed = totalPhotos, total = totalPhotos))
            return@withContext ScanResult(totalPhotos, emptyList())
        }

        onProgress(
            ScanProgress(
                phase = ScanPhase.HASHING,
                processed = 0,
                total = candidates.size,
                candidateCount = candidates.size
            )
        )

        // Aşama 2: Kısmi hash (baş + son 8KB) ile hızlı eleme
        var hashedCount = 0
        val partialBuckets = mutableMapOf<String, MutableList<PhotoItem>>()
        for (bucket in sizeBuckets) {
            currentCoroutineContext().ensureActive()
            for (photo in bucket) {
                currentCoroutineContext().ensureActive()
                val partialKey = "${photo.sizeBytes}_${computePartialSha256(photo.uri, photo.sizeBytes) ?: "err_${photo.id}"}"
                partialBuckets.getOrPut(partialKey) { mutableListOf() }.add(photo)
                hashedCount++
                if (hashedCount % 8 == 0 || hashedCount == candidates.size) {
                    onProgress(
                        ScanProgress(
                            phase = ScanPhase.HASHING,
                            processed = hashedCount / 2,
                            total = candidates.size,
                            candidateCount = candidates.size
                        )
                    )
                }
            }
        }

        val fullCandidates = partialBuckets.values.filter { it.size > 1 }.flatten()
        val exactGroupsMap = mutableMapOf<String, MutableList<PhotoItem>>()
        var fullProcessed = 0

        // Aşama 3: Tam SHA-256 doğrulaması
        for (photo in fullCandidates) {
            currentCoroutineContext().ensureActive()
            val fullHash = computeFullSha256(photo.uri)
            if (fullHash != null) {
                val updated = photo.copy(sha256 = fullHash)
                exactGroupsMap.getOrPut(fullHash) { mutableListOf() }.add(updated)
            }
            fullProcessed++
            if (fullProcessed % 4 == 0 || fullProcessed == fullCandidates.size) {
                val mappedProgress = (candidates.size / 2) + ((fullProcessed * (candidates.size / 2)) / fullCandidates.size.coerceAtLeast(1))
                onProgress(
                    ScanProgress(
                        phase = ScanPhase.HASHING,
                        processed = mappedProgress.coerceAtMost(candidates.size),
                        total = candidates.size,
                        candidateCount = candidates.size
                    )
                )
            }
        }

        // En yüksek çözünürlüklü & en eski orijinali koru, kopyaları silmeye işaretle
        val groups = exactGroupsMap.entries
            .filter { it.value.size > 1 }
            .map { (hash, items) ->
                val sorted = items.sortedWith(
                    compareByDescending<PhotoItem> { it.pixelCount }
                        .thenBy { it.folderCategory != FolderCategory.CAMERA }
                        .thenBy { if (it.dateTakenMs > 0) it.dateTakenMs else Long.MAX_VALUE }
                        .thenBy { it.id }
                )
                val keepId = sorted.first().id
                val deleteIds = sorted.drop(1).map { it.id }.toSet()
                DuplicateGroup(
                    id = hash,
                    sha256 = hash,
                    items = sorted,
                    keptPhotoId = keepId,
                    selectedForDeleteIds = deleteIds
                )
            }
            .sortedByDescending { it.totalDuplicateBytes }

        onProgress(
            ScanProgress(
                phase = ScanPhase.DONE,
                processed = candidates.size,
                total = candidates.size,
                candidateCount = candidates.size
            )
        )
        ScanResult(totalPhotos, groups)
    }

    private fun queryAllImages(): List<PhotoItem> {
        val result = mutableListOf<PhotoItem>()
        val resolver = context.contentResolver
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val projection = buildList {
            add(MediaStore.Images.Media._ID)
            add(MediaStore.Images.Media.DISPLAY_NAME)
            add(MediaStore.Images.Media.SIZE)
            add(MediaStore.Images.Media.WIDTH)
            add(MediaStore.Images.Media.HEIGHT)
            add(MediaStore.Images.Media.DATE_TAKEN)
            add(MediaStore.Images.Media.DATE_ADDED)
            add(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Images.Media.RELATIVE_PATH)
            }
        }.toTypedArray()

        val selection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            "${MediaStore.MediaColumns.IS_TRASHED} = 0"
        } else {
            null
        }

        resolver.query(
            collection,
            projection,
            selection,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            val wCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
            val hCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
            val dateTakenCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
            val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            val bucketCol = cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            val relCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                cursor.getColumnIndex(MediaStore.Images.Media.RELATIVE_PATH)
            } else -1

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                val name = cursor.getString(nameCol) ?: "photo_$id.jpg"
                val size = cursor.getLong(sizeCol)
                val width = cursor.getInt(wCol)
                val height = cursor.getInt(hCol)
                val dateTaken = cursor.getLong(dateTakenCol).let {
                    if (it > 0L) it else cursor.getLong(dateAddedCol) * 1000L
                }
                val bucket = if (bucketCol >= 0) cursor.getString(bucketCol) ?: "" else ""
                val relPath = if (relCol >= 0) cursor.getString(relCol) ?: "" else ""
                val category = classifyFolder(bucket, relPath)

                result.add(
                    PhotoItem(
                        id = id,
                        uri = uri,
                        displayName = name,
                        sizeBytes = size,
                        width = width,
                        height = height,
                        dateTakenMs = dateTaken,
                        bucketName = bucket.ifBlank { "Galeri" },
                        relativePath = relPath,
                        folderCategory = category
                    )
                )
            }
        }
        return result
    }

    private fun classifyFolder(bucket: String, relPath: String): FolderCategory {
        val combined = "$bucket $relPath".lowercase()
        return when {
            "whatsapp" in combined -> FolderCategory.WHATSAPP
            "screenshot" in combined || "ekran" in combined -> FolderCategory.SCREENSHOTS
            "download" in combined || "indir" in combined -> FolderCategory.DOWNLOADS
            "camera" in combined || "dcim" in combined -> FolderCategory.CAMERA
            else -> FolderCategory.OTHER
        }
    }

    private fun computePartialSha256(uri: Uri, size: Long): String? {
        return runCatching {
            val md = MessageDigest.getInstance("SHA-256")
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val chunk = ByteArray(8192)
                val firstRead = stream.read(chunk)
                if (firstRead > 0) md.update(chunk, 0, firstRead)
                if (size > 16384L) {
                    val toSkip = size - 16384L
                    var skipped = 0L
                    while (skipped < toSkip) {
                        val s = stream.skip(toSkip - skipped)
                        if (s <= 0L) break
                        skipped += s
                    }
                    val lastRead = stream.read(chunk)
                    if (lastRead > 0) md.update(chunk, 0, lastRead)
                }
            } ?: return null
            md.digest().joinToString("") { "%02x".format(it) }
        }.getOrNull()
    }

    private fun computeFullSha256(uri: Uri): String? {
        return runCatching {
            val md = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(65536)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                while (true) {
                    val read = stream.read(buffer)
                    if (read <= 0) break
                    md.update(buffer, 0, read)
                }
            } ?: return null
            md.digest().joinToString("") { "%02x".format(it) }
        }.getOrNull()
    }
}
