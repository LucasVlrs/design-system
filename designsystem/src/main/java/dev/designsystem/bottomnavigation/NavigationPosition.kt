package dev.designsystem.bottomnavigation

import kotlin.math.floor
import kotlin.math.roundToInt

/** Coordinates are measured in destination slots and may extend beyond the list. */
internal object NavigationPosition {
    fun index(position: Float, count: Int): Int {
        if (count == 0) return 0
        return ((position.roundToInt() % count) + count) % count
    }

    fun distance(index: Int, position: Float, count: Int): Float {
        if (count <= 1) return 0f
        val size = count.toFloat()
        val difference = index - position
        return difference - floor(difference / size + 0.5f) * size
    }

    fun nearestPosition(index: Int, position: Float, count: Int): Float =
        position + distance(index, position, count)
}
