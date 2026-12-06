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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontFamily
import coil3.compose.AsyncImage
import com.youssef.naghma.NaghmaViewModel
import com.youssef.naghma.data.VideoInfo
import com.youssef.naghma.ui.components.GlassCard
import com.youssef.naghma.ui.components.GoldButton
import com.youssef.naghma.util.formatDuration

@Composable
fun MainScreen(viewModel: NaghmaViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Logo / app name
        Text(
            text = "نغمة",
            color = Color(0xFFE9BE5A),
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Default
        )
        Text(
            text = "منقّل صوت اليوتيوب",
            color = Color(0xFFB0B8C4),
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Link input card
        GlassCard(modifier = Modifier.fillMaxWidth()) { padding ->
            Column(modifier = Modifier.padding(padding)) {
                Text(
                    text = "رابط الفيديو",
                    color = Color(0xFFE6E6E6),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = viewModel.urlInput.value,
                    onValueChange = viewModel::setUrl,
                    placeholder = {
                        Text(
                            text = "أدخل رابط فيديو يوتيوب",
                            color = Color(0xFF6B7785)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE9BE5A),
                        unfocusedBorderColor = Color(0x44FFFFFF),
                        focusedTextColor = Color(0xFFE6E6E6),
                        unfocusedTextColor = Color(0xFFE6E6E6),
                        cursorColor = Color(0xFFE9BE5A)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = viewModel::pasteFromClipboard) {
                        Icon(
                            imageVector = Icons.Filled.ContentPaste,
                            contentDescription = "نسخ",
                            tint = Color(0xFFE9BE5A)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "لصق الرابط",
                            color = Color(0xFFE9BE5A),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Download button
        GoldButton(
            text = "تنزيل الصوت",
            onClick = {
                if (viewModel.currentVideo.value == null) {
                    viewModel.loadVideo()
                } else {
                    viewModel.startDownload()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = viewModel.urlInput.value.isNotBlank() && !viewModel.loading.value
        )

        // Loading state
        if (viewModel.loading.value) {
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    color = Color(0xFFE9BE5A),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "جارٍ تحميل معلومات الفيديو…",
                    color = Color(0xFFB0B8C4),
                    fontSize = 14.sp
                )
            }
        }

        // Error message
        if (viewModel.error.value.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) { padding ->
                Text(
                    text = viewModel.error.value,
                    color = Color(0xFFFF6B6B),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(padding)
                )
            }
        }

        // Result card
        viewModel.currentVideo.value?.let { video ->
            Spacer(modifier = Modifier.height(20.dp))
            ResultCard(video = video, onDownload = viewModel::startDownload)
        }

        // Download progress
        if (viewModel.downloadStarted.value) {
            Spacer(modifier = Modifier.height(20.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) { padding ->
                Column(modifier = Modifier.padding(padding)) {
                    Text(
                        text = "جارٍ التنزيل…",
                        color = Color(0xFFE9BE5A),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { 0.7f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFFE9BE5A),
                        trackColor = Color(0xFF1F2630)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = viewModel::openCurrentVideo) {
                        Text(
                            text = "فتح الملف بعد التنزيل",
                            color = Color(0xFFE9BE5A),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // How it works — fills the home screen when nothing is loaded yet
        if (viewModel.currentVideo.value == null && !viewModel.loading.value && viewModel.error.value.isEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) { padding ->
                Column(modifier = Modifier.padding(padding)) {
                    Text(
                        text = "كيف تستعمل التطبيق؟",
                        color = Color(0xFFE9BE5A),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HowStep(number = "1", text = "انسخ رابط الفيديو من يوتيوب")
                    Spacer(modifier = Modifier.height(8.dp))
                    HowStep(number = "2", text = "الصقه هنا بزر «لصق الرابط»")
                    Spacer(modifier = Modifier.height(8.dp))
                    HowStep(number = "3", text = "اضغط «تنزيل الصوت» واحفظه في التنزيلات")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ResultCard(video: VideoInfo, onDownload: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) { padding ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding),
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
                    color = Color(0xFFE6E6E6),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatDuration(video.durationSeconds),
                    color = Color(0xFFB0B8C4),
                    fontSize = 13.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        GoldButton(
            text = "بدء التنزيل",
            onClick = onDownload,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HowStep(number: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFFE9BE5A), Color(0xFFC9962E)))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                color = Color(0xFF2A1D05),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            color = Color(0xFFE6E6E6),
            fontSize = 14.sp
        )
    }
}
