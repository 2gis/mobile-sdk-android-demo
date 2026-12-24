package ru.dgis.sdk.demo.compose.examples.glk

import android.util.Log
import android.view.Gravity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import ru.dgis.sdk.Context
import ru.dgis.sdk.compose.map.MapComposable
import ru.dgis.sdk.coordinates.Bearing
import ru.dgis.sdk.coordinates.GeoPoint
import ru.dgis.sdk.coordinates.withElevation
import ru.dgis.sdk.demo.R
import ru.dgis.sdk.demo.compose.ComposeExampleMapOptions
import ru.dgis.sdk.demo.compose.ReadyMapControllerViewModel
import ru.dgis.sdk.geometry.PolylineGeometry
import ru.dgis.sdk.map.CameraPosition
import ru.dgis.sdk.map.Map
import ru.dgis.sdk.map.MapObjectManager
import ru.dgis.sdk.map.Marker
import ru.dgis.sdk.map.MarkerOptions
import ru.dgis.sdk.map.MyLocationMapObjectSource
import ru.dgis.sdk.map.Padding
import ru.dgis.sdk.map.RouteEditorSource
import ru.dgis.sdk.map.Zoom
import ru.dgis.sdk.map.calcPosition
import ru.dgis.sdk.map.imageFromResource
import ru.dgis.sdk.routing.PedestrianRouteSearchOptions
import ru.dgis.sdk.routing.RouteEditor
import ru.dgis.sdk.routing.RouteEditorRouteParams
import ru.dgis.sdk.routing.RouteSearchOptions
import ru.dgis.sdk.routing.RouteSearchPoint

@Composable
fun GlkScreen(
    mapViewModel: ReadyMapControllerViewModel,
    sdkContext: Context,
    mapOptions: ComposeExampleMapOptions
) {
    val map = mapViewModel.map
    var start by remember(map) {
        mutableStateOf<RouteSearchPoint?>(RouteSearchPoint(GeoPoint(51.7905679, 85.8311176)))
    }
    var finish by remember(map) {
        mutableStateOf<RouteSearchPoint?>(RouteSearchPoint(GeoPoint(51.8165478, 85.8078146)))
    }

    Box(Modifier.fillMaxSize()) {
        MapComposable(
            viewModel = mapViewModel,
            renderOptions = mapOptions.renderOptions,
            copyrightOptions = mapOptions.copyrightOptions.copy(
                gravity = Gravity.BOTTOM or Gravity.START
            )
        )
        GlkMapControls(map)
        GlkRoutePointsMenu(
            controller = mapViewModel.mapController,
            onStart = { start = it },
            onFinish = { finish = it },
            onClear = {
                start = null
                finish = null
            }
        )
    }

    DisposableEffect(map, sdkContext) {
        val locationSource = MyLocationMapObjectSource(sdkContext)
        map.addSource(locationSource)

        map.camera.position = CameraPosition(
            point = GeoPoint(51.80356, 85.81947),
            zoom = Zoom(13f),
            bearing = Bearing(330.0)
        )
        onDispose {
            map.removeSource(locationSource)
            locationSource.close()
        }
    }

    GlkRoute(map, sdkContext, start, finish)
}

@Composable
private fun GlkRoute(
    map: Map,
    sdkContext: Context,
    start: RouteSearchPoint?,
    finish: RouteSearchPoint?
) {
    val margin = with(LocalDensity.current) { 56.dp.roundToPx() }
    val markerManager = remember(map) { MapObjectManager(map) }
    DisposableEffect(markerManager) {
        onDispose { markerManager.close() }
    }

    var hasRoute by remember(map, start, finish) { mutableStateOf(false) }
    if (!hasRoute) {
        start?.let { GlkPointMarker(markerManager, sdkContext, it, R.drawable.ic_start) }
        finish?.let { GlkPointMarker(markerManager, sdkContext, it, R.drawable.ic_finish) }
    }
    if (start == null || finish == null) return

    DisposableEffect(map, sdkContext, start, finish, margin) {
        val editor = RouteEditor(sdkContext)
        val routeSource = RouteEditorSource(sdkContext, editor)
        routeSource.setShowOnlyActiveRoute(true)
        map.addSource(routeSource)
        val search = editor.routesInfoChannel.connect { info ->
            info.error?.let { Log.e("GlkRoute", "Route search failed: $it") }
            hasRoute = info.routes.isNotEmpty()
            val route = info.routes.firstOrNull() ?: return@connect
            routeSource.setRoutesVisible(true)
            val geometry = PolylineGeometry(route.route.geometry.entries.map { it.value })
            val padding = Padding(margin, margin, margin, margin)
            map.camera.position = calcPosition(map.camera, geometry, screenArea = padding)
        }
        editor.setRouteParams(
            RouteEditorRouteParams(
                startPoint = start,
                finishPoint = finish,
                routeSearchOptions = RouteSearchOptions(PedestrianRouteSearchOptions())
            )
        )

        onDispose {
            search.close()
            map.removeSource(routeSource)
            routeSource.close()
            editor.close()
        }
    }
}

@Composable
private fun GlkPointMarker(
    manager: MapObjectManager,
    sdkContext: Context,
    point: RouteSearchPoint,
    icon: Int
) {
    DisposableEffect(manager, sdkContext, point, icon) {
        val marker = Marker(
            MarkerOptions(
                position = point.coordinates.withElevation(),
                icon = imageFromResource(sdkContext, icon)
            )
        )
        manager.addObject(marker)
        onDispose {
            manager.removeObject(marker)
            marker.close()
        }
    }
}
