package com.github.labpro22.a17.nimons360.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.github.labpro22.a17.nimons360.data.websocket.model.MemberPresence
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import androidx.core.graphics.drawable.toDrawable
import kotlinx.serialization.Serializable

@Serializable
data class FavLocation(val name: String, val lat: Double, val lon: Double)

const val INITIAL_ZOOM = 18.5

data class MapCameraState(
    val center: GeoPoint,
    val zoom: Double
)

sealed class ZoomEvent {
    data class In(val id: Long = System.currentTimeMillis()) : ZoomEvent()
    data class Out(val id: Long = System.currentTimeMillis()) : ZoomEvent()
}

@Composable
fun OsmMap(
    modifier: Modifier = Modifier,
    members: List<MemberPresence>,
    focusedMemberId: Int?,
    focusMember: (Int?) -> Unit,
    zoomEvent: ZoomEvent?,
    cameraState: MapCameraState?,
    onCameraChanged: (MapCameraState) -> Unit,
    myUserId: Int,
    orientation: Double,
    favLocations: List<FavLocation>,
    onMapLongClick: (GeoPoint) -> Unit,
    onFavMarkerClick: (FavLocation) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val markersMap = remember { mutableMapOf<Int, Pair<Marker, Marker>>() }
    val favMarkersMap = remember { mutableMapOf<String, Marker>() }
    val currentFocusMember by rememberUpdatedState(focusMember)
    val currentOnFavClick by rememberUpdatedState(onFavMarkerClick)
    var hasInitiallyCentered by remember { mutableStateOf(false) }

    val mapView = remember {
        Configuration.getInstance().load(context, context.getSharedPreferences("osm_pref", 0))
        Configuration.getInstance().userAgentValue = context.packageName

        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setBuiltInZoomControls(false)

            if (cameraState != null) {
                controller.setZoom(cameraState.zoom)
                controller.setCenter(cameraState.center)
            } else {
                controller.setZoom(INITIAL_ZOOM)
            }

            val eventsReceiver = object : MapEventsReceiver {
                override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                    currentFocusMember(null)
                    return true
                }
                override fun longPressHelper(p: GeoPoint?): Boolean {
                    p?.let { onMapLongClick(it) }
                    return true
                }
            }

            overlays.add(MapEventsOverlay(eventsReceiver))
        }
    }

    // Zoom trigger
    LaunchedEffect(zoomEvent) {
        zoomEvent?.let { event ->
            when (event) {
                is ZoomEvent.In -> mapView.controller.zoomIn()
                is ZoomEvent.Out -> mapView.controller.zoomOut()
            }
        }
    }

    // Move to focus area
    val liveFocusedMember = remember(focusedMemberId, members) {
        focusedMemberId?.let { id -> members.find { it.userId == id } }
    }
    LaunchedEffect(liveFocusedMember) {
        liveFocusedMember?.let { target ->
            mapView.controller.animateTo(GeoPoint(target.latitude, target.longitude))
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_DESTROY -> mapView.onDetach()
                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            onCameraChanged(
                MapCameraState(
                    center = mapView.mapCenter as GeoPoint,
                    zoom = mapView.zoomLevelDouble
                )
            )
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            
            markersMap.values.forEach { (p, a) ->
                mapView.overlays.remove(p)
                mapView.overlays.remove(a)
            }
            markersMap.clear()
            mapView.onDetach()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { mapView },
        update = { view ->
            val currentIds = members.map { it.userId }.toSet()

            members.forEach { member ->
                val (pointer, avatar) = markersMap.getOrPut(member.userId) {
                    val p = createPointerMarker(view, context) {
                        currentFocusMember(member.userId)
                    }
                    val a = createAvatarMarker(view, member, context) {
                        currentFocusMember(member.userId)
                    }

                    view.overlays.add(p)
                    view.overlays.add(a)
                    p to a
                }

                val position = GeoPoint(member.latitude, member.longitude)

                pointer.position = position
                avatar.position = position

                if (member.userId != myUserId) {
                    pointer.rotation = -member.rotation.toFloat()
                    avatar.rotation = 0f
                }
            }

            val iterator = markersMap.entries.iterator()
            while (iterator.hasNext()) {
                val entry = iterator.next()
                if (entry.key !in currentIds) {
                    val (p, a) = entry.value
                    view.overlays.remove(p)
                    view.overlays.remove(a)
                    iterator.remove()
                }
            }

            markersMap[myUserId]?.let { (pointer, avatar) ->
                pointer.rotation = -orientation.toFloat()
                avatar.rotation = 0f
            }

            if (!hasInitiallyCentered) {
                val me = members.find { it.userId == myUserId }
                if (me != null) {
                    val initialPoint = GeoPoint(me.latitude, me.longitude)

                    view.controller.setCenter(initialPoint)
                    view.controller.setZoom(INITIAL_ZOOM)

                    hasInitiallyCentered = true
                }
            }

            val favIds = favLocations.map { "${it.lat},${it.lon}" }.toSet()
            favLocations.forEach { fav ->
                val id = "${fav.lat},${fav.lon}"
                if (!favMarkersMap.containsKey(id)) {
                    val marker = createFavMarker(view, fav, context) {
                        currentOnFavClick(fav)
                    }
                    view.overlays.add(marker)
                    favMarkersMap[id] = marker
                } else {
                    val existingMarker = favMarkersMap[id]
                    existingMarker?.setOnMarkerClickListener { _, _ ->
                        currentOnFavClick(fav)
                        true
                    }
                }
            }

            val favIterator = favMarkersMap.entries.iterator()
            while (favIterator.hasNext()) {
                val entry = favIterator.next()
                if (entry.key !in favIds) {
                    view.overlays.remove(entry.value)
                    favIterator.remove()
                }
            }

            view.invalidate()
        }
    )
}

private fun createPointerDrawable(context: Context, sizeDp: Int = 48): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val width = (sizeDp * density).toInt()
    val height = (sizeDp * 1.5f * density).toInt()
    val bitmap = createBitmap(width, height)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val cx = width / 2f
    val radius = width * 0.40f
    val cy = height * 0.70f

    // Triangle
    val path = Path().apply {
        moveTo(cx, height * 0.35f)
        lineTo(cx - radius * 0.45f, cy - radius * 0.8f)
        lineTo(cx + radius * 0.45f, cy - radius * 0.8f)
        close()
    }
    paint.color = "#FFFFFF".toColorInt()
    canvas.drawPath(path, paint)

    // Circle
    canvas.drawCircle(cx, cy, radius, paint)

    return bitmap.toDrawable(context.resources)
}

private fun createAvatarDrawable(context: Context, name: String, size: Int = 96): BitmapDrawable {
    val bitmap = createBitmap(size, size)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Circle background
    paint.color = "#1565C0".toColorInt()
    canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)

    // Initials
    paint.color = android.graphics.Color.WHITE
    paint.textSize = size * 0.4f
    paint.textAlign = Paint.Align.CENTER
    val initials = name.split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
    val textY = size / 2f - (paint.descent() + paint.ascent()) / 2f
    canvas.drawText(initials, size / 2f, textY, paint)

    return bitmap.toDrawable(context.resources)
}

private fun createPointerMarker(view: MapView, context: Context, onClick: () -> Unit): Marker {
    return Marker(view).apply {
        icon = createPointerDrawable(context)
        setAnchor(Marker.ANCHOR_CENTER, 0.7f)
        infoWindow = null
        isFlat = true
        setOnMarkerClickListener { _, _ ->
            onClick()
            true
        }
    }
}

private fun createAvatarMarker(
    view: MapView,
    member: MemberPresence,
    context: Context,
    onClick: () -> Unit
): Marker {
    return Marker(view).apply {
        icon = createAvatarDrawable(context, member.fullName)
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
        infoWindow = null
        isFlat = true
        setOnMarkerClickListener { _, _ ->
            onClick()
            true
        }
    }
}

private fun createFavDrawable(context: Context): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val size = (32 * density).toInt()
    val bitmap = createBitmap(size, size)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    paint.color = "#FFD700".toColorInt()
    canvas.drawCircle(size/2f, size/2f, size/2f, paint)

    paint.color = android.graphics.Color.BLACK
    paint.textSize = size * 0.6f
    paint.textAlign = Paint.Align.CENTER
    canvas.drawText("★", size/2f, size/2f - (paint.descent() + paint.ascent())/2f, paint)

    return bitmap.toDrawable(context.resources)
}

private fun createFavMarker(
    view: MapView,
    fav: FavLocation,
    context: Context,
    onClick: () -> Unit
): Marker {
    return Marker(view).apply {
        icon = createFavDrawable(context)
        position = GeoPoint(fav.lat, fav.lon)
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
        infoWindow = null
        setOnMarkerClickListener { _, _ ->
            onClick()
            true
        }
    }
}