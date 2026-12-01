package com.ventry.mapvision

import kotlin.math.*

data class Point(val x: Float, val y: Float)
data class UnitMarker(val id: String, val ally: Boolean, val position: Point, val health: Float, val heading: Float)
data class Sighting(val marker: UnitMarker, val tick: Int)
data class Frame(val tick: Int, val allies: List<UnitMarker>, val enemies: List<UnitMarker>, val visible: Set<String>, val lastSeen: Map<String, Sighting>, val wards: List<Point>)

object NativeVision {
    val available = runCatching { System.loadLibrary("mapvision"); true }.getOrDefault(false)
    private external fun isVisibleNative(x: Float, y: Float, sources: FloatArray, radius: Float): Boolean
    fun kotlinVisible(point: Point, sources: List<Point>, radius: Float): Boolean = sources.any {
        val dx = it.x - point.x; val dy = it.y - point.y; dx * dx + dy * dy <= radius * radius
    }
    fun visible(point: Point, sources: List<Point>, radius: Float): Boolean = if (available) {
        isVisibleNative(point.x, point.y, sources.flatMap { listOf(it.x, it.y) }.toFloatArray(), radius)
    } else kotlinVisible(point, sources, radius)
}

class Simulation {
    companion object { const val RADIUS = 0.19f; const val MEMORY_TICKS = 50 }
    private var tick = 0
    private val lastSeen = mutableMapOf<String, Sighting>()
    private val wards = mutableListOf<Point>()
    fun reset(): Frame { tick = 0; lastSeen.clear(); wards.clear(); return frame() }
    fun step(): Frame { tick++; return frame() }
    fun toggleWard(p: Point): Frame {
        val index = wards.indexOfFirst { hypot(it.x - p.x, it.y - p.y) < .045f }
        if (index >= 0) wards.removeAt(index) else if (wards.size < 5) wards.add(Point(p.x.coerceIn(0f,1f),p.y.coerceIn(0f,1f)))
        return frame()
    }
    fun frame(): Frame {
        val t = tick * .055f
        fun position(i: Int, ally: Boolean, time: Float): Point {
            val phase = i * 1.26f + if (ally) 0f else 2.3f
            return Point((.5f + .38f * sin(time * (0.65f + i*.12f) + phase)).coerceIn(.03f,.97f), (.5f + .38f * cos(time*.73f + phase*1.7f)).coerceIn(.03f,.97f))
        }
        fun marker(i: Int, ally: Boolean): UnitMarker {
            val p = position(i, ally, t); val next = position(i, ally, t + .01f)
            return UnitMarker((if (ally) "A" else "E") + (i+1), ally, p, (.65f + .35f * sin(t*.6f+i)).coerceIn(0f,1f), atan2(next.y-p.y,next.x-p.x))
        }
        val allies = (0..4).map { marker(it,true) }; val enemies = (0..4).map { marker(it,false) }
        val sources = allies.map { it.position } + wards
        val visible = enemies.filter { NativeVision.visible(it.position,sources,RADIUS) }.map { it.id }.toSet()
        enemies.filter { it.id in visible }.forEach { lastSeen[it.id] = Sighting(it,tick) }
        lastSeen.entries.removeAll { tick - it.value.tick > MEMORY_TICKS }
        return Frame(tick,allies,enemies,visible,lastSeen.toMap(),wards.toList())
    }
}
