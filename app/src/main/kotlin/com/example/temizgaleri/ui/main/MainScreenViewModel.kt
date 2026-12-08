package com.example.temizgaleri.ui.main

import android.app.Application
import android.content.IntentSender
import android.os.Build
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.temizgaleri.data.DuplicateGroup
import com.example.temizgaleri.data.DuplicateScanner
import com.example.temizgaleri.data.FolderCategory
import com.example.temizgaleri.data.PhotoItem
import com.example.temizgaleri.data.ScanPhase
import com.example.temizgaleri.data.ScanProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class TrashResultBanner(
    val count: Int,
    val freedBytes: Long
)

data class MainUiState(
    val hasPermission: Boolean = false,
    val isScanning: Boolean = false,
    val progress: ScanProgress = ScanProgress(),
    val totalPhotosScanned: Int = 0,
    val groups: List<DuplicateGroup> = emptyList(),
    val selectedCategory: FolderCategory = FolderCategory.ALL,
    val inspectedItem: Pair<String, PhotoItem>? = null, // groupId to PhotoItem
    val showConfirmSheet: Boolean = false,
    val lastTrashBanner: TrashResultBanner? = null,
    val errorMessage: String? = null
) {
    val visibleGroups: List<DuplicateGroup>
        get() = if (selectedCategory == FolderCategory.ALL) {
            groups
        } else {
            groups.filter { grp -> grp.items.any { it.folderCategory == selectedCategory } }
        }

    val selectedCount: Int
        get() = groups.sumOf { it.selectedForDeleteIds.size }

    val selectedBytes: Long
        get() = groups.sumOf { it.reclaimableBytes }

    val totalDuplicatePhotos: Int
        get() = groups.sumOf { (it.items.size - 1).coerceAtLeast(0) }

    val totalReclaimableBytes: Long
        get() = groups.sumOf { it.totalDuplicateBytes }
}

class MainScreenViewModel(application: Application) : AndroidViewModel(application) {

    private val scanner = DuplicateScanner(application.applicationContext)
    private var scanJob: Job? = null
    private var pendingDeleteIds: Set<Long> = emptySet()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun onPermissionUpdated(granted: Boolean) {
        val wasGranted = _uiState.value.hasPermission
        _uiState.update { it.copy(hasPermission = granted) }
        if (granted && (!wasGranted || _uiState.value.progress.phase == ScanPhase.IDLE)) {
            startScan()
        }
    }

    fun startScan() {
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isScanning = true,
                    errorMessage = null,
                    lastTrashBanner = null,
                    progress = ScanProgress(phase = ScanPhase.INDEXING)
                )
            }
            try {
                val result = scanner.scanExactDuplicates { progress ->
                    _uiState.update { it.copy(progress = progress) }
                }
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        totalPhotosScanned = result.totalPhotosScanned,
                        groups = result.groups,
                        progress = ScanProgress(
                            phase = ScanPhase.DONE,
                            processed = result.totalPhotosScanned,
                            total = result.totalPhotosScanned
                        )
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        errorMessage = "Tarama sırasında hata: ${e.localizedMessage ?: "Bilinmeyen hata"}"
                    )
                }
            }
        }
    }

    fun selectCategory(category: FolderCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun togglePhotoSelection(groupId: String, photoId: Long) {
        _uiState.update { state ->
            val updated = state.groups.map { grp ->
                if (grp.id != groupId) grp
                else {
                    val newSet = grp.selectedForDeleteIds.toMutableSet()
                    if (photoId in newSet) {
                        newSet.remove(photoId)
                    } else {
                        // Eğer korunan fotoğraf silinmek istenirse ve başka fotoğraf yoksa bile kullanıcı kararına izin ver,
                        // ancak en az 1 korunan kalması önerilir; yine de toggle serbest.
                        newSet.add(photoId)
                    }
                    grp.copy(selectedForDeleteIds = newSet)
                }
            }
            state.copy(groups = updated)
        }
    }

    fun promoteToOriginal(groupId: String, newKeptId: Long) {
        _uiState.update { state ->
            val updated = state.groups.map { grp ->
                if (grp.id != groupId) grp
                else {
                    val newDeleteIds = grp.items.filter { it.id != newKeptId }.map { it.id }.toSet()
                    grp.copy(keptPhotoId = newKeptId, selectedForDeleteIds = newDeleteIds)
                }
            }
            state.copy(groups = updated)
        }
    }

    fun toggleGroupDuplicates(groupId: String) {
        _uiState.update { state ->
            val updated = state.groups.map { grp ->
                if (grp.id != groupId) grp
                else {
                    val hasAny = grp.selectedForDeleteIds.isNotEmpty()
                    val newSet = if (hasAny) {
                        emptySet()
                    } else {
                        grp.items.filter { it.id != grp.keptPhotoId }.map { it.id }.toSet()
                    }
                    grp.copy(selectedForDeleteIds = newSet)
                }
            }
            state.copy(groups = updated)
        }
    }

    fun selectAllDuplicates() {
        _uiState.update { state ->
            val updated = state.groups.map { grp ->
                val deleteIds = grp.items.filter { it.id != grp.keptPhotoId }.map { it.id }.toSet()
                grp.copy(selectedForDeleteIds = deleteIds)
            }
            state.copy(groups = updated)
        }
    }

    fun clearAllSelections() {
        _uiState.update { state ->
            state.copy(groups = state.groups.map { it.copy(selectedForDeleteIds = emptySet()) })
        }
    }

    fun openInspector(groupId: String, item: PhotoItem) {
        _uiState.update { it.copy(inspectedItem = groupId to item) }
    }

    fun closeInspector() {
        _uiState.update { it.copy(inspectedItem = null) }
    }

    fun setConfirmSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showConfirmSheet = visible) }
    }

    fun dismissTrashBanner() {
        _uiState.update { it.copy(lastTrashBanner = null) }
    }

    fun buildTrashIntentSender(): IntentSender? {
        val selectedItems = _uiState.value.groups.flatMap { grp ->
            grp.items.filter { it.id in grp.selectedForDeleteIds }
        }
        if (selectedItems.isEmpty()) return null
        pendingDeleteIds = selectedItems.map { it.id }.toSet()

        val resolver = getApplication<Application>().contentResolver
        val uris = selectedItems.map { it.uri }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            MediaStore.createTrashRequest(resolver, uris, true).intentSender
        } else {
            null
        }
    }

    fun performLegacyDelete() {
        val selectedItems = _uiState.value.groups.flatMap { grp ->
            grp.items.filter { it.id in grp.selectedForDeleteIds }
        }
        if (selectedItems.isEmpty()) return
        pendingDeleteIds = selectedItems.map { it.id }.toSet()

        viewModelScope.launch {
            val resolver = getApplication<Application>().contentResolver
            val deleted = mutableSetOf<Long>()
            withContext(Dispatchers.IO) {
                for (item in selectedItems) {
                    val rows = runCatching { resolver.delete(item.uri, null, null) }.getOrDefault(0)
                    if (rows > 0) deleted.add(item.id)
                }
            }
            onTrashConfirmed(deleted)
        }
    }

    fun onTrashApprovedByUser() {
        onTrashConfirmed(pendingDeleteIds)
    }

    private fun onTrashConfirmed(deletedIds: Set<Long>) {
        if (deletedIds.isEmpty()) {
            _uiState.update { it.copy(showConfirmSheet = false) }
            return
        }
        _uiState.update { state ->
            var freedBytes = 0L
            var removedCount = 0
            val newGroups = state.groups.mapNotNull { grp ->
                val remaining = grp.items.filter { item ->
                    val isDel = item.id in deletedIds
                    if (isDel) {
                        freedBytes += item.sizeBytes
                        removedCount++
                    }
                    !isDel
                }
                if (remaining.size <= 1) {
                    null
                } else {
                    val newKept = if (remaining.any { it.id == grp.keptPhotoId }) {
                        grp.keptPhotoId
                    } else {
                        remaining.first().id
                    }
                    grp.copy(
                        items = remaining,
                        keptPhotoId = newKept,
                        selectedForDeleteIds = grp.selectedForDeleteIds - deletedIds
                    )
                }
            }
            pendingDeleteIds = emptySet()
            state.copy(
                groups = newGroups,
                showConfirmSheet = false,
                inspectedItem = null,
                lastTrashBanner = TrashResultBanner(count = removedCount, freedBytes = freedBytes)
            )
        }
    }
}
