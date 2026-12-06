package com.youssef.naghma.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youssef.naghma.NaghmaViewModel
import com.youssef.naghma.data.HistoryItem
import com.youssef.naghma.ui.components.GlassCard
import com.youssef.naghma.ui.theme.NadaColors
import com.youssef.naghma.ui.theme.NadaFonts
import com.youssef.naghma.util.formatDate
import com.youssef.naghma.util.formatSize

/**
 * History screen, nada's library page (.page-head: eyebrow + 34sp title,
 * .card rows). The list reads the ViewModel through collectAsState(), so
 * new downloads appear without reopening the tab.
 */
@Composable
fun HistoryScreen(viewModel: NaghmaViewModel) {
    val history by viewModel.history.collectAsState()
    val dark = isSystemInDarkTheme()
    val ink = if (dark) NadaColors.InkDark else NadaColors.InkLight
    val muted = if (dark) NadaColors.MutedDark else NadaColors.MutedLight
    val soft = if (dark) NadaColors.SoftDark else NadaColors.SoftLight
    val accent = if (dark) NadaColors.AccentDark else NadaColors.AccentLight

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Page head (nada .page-head)
        Column(
            modifier = Modifier.padding(start = 2.dp, end = 2.dp, top = 10.dp, bottom = 18.dp)
        ) {
            Text(
                text = "ما حفظته هنا",
                color = accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = NadaFonts,
                letterSpacing = 2.sp
            )
            Text(
                text = "السجل",
                color = ink,
                fontSize = 34.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = NadaFonts,
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                text = "الملفات التي تم تنزيلها على هذا الجهاز",
                color = muted,
                fontSize = 13.sp,
                fontFamily = NadaFonts,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "لا توجد تنزيلات حتى الآن",
                    color = soft,
                    fontSize = 15.sp,
                    fontFamily = NadaFonts,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(history, key = { it.id }) { item ->
                    HistoryRow(
                        item = item,
                        onOpen = { viewModel.openDownloaded(item) },
                        onDelete = { viewModel.deleteHistory(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(
    item: HistoryItem,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val dark = isSystemInDarkTheme()
    val ink = if (dark) NadaColors.InkDark else NadaColors.InkLight
    val muted = if (dark) NadaColors.MutedDark else NadaColors.MutedLight
    val accent = if (dark) NadaColors.AccentDark else NadaColors.AccentLight
    val soft = if (dark) NadaColors.SoftDark else NadaColors.SoftLight
    GlassCard(modifier = Modifier.fillMaxWidth()) { padding ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    color = ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = NadaFonts
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatDate(item.dateMillis) +
                        if (item.sizeBytes > 0) " · " + formatSize(item.sizeBytes) else "",
                    color = muted,
                    fontSize = 14.sp,
                    fontFamily = NadaFonts
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onOpen) {
                Icon(
                    imageVector = Icons.Filled.FileOpen,
                    contentDescription = "فتح",
                    tint = accent
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "حذف",
                    tint = soft
                )
            }
        }
    }
}
