package com.alkaidlab.sunshine.service

import android.graphics.Point
import android.view.Display

/**
 * Pointer injection and capture must use the display's logical size.
 * [Display.getRealSize] reports the app's max bounds, which stay in the panel's
 * natural orientation while the screen is landscape. That width is about the
 * left half of the picture the stream is showing.
 */
object DisplaySize {
    data class Size(val width: Int, val height: Int, val rotation: Int)

    /** Unsandboxed logical size, or null when the platform hides it. */
    fun raw(display: Display): Size? = fromDisplayOutParam(display) ?: fromDisplayManagerGlobal(display)

    fun read(display: Display): Size? = raw(display) ?: guess(display)

    fun guess(display: Display): Size? {
        val reported = Point()
        @Suppress("DEPRECATION")
        display.getRealSize(reported)
        val mode = try { display.mode } catch (_: Throwable) { null }
        if (reported.x < 1 && reported.y < 1 && (mode == null || mode.physicalWidth < 1 || mode.physicalHeight < 1)) {
            return null
        }
        val logical = CaptureGeometry.logicalDisplaySize(
            mode?.physicalWidth ?: 0, mode?.physicalHeight ?: 0, display.rotation, reported.x, reported.y)
        if (logical.first < 1 || logical.second < 1) return null
        return Size(logical.first, logical.second, display.rotation)
    }

    private fun fromDisplayOutParam(display: Display): Size? {
        return try {
            val type = Class.forName("android.view.DisplayInfo")
            val info = type.getDeclaredConstructor().newInstance()
            val method = Display::class.java.getMethod("getDisplayInfo", type)
            val copied = method.invoke(display, info) as? Boolean ?: return null
            if (!copied) null else sizeOf(type, info)
        } catch (_: Throwable) {
            null
        }
    }

    private fun fromDisplayManagerGlobal(display: Display): Size? {
        return try {
            val globalClass = Class.forName("android.hardware.display.DisplayManagerGlobal")
            val getInstance = globalClass.getDeclaredMethod("getInstance")
            getInstance.isAccessible = true
            val global = getInstance.invoke(null) ?: return null
            val getInfo = globalClass.getDeclaredMethod("getDisplayInfo", Int::class.javaPrimitiveType)
            getInfo.isAccessible = true
            val info = getInfo.invoke(global, display.displayId) ?: return null
            sizeOf(info.javaClass, info)
        } catch (_: Throwable) {
            null
        }
    }

    private fun sizeOf(type: Class<*>, info: Any): Size? {
        val width = type.getField("logicalWidth").getInt(info)
        val height = type.getField("logicalHeight").getInt(info)
        val rotation = type.getField("rotation").getInt(info)
        return if (width > 0 && height > 0) Size(width, height, rotation) else null
    }
}
