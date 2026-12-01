package com.ventry.mapvision

import org.junit.Test

class SimulationTest {
@Test fun simulationRegression() {
    val simulation = Simulation()
    check(NativeVision.kotlinVisible(Point(.1f,.1f),listOf(Point(.1f,.1f)),.19f))
    check(!NativeVision.kotlinVisible(Point(.8f,.8f),listOf(Point(.1f,.1f)),.19f))
    check(!NativeVision.kotlinVisible(Point(.1f,.1f),emptyList(),.19f))
    var f = simulation.reset()
    check(f.tick == 0 && f.allies.size == 5 && f.enemies.size == 5)
    var observedHidden = false; var observedVisible = false; var observedMemory = false
    repeat(2000) {
        f = simulation.step()
        check((f.allies + f.enemies).all { it.position.x in 0f..1f && it.position.y in 0f..1f && it.health in 0f..1f })
        check(f.lastSeen.values.all { f.tick-it.tick <= Simulation.MEMORY_TICKS })
        check(f.visible.all { it in f.lastSeen })
        observedHidden = observedHidden || f.visible.size < 5
        observedVisible = observedVisible || f.visible.isNotEmpty()
        observedMemory = observedMemory || f.lastSeen.keys.any { it !in f.visible }
    }
    check(observedHidden && observedVisible && observedMemory)
    for (i in 0..5) f = simulation.toggleWard(Point(i*.15f,.5f))
    check(f.wards.size == 5)
    check(simulation.toggleWard(Point(0f,.5f)).wards.size == 4)
    check(simulation.reset().wards.isEmpty())
    println("PASS: visibility, 2000 ticks, movement, health, last-known positions, ward limits, reset")
}

}
