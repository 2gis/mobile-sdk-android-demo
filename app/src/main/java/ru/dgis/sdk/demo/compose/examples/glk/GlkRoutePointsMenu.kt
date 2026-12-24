package ru.dgis.sdk.demo.compose.examples.glk

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.flow.collectLatest
import ru.dgis.sdk.ScreenDistance
import ru.dgis.sdk.ScreenPoint
import ru.dgis.sdk.await
import ru.dgis.sdk.demo.R
import ru.dgis.sdk.demo.compose.extra.asFlow
import ru.dgis.sdk.geometry.point
import ru.dgis.sdk.map.DgisMapObject
import ru.dgis.sdk.map.Map
import ru.dgis.sdk.map.MapController
import ru.dgis.sdk.routing.RouteSearchPoint
import kotlin.math.roundToInt

private data class GlkPointSelection(val offset: IntOffset, val point: RouteSearchPoint)

@Composable
internal fun GlkRoutePointsMenu(
    controller: MapController,
    onStart: (RouteSearchPoint) -> Unit,
    onFinish: (RouteSearchPoint) -> Unit,
    onClear: () -> Unit
) {
    var selection by remember(controller) { mutableStateOf<GlkPointSelection?>(null) }
    LaunchedEffect(controller) {
        controller.gestureRecognizer.longTouch.asFlow().collectLatest { tap ->
            val point = controller.map.routeSearchPointAt(tap) ?: return@collectLatest
            selection = GlkPointSelection(IntOffset(tap.x.roundToInt(), tap.y.roundToInt()), point)
        }
    }

    val selected = selection ?: return
    Box(Modifier.absoluteOffset { selected.offset }) {
        DropdownMenu(expanded = true, onDismissRequest = { selection = null }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.glk_start_point)) },
                onClick = {
                    selection = null
                    onStart(selected.point)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.glk_finish_point)) },
                onClick = {
                    selection = null
                    onFinish(selected.point)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.glk_clear_points)) },
                onClick = {
                    selection = null
                    onClear()
                }
            )
        }
    }
}

private suspend fun Map.routeSearchPointAt(point: ScreenPoint): RouteSearchPoint? {
    val hit = getRenderedObjects(point, ScreenDistance(2f)).await().firstOrNull()
    val obj = hit?.item?.item as? DgisMapObject
    return if (obj != null) {
        RouteSearchPoint(hit.closestMapPoint.point, objectId = obj.id, levelId = hit.item.levelId)
    } else {
        camera.projection.screenToMap(point)?.let { RouteSearchPoint(it) }
    }
}
