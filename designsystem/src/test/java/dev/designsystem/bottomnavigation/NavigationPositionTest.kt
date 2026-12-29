package dev.designsystem.bottomnavigation

import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationPositionTest {
    @Test fun wrapsIndicesInBothDirections() {
        assertEquals(4, NavigationPosition.index(-1f, 5))
        assertEquals(0, NavigationPosition.index(5f, 5))
        assertEquals(0, NavigationPosition.index(0f, 0))
    }

    @Test fun choosesTheClosestPositionAcrossTheBoundary() {
        assertEquals(-1f, NavigationPosition.nearestPosition(4, 0f, 5), 0.001f)
        assertEquals(5f, NavigationPosition.nearestPosition(0, 4f, 5), 0.001f)
        assertEquals(0.5f, NavigationPosition.distance(1, 0.5f, 5), 0.001f)
    }

    @Test fun singleItemStaysCentered() {
        assertEquals(0f, NavigationPosition.distance(0, 0.4f, 1), 0.001f)
    }
}
