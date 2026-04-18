package com.github.labpro22.a17.nimons360.ui.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.labpro22.a17.nimons360.data.remote.model.Family
import com.github.labpro22.a17.nimons360.data.websocket.model.MemberPresence
import com.github.labpro22.a17.nimons360.ui.components.MemberAvatar
import com.github.labpro22.a17.nimons360.ui.components.OsmMap
import com.github.labpro22.a17.nimons360.ui.components.ToggleButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect


@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    viewModel: MapViewModel
) {
    DisposableEffect(Unit) {
        viewModel.startTracking()
        onDispose { viewModel.stopTracking() }
    }

    Box(
        modifier.fillMaxSize()
    ) {
        val members by viewModel.members.collectAsStateWithLifecycle()
        val focusedMemberId by viewModel.focusedMemberId.collectAsStateWithLifecycle()
        val focusedMember = remember(focusedMemberId, members) {
            focusedMemberId?.let { id -> members.find {it.userId == id }}
        }
        val orientation by viewModel.myRotation.collectAsStateWithLifecycle()
        val families by viewModel.families.collectAsStateWithLifecycle()
        val selectedFamilyId by viewModel.selectedFamilyId.collectAsStateWithLifecycle()
        val myUserId by viewModel.myUserId.collectAsStateWithLifecycle()

//        viewModel.loadFamilies()
        LaunchedEffect(Unit) {
            viewModel.loadFamilies()
        }

        OsmMap(
            members = members,
            focusedMemberId = focusedMemberId,
            focusMember = {userId: Int? -> viewModel.updateFocusedMember(userId)},
            cameraState = viewModel.cameraState,
            onCameraChanged = { viewModel.cameraState = it },
            myUserId = myUserId,
            orientation = orientation
        )
        Column(modifier.padding(0.dp, 30.dp, 0.dp, 0.dp)) {
//            SearchBar(
//                "",
//                {},
//                hint = "Search location or member...",
//                modifier = Modifier.padding(8.dp, 16.dp, 8.dp, 0.dp),
//                backgroundColor = Color(255, 255, 255)
//            )
            FamilyFilter(
                modifier = Modifier.padding(0.dp, 8.dp),
                families = families,
                selectedFamilyId = selectedFamilyId,
                selectFamilyId = viewModel::selectFamily
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.End
        ) {
            Column(
                modifier = Modifier
                    .padding(8.dp, 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FloatingActionButton(
                    onClick = {  },
                    containerColor = Color.White,
                    contentColor = Color.DarkGray,
                    modifier = Modifier.size(40.dp)
                ) {
                    Text("+")
                }

                FloatingActionButton(
                    onClick = {  },
                    containerColor = Color.White,
                    contentColor = Color.DarkGray,
                    modifier = Modifier.size(40.dp)
                ) {
                    Text("-")
                }
            }
            AnimatedVisibility(
                visible = focusedMemberId != null,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(150),
                ) + fadeIn(animationSpec = tween(150)),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(150)
                ) + fadeOut(animationSpec = tween(150))
            ) {
                focusedMember?.let { member ->
                    MemberStatus(memberPresence = member)
                }
            }
        }
    }
}

@Composable
fun FamilyFilter(
    modifier: Modifier = Modifier,
    families: List<Family>,
    selectedFamilyId: Int?,
    selectFamilyId: (Int?) -> Unit
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
    ) {
        item {
            Spacer(Modifier.width(4.dp))    // Align with searchbar
        }
        item {
            ToggleButton(
                "All",
                selectedFamilyId == null,
                modifier = Modifier.padding(4.dp, 0.dp)
            ) { selectFamilyId(null) }
        }
        itemsIndexed(
            families, {_, family -> family.id }
        ) { index, family ->
            ToggleButton(
                family.name,
                selectedFamilyId == family.id,
                modifier = Modifier.padding(4.dp, 0.dp)
            ) { selectFamilyId(family.id) }
        }
    }
}

@Composable
fun MemberStatus(
    modifier: Modifier = Modifier,
    memberPresence: MemberPresence
) {
    val cardColor = CardColors(
        Color(254, 251, 254),
        Color(28, 27, 31),
        Color(254, 251, 254, 102),
        Color(28, 27, 31, 101)
    )
    Card(
        colors = cardColor,
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = modifier.padding(0.dp, 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                MemberAvatar(memberPresence.fullName, 48.dp)

                Column(modifier = Modifier.padding(8.dp, 0.dp)) {
                    Text(memberPresence.fullName)
                    Text(memberPresence.email, color = Color(73, 69, 79))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val icons = arrayOf("\uD83D\uDD0B", "\uD83D\uDCCD", "\uD83C\uDF10")
                val infos = arrayOf(
                    "${memberPresence.batteryLevel}%",
                    "${memberPresence.latitude}, ${memberPresence.longitude}",
                    memberPresence.internetStatus
                )
                val types = arrayOf("Battery", "Location", "Network")

                val infoCardColors = CardColors(
                    Color(246, 245, 248),
                    Color(28, 27, 31),
                    Color(254, 251, 254, 102),
                    Color(28, 27, 31, 101)
                )

                repeat(3) { i ->
                    Card(
                        colors = infoCardColors,
                        modifier = Modifier.weight(1F).fillMaxHeight()
                    ) {
                        Column(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
                            Text(icons[i], style = LocalTextStyle.current.copy(fontSize = 16.sp))
                            when (i) {
                                1 -> {
                                    Text(infos[i], fontSize = 10.sp, lineHeight = 12.sp)
                                }
                                else -> {
                                    Text(infos[i], fontSize = 13.sp, lineHeight = 14.sp)
                                }
                            }
                            if (i==0) {
                                val chargingText = if (memberPresence.isCharging) "Charging" else "On Battery"
                                Text("(${chargingText})", fontSize = 10.sp, lineHeight = 11.sp)
                            }

                            Text(types[i], color = Color(73, 69, 79), fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}