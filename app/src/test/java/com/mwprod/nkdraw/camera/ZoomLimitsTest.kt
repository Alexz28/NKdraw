package com.mwprod.nkdraw.camera

import org.junit.Assert.assertEquals
import org.junit.Test

class ZoomLimitsTest {

    private val limits = ZoomLimits(min = 0.6f, max = 8f)

    @Test
    fun valueInsideRangeIsKept() {
        assertEquals(2f, limits.coerce(2f), 1e-6f)
    }

    @Test
    fun valuesOutsideRangeAreClamped() {
        assertEquals(0.6f, limits.coerce(0.1f), 1e-6f)
        assertEquals(8f, limits.coerce(100f), 1e-6f)
    }

    @Test
    fun invalidValuesFallBackToMinimum() {
        assertEquals(0.6f, limits.coerce(Float.NaN), 1e-6f)
        assertEquals(0.6f, limits.coerce(Float.POSITIVE_INFINITY), 1e-6f)
    }

    @Test
    fun invertedRangeDoesNotCrash() {
        assertEquals(2f, ZoomLimits(min = 4f, max = 1f).coerce(2f), 1e-6f)
    }
}
