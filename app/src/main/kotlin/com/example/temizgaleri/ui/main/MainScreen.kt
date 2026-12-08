package com.example.temizgaleri.ui.main

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.temizgaleri.data.DuplicateGroup
import com.example.temizgaleri.data.FolderCategory
import com.example.temizgaleri.data.PhotoBitmapCache
import com.example.temizgaleri.data.PhotoItem
import com.example.temizgaleri.data.ScanPhase
import com.example.temizgaleri.data.formatBytes
import com.example.temizgaleri.ui.theme.ChampagneGold
import com.example.temizgaleri.ui.theme.ChampagneGoldDim
import com.example.temizgaleri.ui.theme.CoralDelete
import com.example.temizgaleri.ui.theme.CoralDeleteDim
import com.example.temizgaleri.ui.theme.EmeraldSafe
import com.example.temizgaleri.ui.theme.EmeraldSafeDim
import com.example.temizgaleri.ui.theme.GlassBorder
import com.example.temizgaleri.ui.theme.GlassBorderStrong
import com.example.temizgaleri.ui.theme.GlassCard
import com.example.temizgaleri.ui.theme.GlassCardElevated
import com.example.temizgaleri.ui.theme.OledBlack
import com.example.temizgaleri.ui.theme.OledSurface
import com.example.temizgaleri.ui.theme.TextMuted
import com.example.temizgaleri.ui.theme.TextPrimary
import com.example.temizgaleri.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainScreenViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()

    val requiredPermissions = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        } else {
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = hasGalleryPermission(context) || results.values.any { it }
        viewModel.onPermissionUpdated(granted)
    }

    val trashLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.onTrashApprovedByUser()
        } else {
            viewModel.setConfirmSheetVisible(false)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.onPermissionUpdated(hasGalleryPermission(context))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
    ) {
        // Koyu OLED üst ambiyans ışıltısı
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x22E6C27A),
                            Color(0x0C34D399),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            TopLuxuryHeader(
                isScanning = state.isScanning,
                hasPermission = state.hasPermission,
                onRescan = { viewModel.startScan() }
            )

            when {
                !state.hasPermission -> {
                    PermissionOnboardingView(
                        onGrantClick = { permissionLauncher.launch(requiredPermissions) }
                    )
                }

                state.isScanning -> {
                    ScanningLuxuryView(
                        phaseTitle = state.progress.phase.title,
                        processed = state.progress.processed,
                        total = state.progress.total,
                        fraction = state.progress.fraction
                    )
                }

                else -> {
                    GalleryResultsView(
                        state = state,
                        onSelectCategory = viewModel::selectCategory,
                        onSelectAll = viewModel::selectAllDuplicates,
                        onClearAll = viewModel::clearAllSelections,
                        onTogglePhoto = viewModel::togglePhotoSelection,
                        onToggleGroup = viewModel::toggleGroupDuplicates,
                        onInspectPhoto = viewModel::openInspector,
                        onDismissBanner = viewModel::dismissTrashBanner,
                        onRescan = viewModel::startScan
                    )
                }
            }
        }

        // Yapışkan alt çöp kutusu aksiyon çubuğu
        AnimatedVisibility(
            visible = state.hasPermission && !state.isScanning && state.selectedCount > 0,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            StickyTrashBar(
                selectedCount = state.selectedCount,
                selectedBytes = state.selectedBytes,
                onTrashClick = { viewModel.setConfirmSheetVisible(true) }
            )
        }

        // Tam ekran fotoğraf inceleme penceresi
        state.inspectedItem?.let { (groupId, photo) ->
            val group = state.groups.find { it.id == groupId }
            if (group != null) {
                PhotoInspectorDialog(
                    group = group,
                    photo = photo,
                    onDismiss = viewModel::closeInspector,
                    onToggleDelete = { viewModel.togglePhotoSelection(groupId, photo.id) },
                    onPromoteOriginal = { viewModel.promoteToOriginal(groupId, photo.id) }
                )
            }
        }

        // Silme / Çöp Kutusu Onay Alt Penceresi
        if (state.showConfirmSheet && state.selectedCount > 0) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { viewModel.setConfirmSheetVisible(false) },
                sheetState = sheetState,
                containerColor = GlassCardElevated,
                contentColor = TextPrimary
            ) {
                TrashConfirmationSheetContent(
                    selectedCount = state.selectedCount,
                    selectedBytes = state.selectedBytes,
                    onCancel = { viewModel.setConfirmSheetVisible(false) },
                    onConfirm = {
                        viewModel.setConfirmSheetVisible(false)
                        val sender = viewModel.buildTrashIntentSender()
                        if (sender != null) {
                            trashLauncher.launch(IntentSenderRequest.Builder(sender).build())
                        } else {
                            viewModel.performLegacyDelete()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TopLuxuryHeader(
    isScanning: Boolean,
    hasPermission: Boolean,
    onRescan: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(ChampagneGold, Color(0xFFB8893A))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = OledBlack,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "TemizGaleri",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp
                )
                Text(
                    text = "Birebir Kopya Avcısı",
                    color = ChampagneGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (hasPermission) {
            Surface(
                onClick = { if (!isScanning) onRescan() },
                shape = CircleShape,
                color = GlassCard,
                border = BorderStroke(1.dp, GlassBorderStrong)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Yeniden Tara",
                        tint = ChampagneGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isScanning) "Taranıyor" else "Tara",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionOnboardingView(onGrantClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = GlassCard,
            border = BorderStroke(1.dp, GlassBorderStrong),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(ChampagneGoldDim)
                        .border(1.dp, ChampagneGold.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Aynı Fotoğrafları Güvenle Temizle",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Kamera, WhatsApp, İndirilenler ve Ekran Görüntüleri klasörlerindeki birebir kopya dosyaları bulup onayına sunar.",
                    color = TextSecondary,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                PrivacyBulletRow(
                    icon = Icons.Rounded.Shield,
                    color = EmeraldSafe,
                    text = "%100 çevrimdışı SHA-256 doğrulaması"
                )
                Spacer(modifier = Modifier.height(10.dp))
                PrivacyBulletRow(
                    icon = Icons.Rounded.Verified,
                    color = ChampagneGold,
                    text = "En yüksek çözünürlüklü orijinal otomatik korunur"
                )
                Spacer(modifier = Modifier.height(10.dp))
                PrivacyBulletRow(
                    icon = Icons.Rounded.DeleteOutline,
                    color = CoralDelete,
                    text = "Silmeden önce onay ister ve Çöp Kutusuna taşır"
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onGrantClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = OledBlack
                    )
                ) {
                    Text(
                        text = "Galeriye Erişim İzni Ver",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyBulletRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            color = TextPrimary,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun ScanningLuxuryView(
    phaseTitle: String,
    processed: Int,
    total: Int,
    fraction: Float
) {
    val transition = rememberInfiniteTransition(label = "scanPulse")
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size((110 * pulse).dp)
                .clip(CircleShape)
                .background(ChampagneGoldDim),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(72.dp),
                color = ChampagneGold,
                trackColor = GlassBorderStrong,
                strokeWidth = 4.dp
            )
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = phaseTitle,
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (total > 0) "$processed / $total aday dosya inceleniyor" else "Tüm galeri klasörleri listeleniyor...",
            color = TextSecondary,
            fontSize = 13.sp
        )
        if (total > 0) {
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(6.dp)
                    .clip(CircleShape),
                color = ChampagneGold,
                trackColor = GlassCardElevated
            )
        }
    }
}

@Composable
private fun GalleryResultsView(
    state: MainUiState,
    onSelectCategory: (FolderCategory) -> Unit,
    onSelectAll: () -> Unit,
    onClearAll: () -> Unit,
    onTogglePhoto: (String, Long) -> Unit,
    onToggleGroup: (String) -> Unit,
    onInspectPhoto: (String, PhotoItem) -> Unit,
    onDismissBanner: () -> Unit,
    onRescan: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = if (state.selectedCount > 0) 110.dp else 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Çöp kutusuna taşıma başarı mesajı
        state.lastTrashBanner?.let { banner ->
            item(key = "trash_banner") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = EmeraldSafeDim,
                    border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldSafe,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${banner.count} kopya Çöp Kutusuna taşındı",
                                color = TextPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${formatBytes(banner.freedBytes)} alan açıldı • 30 gün geri alınabilir",
                                color = EmeraldSafe,
                                fontSize = 11.5.sp
                            )
                        }
                        IconButton(onClick = onDismissBanner, modifier = Modifier.size(28.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Kapat",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hata mesajı
        state.errorMessage?.let { err ->
            item(key = "error_banner") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CoralDeleteDim,
                    border = BorderStroke(1.dp, CoralDelete.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = err,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // Hero Özet Kartı
        item(key = "hero_summary") {
            HeroSummaryCard(
                totalScanned = state.totalPhotosScanned,
                groupCount = state.groups.size,
                duplicateCount = state.totalDuplicatePhotos,
                totalReclaimableBytes = state.totalReclaimableBytes,
                selectedCount = state.selectedCount,
                onSelectAll = onSelectAll,
                onClearAll = onClearAll
            )
        }

        // Klasör Filtreleri
        if (state.groups.isNotEmpty()) {
            item(key = "folder_filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FolderCategory.entries.forEach { cat ->
                        val active = state.selectedCategory == cat
                        Surface(
                            onClick = { onSelectCategory(cat) },
                            shape = CircleShape,
                            color = if (active) ChampagneGoldDim else GlassCard,
                            border = BorderStroke(
                                1.dp,
                                if (active) ChampagneGold.copy(alpha = 0.7f) else GlassBorder
                            )
                        ) {
                            Text(
                                text = cat.label,
                                color = if (active) ChampagneGold else TextSecondary,
                                fontSize = 12.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Boş durum veya Grup Kartları
        if (state.visibleGroups.isEmpty()) {
            item(key = "empty_state") {
                EmptyCleanStateCard(
                    hasAnyGroups = state.groups.isNotEmpty(),
                    totalScanned = state.totalPhotosScanned,
                    onResetFilter = { onSelectCategory(FolderCategory.ALL) },
                    onRescan = onRescan
                )
            }
        } else {
            items(state.visibleGroups, key = { it.id }) { group ->
                DuplicateGroupCard(
                    group = group,
                    onTogglePhoto = { photoId -> onTogglePhoto(group.id, photoId) },
                    onToggleGroup = { onToggleGroup(group.id) },
                    onInspectPhoto = { photo -> onInspectPhoto(group.id, photo) }
                )
            }
        }
    }
}

@Composable
private fun HeroSummaryCard(
    totalScanned: Int,
    groupCount: Int,
    duplicateCount: Int,
    totalReclaimableBytes: Long,
    selectedCount: Int,
    onSelectAll: () -> Unit,
    onClearAll: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = GlassCard,
        border = BorderStroke(1.dp, GlassBorderStrong),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0x1EE6C27A),
                            Color(0x0A34D399),
                            Color.Transparent
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "KAZANILABİLİR ALAN",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatBytes(totalReclaimableBytes),
                            color = ChampagneGold,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = OledSurface,
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Text(
                            text = "$totalScanned foto tarandı",
                            color = TextSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (groupCount > 0) {
                            "$groupCount grup • $duplicateCount birebir kopya"
                        } else {
                            "Birebir kopya fotoğraf bulunamadı"
                        },
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )

                    if (groupCount > 0) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = if (selectedCount > 0) onClearAll else onSelectAll,
                                shape = CircleShape,
                                color = GlassCardElevated,
                                border = BorderStroke(1.dp, GlassBorderStrong)
                            ) {
                                Text(
                                    text = if (selectedCount > 0) "Seçimi Temizle" else "Kopyaları Seç",
                                    color = ChampagneGold,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCleanStateCard(
    hasAnyGroups: Boolean,
    totalScanned: Int,
    onResetFilter: () -> Unit,
    onRescan: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = GlassCard,
        border = BorderStroke(1.dp, GlassBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(EmeraldSafeDim),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = EmeraldSafe,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (hasAnyGroups) "Bu klasörde kopya yok" else "Galeriniz Tertemiz",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (hasAnyGroups) {
                    "Seçili klasör filtresi için kopya grup bulunamadı."
                } else {
                    "$totalScanned fotoğraf SHA-256 ile kontrol edildi, birebir kopya dosya bulunmadı."
                },
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = if (hasAnyGroups) onResetFilter else onRescan,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold)
            ) {
                Text(if (hasAnyGroups) "Tüm Klasörleri Göster" else "Tekrar Tara")
            }
        }
    }
}

@Composable
private fun DuplicateGroupCard(
    group: DuplicateGroup,
    onTogglePhoto: (Long) -> Unit,
    onToggleGroup: () -> Unit,
    onInspectPhoto: (PhotoItem) -> Unit
) {
    val sample = group.items.first()
    val hasSelected = group.selectedForDeleteIds.isNotEmpty()

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = GlassCard,
        border = BorderStroke(1.dp, GlassBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${group.items.size} Birebir Kopya",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = OledSurface,
                            border = BorderStroke(1.dp, GlassBorder)
                        ) {
                            Text(
                                text = sample.resolutionText,
                                color = TextSecondary,
                                fontSize = 10.5.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (group.reclaimableBytes > 0) {
                            "${formatBytes(group.reclaimableBytes)} silinmeye seçili"
                        } else {
                            "Bu gruptaki tüm fotoğraflar korunuyor"
                        },
                        color = if (group.reclaimableBytes > 0) CoralDelete else EmeraldSafe,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                TextButton(
                    onClick = onToggleGroup,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (hasSelected) "Tümünü Koru" else "Kopyaları Seç",
                        color = ChampagneGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(group.items, key = { it.id }) { item ->
                    val isOriginal = item.id == group.keptPhotoId
                    val isSelectedForDelete = item.id in group.selectedForDeleteIds
                    DuplicatePhotoTile(
                        item = item,
                        isOriginal = isOriginal,
                        isSelectedForDelete = isSelectedForDelete,
                        onToggle = { onTogglePhoto(item.id) },
                        onInspect = { onInspectPhoto(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DuplicatePhotoTile(
    item: PhotoItem,
    isOriginal: Boolean,
    isSelectedForDelete: Boolean,
    onToggle: () -> Unit,
    onInspect: () -> Unit
) {
    val context = LocalContext.current
    var bitmap by remember(item.id) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(item.id) {
        bitmap = PhotoBitmapCache.getThumbnail(context, item.id, item.uri)
    }

    val borderColor = when {
        isSelectedForDelete -> CoralDelete
        isOriginal -> EmeraldSafe.copy(alpha = 0.8f)
        else -> GlassBorderStrong
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = OledSurface,
        border = BorderStroke(if (isSelectedForDelete || isOriginal) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .width(148.dp)
            .clickable { onToggle() }
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(0xFF0B0D12))
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap!!.asImageBitmap(),
                        contentDescription = item.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = TextMuted
                        )
                    }
                }

                // Hafif karartma katmanı (silinecekler için)
                if (isSelectedForDelete) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x38FB7185))
                    )
                }

                // Üst rozet + seçim ikonu
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xCC050507)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Folder,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = item.folderCategory.label,
                                color = TextPrimary,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    Icon(
                        imageVector = if (isSelectedForDelete) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.RadioButtonUnchecked
                        },
                        contentDescription = null,
                        tint = if (isSelectedForDelete) CoralDelete else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0x88050507))
                    )
                }

                // Alt rozet + büyütme butonu
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusBg = when {
                        isSelectedForDelete -> CoralDelete
                        isOriginal -> EmeraldSafe
                        else -> Color(0xCC1E293B)
                    }
                    val statusText = when {
                        isSelectedForDelete -> "SİLİNECEK"
                        isOriginal -> "ORİJİNAL"
                        else -> "KORUNACAK"
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = statusBg
                    ) {
                        Text(
                            text = statusText,
                            color = if (isSelectedForDelete || isOriginal) OledBlack else TextPrimary,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(0xBB050507))
                            .clickable { onInspect() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomIn,
                            contentDescription = "Büyüt",
                            tint = TextPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp)) {
                Text(
                    text = item.displayName,
                    color = TextPrimary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatBytes(item.sizeBytes),
                        color = TextSecondary,
                        fontSize = 10.5.sp
                    )
                    Text(
                        text = formatShortDate(item.dateTakenMs),
                        color = TextMuted,
                        fontSize = 10.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StickyTrashBar(
    selectedCount: Int,
    selectedBytes: Long,
    onTrashClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = GlassCardElevated,
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
        shadowElevation = 14.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$selectedCount fotoğraf seçili",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${formatBytes(selectedBytes)} alan açılacak",
                    color = ChampagneGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = onTrashClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralDelete,
                    contentColor = OledBlack
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 11.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Çöp Kutusuna Taşı",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun TrashConfirmationSheetContent(
    selectedCount: Int,
    selectedBytes: Long,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(CoralDeleteDim),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteSweep,
                contentDescription = null,
                tint = CoralDelete,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "$selectedCount Kopya Çöp Kutusuna Taşınsın mı?",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${formatBytes(selectedBytes)} depolama alanı boşaltılacak. Fotoğraflar cihazınızın Çöp Kutusu'nda 30 gün saklanır ve istediğiniz zaman geri yüklenebilir.",
            color = TextSecondary,
            fontSize = 13.5.sp,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
        )
        Spacer(modifier = Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GlassBorderStrong),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
            ) {
                Text("Vazgeç", fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .weight(1.3f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralDelete,
                    contentColor = OledBlack
                )
            ) {
                Text("Onayla ve Taşı", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PhotoInspectorDialog(
    group: DuplicateGroup,
    photo: PhotoItem,
    onDismiss: () -> Unit,
    onToggleDelete: () -> Unit,
    onPromoteOriginal: () -> Unit
) {
    val context = LocalContext.current
    var preview by remember(photo.id) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(photo.id) {
        preview = PhotoBitmapCache.getPreviewBitmap(context, photo.uri)
    }

    val isOriginal = photo.id == group.keptPhotoId
    val isMarkedDelete = photo.id in group.selectedForDeleteIds

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OledBlack)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = photo.displayName,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Kapat",
                            tint = TextPrimary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (preview != null) {
                        Image(
                            bitmap = preview!!.asImageBitmap(),
                            contentDescription = photo.displayName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                        )
                    } else {
                        CircularProgressIndicator(color = ChampagneGold)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = GlassCard,
                    border = BorderStroke(1.dp, GlassBorderStrong),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Klasör: ${photo.bucketName} (${photo.folderCategory.label})",
                            color = ChampagneGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${photo.resolutionText} • ${formatBytes(photo.sizeBytes)} • ${formatFullDate(photo.dateTakenMs)}",
                            color = TextSecondary,
                            fontSize = 12.5.sp
                        )
                        if (photo.sha256.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "SHA-256: ${photo.sha256.take(16)}…",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!isOriginal) {
                                OutlinedButton(
                                    onClick = onPromoteOriginal,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.7f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldSafe)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Orijinal Yap", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Button(
                                onClick = onToggleDelete,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isMarkedDelete) EmeraldSafe else CoralDelete,
                                    contentColor = OledBlack
                                )
                            ) {
                                Text(
                                    text = if (isMarkedDelete) "Bunu Koru" else "Silinecek İşaretle",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun hasGalleryPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val full = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_MEDIA_IMAGES
        ) == PackageManager.PERMISSION_GRANTED
        val partial = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            ) == PackageManager.PERMISSION_GRANTED
        } else false
        full || partial
    } else {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
    }
}

private fun formatShortDate(ms: Long): String {
    if (ms <= 0L) return "—"
    return SimpleDateFormat("dd.MM.yy", Locale.forLanguageTag("tr-TR")).format(Date(ms))
}

private fun formatFullDate(ms: Long): String {
    if (ms <= 0L) return "Tarih bilinmiyor"
    return SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("tr-TR")).format(Date(ms))
}
