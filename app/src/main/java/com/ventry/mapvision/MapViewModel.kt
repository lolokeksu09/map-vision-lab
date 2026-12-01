package com.ventry.mapvision

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MapState(val frame: Frame, val fullView: Boolean = false, val running: Boolean = true)
class MapViewModel : ViewModel() {
    private val simulation = Simulation()
    private val mutable = MutableStateFlow(MapState(simulation.frame()))
    val state = mutable.asStateFlow()
    init { viewModelScope.launch { while (true) { delay(100); if (mutable.value.running) mutable.value = mutable.value.copy(frame = simulation.step()) } } }
    fun toggleVision() { mutable.value = mutable.value.copy(fullView = !mutable.value.fullView) }
    fun toggleRun() { mutable.value = mutable.value.copy(running = !mutable.value.running) }
    fun reset() { mutable.value = MapState(simulation.reset(), running = false) }
    fun ward(point: Point) { mutable.value = mutable.value.copy(frame = simulation.toggleWard(point)) }
}
