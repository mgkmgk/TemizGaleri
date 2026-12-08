package com.example.temizgaleri.ui.welcome

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.temizgaleri.R
import com.example.temizgaleri.ui.theme.ChampagneGold
import com.example.temizgaleri.ui.theme.ChampagneGoldDim
import com.example.temizgaleri.ui.theme.EmeraldSafe
import com.example.temizgaleri.ui.theme.EmeraldSafeDim
import com.example.temizgaleri.ui.theme.GlassBorder
import com.example.temizgaleri.ui.theme.GlassBorderStrong
import com.example.temizgaleri.ui.theme.GlassCard
import com.example.temizgaleri.ui.theme.OledBlack
import com.example.temizgaleri.ui.theme.OledSurface
import com.example.temizgaleri.ui.theme.TextPrimary
import com.example.temizgaleri.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(
    onEnterApp: () -> Unit
) {
    var showHero by remember { mutableStateOf(false) }
    var showCard1 by remember { mutableStateOf(false) }
    var showCard2 by remember { mutableStateOf(false) }
    var showCard3 by remember { mutableStateOf(false) }
    var showCta by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        showHero = true
        delay(180)
        showCard1 = true
        delay(140)
        showCard2 = true
        delay(140)
        showCard3 = true
        delay(160)
        showCta = true
    }

    val infiniteTransition = rememberInfiniteTransition(label = "welcome_ambient")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
    ) {
        // Arka plan lüks OLED ışıltısı
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ChampagneGold.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.18f),
                    radius = size.width * 0.72f * pulse
                ),
                center = Offset(size.width * 0.5f, size.height * 0.18f),
                radius = size.width * 0.72f * pulse
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(EmeraldSafe.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.76f),
                    radius = size.width * 0.55f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.76f),
                radius = size.width * 0.55f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(14.dp))

                // Animasyonlu Hero Amblem
                AnimatedVisibility(
                    visible = showHero,
                    enter = fadeIn(tween(550)) + scaleIn(
                        initialScale = 0.82f,
                        animationSpec = tween(550, easing = FastOutSlowInEasing)
                    )
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(116.dp)
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .scale(pulse)
                            ) {
                                drawCircle(
                                    color = ChampagneGold.copy(alpha = ringAlpha * 0.5f),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(94.dp)
                                    .clip(RoundedCornerShape(26.dp))
                                    .background(OledBlack)
                                    .border(
                                        width = 1.4.dp,
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                ChampagneGold.copy(alpha = 0.85f),
                                                GlassBorder
                                            )
                                        ),
                                        shape = RoundedCornerShape(26.dp)
                                    )
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.app_logo_hero),
                                    contentDescription = "TemizGaleri Simgesi",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Surface(
                            shape = CircleShape,
                            color = ChampagneGoldDim,
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "OLED LÜKS • SHA-256 DOĞRULAMA",
                                color = ChampagneGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.1.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "TemizGaleri",
                            color = TextPrimary,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Galerinizdeki birebir kopya fotoğrafları sıfır hata ile bulun, en kaliteli orijinali koruyup tek dokunuşla yer açın.",
                            color = TextSecondary,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // 3 Aşamalı Tanıtım Kartları
                AnimatedFeatureCard(
                    visible = showCard1,
                    icon = Icons.Rounded.Fingerprint,
                    accent = ChampagneGold,
                    accentDim = ChampagneGoldDim,
                    title = "3 Aşamalı SHA-256 Tarama",
                    description = "Dosya boyutu, baş/son 8 KB kısmi özet ve tam SHA-256 kontrolüyle yalnızca %100 birebir kopyalar listelenir."
                )

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedFeatureCard(
                    visible = showCard2,
                    icon = Icons.Rounded.Verified,
                    accent = EmeraldSafe,
                    accentDim = EmeraldSafeDim,
                    title = "Akıllı Orijinal Koruma",
                    description = "Her grupta en yüksek çözünürlüklü, kamera klasöründeki ve en eski tarihli orijinal otomatik korunur."
                )

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedFeatureCard(
                    visible = showCard3,
                    icon = Icons.Rounded.DeleteSweep,
                    accent = ChampagneGold,
                    accentDim = ChampagneGoldDim,
                    title = "Android Çöp Kutusu Güvencesi",
                    description = "Seçilen kopyalar sistem onay penceresiyle Çöp Kutusu'na taşınır; hiçbir anınız kazara kalıcı olarak silinmez."
                )

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Uygulamaya Giriş Butonu
            AnimatedVisibility(
                visible = showCta,
                enter = fadeIn(tween(450)) + slideInVertically(
                    initialOffsetY = { it / 2 },
                    animationSpec = tween(450, easing = FastOutSlowInEasing)
                )
            ) {
                Button(
                    onClick = onEnterApp,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = OledBlack
                    ),
                    contentPadding = PaddingValues(vertical = 17.dp, horizontal = 24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = "Uygulamaya Giriş",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.2.sp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedFeatureCard(
    visible: Boolean,
    icon: ImageVector,
    accent: Color,
    accentDim: Color,
    title: String,
    description: String
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(420)) + slideInVertically(
            initialOffsetY = { it / 3 },
            animationSpec = tween(420, easing = FastOutSlowInEasing)
        )
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = GlassCard,
            border = BorderStroke(1.dp, GlassBorderStrong),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentDim)
                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = description,
                        color = TextSecondary,
                        fontSize = 12.5.sp,
                        lineHeight = 17.5.sp
                    )
                }
            }
        }
    }
}
