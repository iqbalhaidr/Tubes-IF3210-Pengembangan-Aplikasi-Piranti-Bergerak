package com.github.labpro22.a17.nimons360.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val avatarColors = listOf(
    Color(0xFF1565C0), // biru
    Color(0xFFAD1457), // pink
    Color(0xFF2E7D32), // hijau
    Color(0xFFBF360C), // oranye gelap
    Color(0xFF6A1B9A), // ungu
    Color(0xFF00695C), // teal
    Color(0xFF880E4F), // merah marun
    Color(0xFF283593), // indigo
    Color(0xFF33691E), // hijau tua
    Color(0xFF37474F), // abu-abu biru
)

private fun colorForName(name: String): Color {
    if (name.isEmpty()) return avatarColors[0]
    val hash = name.fold(0) { acc, c -> acc + c.code }
    return avatarColors[hash % avatarColors.size]
}

@Composable
fun MemberAvatar(name: String, size: Dp, modifier: Modifier = Modifier) {
    val color = colorForName(name)
    val initial = name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
            .border(1.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = Color.White,
            fontSize = (size.value * 0.42f).sp,
            fontWeight = FontWeight.Bold
        )
    }
}