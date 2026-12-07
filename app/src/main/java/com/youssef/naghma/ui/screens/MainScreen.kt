package com.youssef.naghma.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import coil3.compose.AsyncImage
import com.youssef.naghma.NaghmaViewModel
import com.youssef.naghma.data.VideoInfo
import com.youssef.naghma.ui.components.GlassCard
import com.youssef.naghma.ui.components.GoldButton
import com.youssef.naghma.ui.components.NadaGhostButton
import com.youssef.naghma.ui.components.NadaSecondaryButton
import com.youssef.naghma.ui.theme.NadaColors
import com.youssef.naghma.ui.theme.NadaFonts
import com.youssef.naghma.util.formatDuration

/**
 * Home screen, nada's home layout (f0uri/nada assets/index.html + styles.css):
 * brand mark + title, lede, glass composer (field with link icon, clear and
 * ghost "لصق" inside the field, terracotta primary button), hint line.
 *
 * The URL field reads the ViewModel through collectAsState(), so pasting a
 * link (or any ViewModel change) recomposes the field and the text appears.
 */
@Composable
fun MainScreen(viewModel: NaghmaViewModel) {
    val urlInput by viewModel.urlInput.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val currentVideo by viewModel.currentVideo.collectAsState()
    val error by viewModel.error.collectAsState()
    val downloadStarted by viewModel.downloadStarted.collectAsState()
    val updateInfo by viewModel.updateInfo.collectAsState()
    val dark = isSystemInDarkTheme()
    val ink = if (dark) NadaColors.InkDark else NadaColors.InkLight
    val muted = if (dark) NadaColors.MutedDark else NadaColors.MutedLight
    val soft = if (dark) NadaColors.SoftDark else NadaColors.SoftLight
    val accent = if (dark) NadaColors.AccentDark else NadaColors.AccentLight
    val accentD = if (dark) NadaColors.AccentDarkDark else NadaColors.AccentDarkLight
    val placeholder = if (dark) NadaColors.PlaceholderDark else NadaColors.PlaceholderLight
    val fieldBg = if (dark) NadaColors.FieldDark else NadaColors.FieldLight

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Update card (OTA): shown when a newer release exists on GitHub
        updateInfo?.let { info ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) { padding ->
                Column(modifier = Modifier.padding(padding)) {
                    Text(
                        text = "يوجد تحديث جديد — نغمة ${info.versionName}",
                        color = accent,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = NadaFonts
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "اضغط تنزيل باش تحمّل النسخة الجديدة وتثبتها.",
                        color = muted,
                        fontSize = 14.sp,
                        fontFamily = NadaFonts
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GoldButton(
                        text = "تنزيل التحديث",
                        icon = Icons.Filled.Download,
                        onClick = viewModel::downloadUpdate,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        NadaGhostButton(
                            text = "لاحقاً",
                            onClick = viewModel::dismissUpdate
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Brand row (nada .topbar + .brand): 52dp mark + eyebrow + title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 18.dp, start = 2.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .shadow(10.dp, RoundedCornerShape(16.dp), spotColor = Color(0x2E8C5A3C))
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (dark) Brush.linearGradient(
                            listOf(Color(0xFFC88468), NadaColors.AccentDark, NadaColors.AccentDarkDark)
                        ) else Brush.linearGradient(
                            listOf(NadaColors.AccentTopLight, NadaColors.AccentLight, NadaColors.AccentDarkLight)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "♪",
                    color = NadaColors.PrimaryTextOnAccent,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = NadaFonts
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "NAGHMA",
                    color = accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = NadaFonts,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "نغمة",
                    color = ink,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = NadaFonts
                )
            }
        }

        // Lede (nada .lede)
        Text(
            text = "الصق رابط فيديو يوتيوب، وننزّل لك صوته بجودة عالية — واحفظه في التنزيلات.",
            color = muted,
            fontSize = 15.5.sp,
            lineHeight = 26.sp,
            fontFamily = NadaFonts,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 2.dp, end = 2.dp, top = 16.dp, bottom = 20.dp)
        )

        // Composer (nada .composer.glass): field + primary button
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp)
        ) { padding ->
            Column(modifier = Modifier.padding(padding)) {
                // Field (nada .field): link icon, input, clear, ghost "لصق"
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(fieldBg)
                ) {
                    BasicTextField(
                        value = urlInput,
                        onValueChange = viewModel::setUrl,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        textStyle = TextStyle(
                            color = ink,
                            fontSize = 14.5.sp,
                            fontFamily = NadaFonts,
                            textDirection = TextDirection.Ltr
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { innerTextField ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Link,
                                    contentDescription = null,
                                    tint = soft,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (urlInput.isEmpty()) {
                                        Text(
                                            text = "https://www.youtube.com/watch?v=…",
                                            color = placeholder,
                                            fontSize = 14.5.sp,
                                            fontFamily = NadaFonts,
                                            maxLines = 1
                                        )
                                    }
                                    innerTextField()
                                }
                                if (urlInput.isNotEmpty()) {
                                    IconButton(
                                        onClick = viewModel::clearInput,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "مسح",
                                            tint = soft,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                NadaGhostButton(
                                    text = "لصق",
                                    onClick = viewModel::pasteFromClipboard
                                )
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Primary button (nada .primary)
                GoldButton(
                    text = "تنزيل الصوت",
                    icon = Icons.Filled.Download,
                    onClick = {
                        if (currentVideo == null) {
                            viewModel.loadVideo()
                        } else {
                            viewModel.startDownload()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = urlInput.isNotBlank() && !loading
                )
            }
        }

        // Hint row (nada .hint-row / .fine)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp, top = 14.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "يُحفظ الصوت في مجلد التنزيلات",
                color = soft,
                fontSize = 12.sp,
                fontFamily = NadaFonts
            )
        }

        // Loading state
        if (loading) {
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    color = accent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "جارٍ تحميل معلومات الفيديو…",
                    color = muted,
                    fontSize = 14.sp,
                    fontFamily = NadaFonts
                )
            }
        }

        // Error message
        if (error.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) { padding ->
                Text(
                    text = error,
                    color = accentD,
                    fontSize = 14.sp,
                    fontFamily = NadaFonts,
                    modifier = Modifier.padding(padding)
                )
            }
        }

        // Result card (nada .card)
        currentVideo?.let { video ->
            Spacer(modifier = Modifier.height(20.dp))
            ResultCard(video = video, onDownload = viewModel::startDownload)
        }

        // Download progress
        if (downloadStarted) {
            Spacer(modifier = Modifier.height(20.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) { padding ->
                Column(modifier = Modifier.padding(padding)) {
                    Text(
                        text = "جارٍ التنزيل…",
                        color = accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = NadaFonts
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { 0.7f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = accent,
                        trackColor = if (dark) Color(0xFF2A241E) else Color(0xFFE7D9C8)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    NadaSecondaryButton(
                        text = "فتح الملف بعد التنزيل",
                        onClick = viewModel::openCurrentVideo
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ResultCard(video: VideoInfo, onDownload: () -> Unit) {
    val dark = isSystemInDarkTheme()
    val ink = if (dark) NadaColors.InkDark else NadaColors.InkLight
    val muted = if (dark) NadaColors.MutedDark else NadaColors.MutedLight
    GlassCard(modifier = Modifier.fillMaxWidth()) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    if (video.thumbnailUrl.isNotEmpty()) {
                        AsyncImage(
                            model = video.thumbnailUrl,
                            contentDescription = "صورة مصغرة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        color = ink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = NadaFonts
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formatDuration(video.durationSeconds),
                        color = muted,
                        fontSize = 14.sp,
                        fontFamily = NadaFonts
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            GoldButton(
                text = "بدء التنزيل",
                icon = Icons.Filled.Download,
                onClick = onDownload,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
