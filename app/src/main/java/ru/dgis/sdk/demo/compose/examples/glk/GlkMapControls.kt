package ru.dgis.sdk.demo.compose.examples.glk

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.dgis.sdk.compose.map.controls.compass.CompassComposable
import ru.dgis.sdk.compose.map.controls.compass.DefaultCompassViewModel
import ru.dgis.sdk.compose.map.controls.mylocation.DefaultMyLocationViewModel
import ru.dgis.sdk.compose.map.controls.mylocation.MyLocationComposable
import ru.dgis.sdk.compose.map.controls.zoom.DefaultZoomViewModel
import ru.dgis.sdk.compose.map.controls.zoom.ZoomComposable
import ru.dgis.sdk.map.Map

@Composable
internal fun GlkMapControls(map: Map) {
    val compass = remember(map) { DefaultCompassViewModel(map) }
    val zoom = remember(map) { DefaultZoomViewModel(map) }
    val myLocation = remember(map) { DefaultMyLocationViewModel(map) }

    DisposableEffect(myLocation) {
        onDispose { myLocation.onCleared() }
    }

    Box(Modifier.fillMaxSize().padding(5.dp)) {
        Column(Modifier.align(Alignment.CenterEnd)) {
            ZoomComposable(viewModel = zoom)
        }
        Column(
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompassComposable(viewModel = compass)
            MyLocationComposable(viewModel = myLocation)
        }
    }
}
