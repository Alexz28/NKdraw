package com.mwprod.nkdraw.camera

/** Rango de zoom que informa la cámara del dispositivo (puede ser menor que 1 en cámaras gran angular). */
data class ZoomLimits(val min: Float, val max: Float) {

    /** Devuelve [ratio] dentro del rango soportado; valores no finitos devuelven el mínimo. */
    fun coerce(ratio: Float): Float {
        val low = minOf(min, max)
        val high = maxOf(min, max)
        if (!ratio.isFinite()) return low
        return ratio.coerceIn(low, high)
    }
}
