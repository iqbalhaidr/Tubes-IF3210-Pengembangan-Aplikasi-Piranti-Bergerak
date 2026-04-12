package com.github.labpro22.a17.nimons360.ui.home

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.github.labpro22.a17.nimons360.data.remote.ApiService
import com.github.labpro22.a17.nimons360.data.remote.model.Family
import com.github.labpro22.a17.nimons360.data.remote.model.FamilyMember

// ── Avatar Colors ─────────────────────────────────────────────────
private val avatarColors = listOf(
    Color(0xFF1565C0), // biru
    Color(0xFFAD1457), // pink
    Color(0xFF2E7D32), // hijau
    Color(0xFFF57F17), // amber
    Color(0xFF6A1B9A), // ungu
    Color(0xFF00695C), // teal
    Color(0xFFE65100), // oranye
    Color(0xFF283593), // indigo
    Color(0xFF558B2F), // hijau muda
    Color(0xFF37474F), // abu-abu biru
)

private fun colorForName(name: String): Color {
    if (name.isEmpty()) return avatarColors[0]
    val hash = name.fold(0) { acc, c -> acc + c.code }
    return avatarColors[hash % avatarColors.size]
}

// ── Main Composable ──────────────────────────────────────────────────────────

@Composable
fun HomeScreen(
    token: String,
    apiService: ApiService,
    viewModel: HomeViewModel,
    onNavigateToFamilyDetail: (familyId: Int) -> Unit,
    onSessionExpired: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    // Fetch data
    LaunchedEffect(token) {
        viewModel.loadData(apiService)
    }

    // Listen one-time events from ViewModel
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeEvent.SessionExpired -> onSessionExpired()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF2F4F8))
    ) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            uiState.error != null -> {
                // Error state
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = uiState.error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = { viewModel.loadData(apiService) }) {
                        Text("Coba Lagi")
                    }
                }
            }

            else -> {
                HomeContent(
                    myFamilies = uiState.myFamilies,
                    discoverFamilies = uiState.discoverFamilies,
                    onFamilyClick = onNavigateToFamilyDetail
                )
            }
        }
    }
}

// ── Main Content (scrollable) ────────────────────────────────────────────────

@Composable
private fun HomeContent(
    myFamilies: List<Family>,
    discoverFamilies: List<Family>,
    onFamilyClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp)
    ) {
        // ── MY FAMILIES ──────────────────────────────────────────────────────
        SectionHeader("MY FAMILIES")

        if (myFamilies.isEmpty()) {
            Text(
                text = "Kamu belum bergabung ke family manapun.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF9E9E9E),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        } else {
            // Horizontal scroll
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                myFamilies.forEach { family ->
                    MyFamilyCard(
                        family = family,
                        onClick = { onFamilyClick(family.id) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── DISCOVER FAMILIES ─────────────────────────────────────────────────
        SectionHeader("DISCOVER FAMILIES")

        if (discoverFamilies.isNotEmpty()) {
            // Card form
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    discoverFamilies.forEachIndexed { index, family ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = Color(0xFFF0F0F0),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                        DiscoverFamilyItem(
                            family = family,
                            onJoinClick = { onFamilyClick(family.id) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

// ── Small Components ────────────────────────────────────────────────────────────

/** Section Label */
@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = Color(0xFF757575),
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

/** Family Card on My Families (scroll horizontal) */
@Composable
private fun MyFamilyCard(family: Family, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            AsyncImage(
                model = family.iconUrl,
                contentDescription = family.name,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF5F5F5))
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = family.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = "${family.members.size} members",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF9E9E9E)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Avatar member
            MemberAvatarStack(members = family.members, maxVisible = 3, avatarSize = 26.dp)
        }
    }
}

/** Family Item on Discover Families */
@Composable
private fun DiscoverFamilyItem(family: Family, onJoinClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onJoinClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = family.iconUrl,
            contentDescription = family.name,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFF5F5F5))
        )

        Text(
            text = family.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
            maxLines = 2
        )

        MemberAvatarStack(members = family.members, maxVisible = 3, avatarSize = 26.dp)

        // Join Button
        OutlinedButton(
            onClick = onJoinClick,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF1565C0)),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
            modifier = Modifier.height(32.dp)
        ) {
            Text("Join", color = Color(0xFF1565C0), fontSize = 13.sp)
        }
    }
}

@Composable
private fun MemberAvatarStack(
    members: List<FamilyMember>,
    maxVisible: Int = 3,
    avatarSize: Dp = 28.dp
) {
    if (members.isEmpty()) return

    val visible = members.take(maxVisible)
    val extra = members.size - maxVisible
    val step = avatarSize * 0.65f
    val totalCount = visible.size + if (extra > 0) 1 else 0
    val totalWidth = if (totalCount == 1) avatarSize
                     else avatarSize + step * (totalCount - 1)

    Box(
        modifier = Modifier
            .width(totalWidth)
            .height(avatarSize)
    ) {
        visible.forEachIndexed { i, member ->
            MemberAvatar(
                name = member.fullName,
                size = avatarSize,
                modifier = Modifier.offset(x = step * i)
            )
        }

        if (extra > 0) {
            Box(
                modifier = Modifier
                    .offset(x = step * visible.size)
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(Color(0xFFBDBDBD))
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+$extra",
                    color = Color.White,
                    fontSize = (avatarSize.value * 0.38f).sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Member Avatar
@Composable
private fun MemberAvatar(name: String, size: Dp, modifier: Modifier = Modifier) {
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
