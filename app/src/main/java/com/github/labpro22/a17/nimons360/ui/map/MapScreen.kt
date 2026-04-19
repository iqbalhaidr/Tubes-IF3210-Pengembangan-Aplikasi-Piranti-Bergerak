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
import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.SearchBarDefaults
import com.github.labpro22.a17.nimons360.data.remote.HttpProvider
import com.github.labpro22.a17.nimons360.ui.components.FavLocation
import androidx.compose.runtime.mutableStateOf
import org.osmdroid.util.GeoPoint
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.core.content.edit
import com.github.labpro22.a17.nimons360.ui.components.ZoomEvent


@OptIn(ExperimentalMaterial3Api::class)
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
        var zoomTrigger by remember { mutableStateOf<ZoomEvent?>(null)}
        val orientation by viewModel.myRotation.collectAsStateWithLifecycle()
        val families by viewModel.families.collectAsStateWithLifecycle()
        val selectedFamilyId by viewModel.selectedFamilyId.collectAsStateWithLifecycle()
        val session by viewModel.session.collectAsStateWithLifecycle()
        val myUserId = session.id
        val keyboardController = LocalSoftwareKeyboardController.current

        val context = LocalContext.current
        val sharedPrefs = remember { context.getSharedPreferences("fav_prefs", Context.MODE_PRIVATE) }

        var favLocations by remember {
            val jsonStr = sharedPrefs.getString("favs_${myUserId}", "[]") ?: "[]"
            val list = try {
                HttpProvider.json.decodeFromString<List<FavLocation>>(jsonStr)
            } catch(_: Exception) { emptyList() }
            mutableStateOf(list)
        }

        var showFavDialog by remember { mutableStateOf<GeoPoint?>(null) }
        var favNameInput by remember { mutableStateOf("") }
        var selectedFav by remember { mutableStateOf<FavLocation?>(null) }
        var editFavNameInput by remember { mutableStateOf("") }

        LaunchedEffect(Unit) {
            viewModel.loadFamilies()
        }

        OsmMap(
            members = members,
            focusedMemberId = focusedMemberId,
            focusMember = {userId: Int? -> viewModel.updateFocusedMember(userId)},
            zoomEvent = zoomTrigger,
            cameraState = viewModel.cameraState,
            onCameraChanged = { viewModel.cameraState = it },
            myUserId = myUserId,
            orientation = orientation,
            favLocations = favLocations,
            onMapLongClick = { geoPoint ->
                favNameInput = ""
                showFavDialog = geoPoint
            },
            onFavMarkerClick = { fav ->
                selectedFav = fav
                editFavNameInput = fav.name
            }
        )
        Column(modifier
            .padding(0.dp, 30.dp, 0.dp, 0.dp)
            .align(Alignment.TopCenter)) {
            // Search bar
            val onExpandedChange = {status: Boolean ->
                if (!status) keyboardController?.hide() else keyboardController?.show()
                viewModel.onSearchActiveChange(status)
            }
            val colors1 = SearchBarDefaults.colors()
            val colors2 = SearchBarDefaults.inputFieldColors(
                cursorColor = Color(0xFF49454F),
                focusedLeadingIconColor = Color(0xFF49454F),
                focusedTrailingIconColor = Color(0xFF49454F),
                focusedTextColor = Color.Black
            )
            DockedSearchBar(
                inputField = {
                    SearchBarDefaults.InputField(
                        query = viewModel.searchQuery,
                        onQueryChange = { viewModel.onSearchQueryChange(it) },
                        onSearch = { keyboardController?.hide() },
                        expanded = viewModel.isSearchActive,
                        onExpandedChange = onExpandedChange,
                        placeholder = { Text("Search family members...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                                if (viewModel.isSearchActive) {
                                    IconButton(onClick = {
                                        if (viewModel.searchQuery.isNotEmpty()) viewModel.onSearchQueryChange("")
                                        else onExpandedChange(false)
                                    }) {
                                        Icon(Icons.Default.Close, contentDescription = null)
                                    }
                                }
                            },
                        colors = colors2,
                    )
                },
                expanded = viewModel.isSearchActive,
                onExpandedChange = onExpandedChange,
                modifier = Modifier.padding(top = 16.dp, start = 8.dp, end = 8.dp),
                shape = SearchBarDefaults.dockedShape,
                colors = colors1,
                tonalElevation = SearchBarDefaults.TonalElevation,
                shadowElevation = SearchBarDefaults.ShadowElevation,
                content = { MemberSearchDropdown(viewModel = viewModel, keyboardController = keyboardController) },
            )

            // Filter button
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
                    onClick = { zoomTrigger = ZoomEvent.In() },
                    containerColor = Color.White,
                    contentColor = Color.DarkGray,
                    modifier = Modifier.size(40.dp)
                ) {
                    Text("+")
                }

                FloatingActionButton(
                    onClick = { zoomTrigger = ZoomEvent.Out() },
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

        if (showFavDialog != null) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showFavDialog = null },
                containerColor = Color.White,
                title = { Text("Mark Favorite Location") },
                text = {
                    androidx.compose.material3.OutlinedTextField(
                        value = favNameInput,
                        onValueChange = { favNameInput = it },
                        label = { Text("Location Name (e.g., Home)") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    androidx.compose.material3.Button(
                        onClick = {
                            val newFav = FavLocation(
                                name = favNameInput.ifBlank { "Favorite" },
                                lat = showFavDialog!!.latitude,
                                lon = showFavDialog!!.longitude
                            )
                            val newList = favLocations + newFav
                            favLocations = newList

                            sharedPrefs.edit {
                                putString(
                                    "favs_${myUserId}",
                                    HttpProvider.json.encodeToString(newList)
                                )
                            }

                            showFavDialog = null
                        },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1976D2)
                        )
                    ) {
                        Text("Save Marker")
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { showFavDialog = null }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }

        if (selectedFav != null) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { selectedFav = null },
                containerColor = Color.White,
                title = { Text("Location Details") },
                text = {
                    Column {
                        androidx.compose.material3.OutlinedTextField(
                            value = editFavNameInput,
                            onValueChange = { editFavNameInput = it },
                            label = { Text("Location Name") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    androidx.compose.material3.Button(
                        onClick = {
                            val newList = favLocations.map { location ->
                                if (location.lat == selectedFav!!.lat && location.lon == selectedFav!!.lon) {
                                    location.copy(name = editFavNameInput.ifBlank { "Favorite" })
                                } else {
                                    location
                                }
                            }
                            favLocations = newList
                            sharedPrefs.edit {
                                putString(
                                    "favs_${myUserId}",
                                    HttpProvider.json.encodeToString(newList)
                                )
                            }
                            selectedFav = null
                        },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1565C0)
                        )
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.TextButton(
                            onClick = {
                                val newList = favLocations.filterNot { location ->
                                    location.lat == selectedFav!!.lat && location.lon == selectedFav!!.lon
                                }
                                favLocations = newList
                                sharedPrefs.edit {
                                    putString(
                                        "favs_${myUserId}",
                                        HttpProvider.json.encodeToString(newList)
                                    )
                                }
                                selectedFav = null
                            }
                        ) {
                            Text("Delete", color = Color(0xFFD32F2F))
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        androidx.compose.material3.TextButton(onClick = { selectedFav = null }) {
                            Text("Cancel", color = Color.Gray)
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun MemberSearchDropdown(
    modifier: Modifier = Modifier,
    viewModel: MapViewModel,
    keyboardController: SoftwareKeyboardController?
) {
    val results = viewModel.searchResult
    if (results.isNotEmpty()) {
        LazyColumn(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(max = 250.dp)
        ) {
            itemsIndexed(
                items = results,
                key = { _, it -> it.userId }
            ) { _, member ->
                ListItem(
                    headlineContent = { Text(member.fullName) },
                    supportingContent = { Text(member.email) },
                    modifier = Modifier.clickable {
                        viewModel.updateFocusedMember(member.userId)
                        keyboardController?.hide()
                    }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.5.dp,
                    color = Color(0xFF49454F).copy(alpha = 0.2f) // Using your grey!
                )
            }
        }
    }
}

@Composable
private fun FamilyFilter(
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
private fun MemberStatus(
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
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
                        modifier = Modifier
                            .weight(1F)
                            .fillMaxHeight()
                    ) {
                        Column(modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth()) {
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