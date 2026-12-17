package com.alkaidlab.sunshine.service

import org.junit.Assert.assertEquals
import org.junit.Test

class CaptureGeometryTest {
    @Test fun compatibilityKeepsTheNativePortraitCanvasFull() {
        assertEquals(1, CaptureGeometry.compatibilityTurn(3168, 1440, 1440, 3168, 1, true))
        assertEquals(3, CaptureGeometry.compatibilityTurn(3168, 1440, 1440, 3168, 3, true))
        assertEquals(0, CaptureGeometry.compatibilityTurn(1440, 3168, 1440, 3168, 0, true))
        assertEquals(0, CaptureGeometry.compatibilityTurn(3168, 1440, 1440, 3168, 1, false))
        assertEquals(CaptureGeometry.Viewport(0, 0, 1440, 3168), CaptureGeometry.orientedFit(3168, 1440, 1440, 3168, 1))
    }
    @Test fun bothLandscapeDirectionsInvertTouchRotation() {
        assertEquals(1584f to 720f, CaptureGeometry.mapPosition(720f, 1584f, 3168, 1440, 1440, 3168, 1))
        assertEquals(0f to 1439f, CaptureGeometry.mapPosition(0f, 0f, 3168, 1440, 1440, 3168, 1))
        assertEquals(3167f to 0f, CaptureGeometry.mapPosition(1440f, 3168f, 3168, 1440, 1440, 3168, 1))
        assertEquals(3167f to 0f, CaptureGeometry.mapPosition(0f, 0f, 3168, 1440, 1440, 3168, 3))
        assertEquals(0f to 1439f, CaptureGeometry.mapPosition(1440f, 3168f, 3168, 1440, 1440, 3168, 3))
    }
    @Test fun nativeLandscapeUsesEveryEncoderPixel() {
        assertEquals(CaptureGeometry.Viewport(0, 0, 3168, 1440), CaptureGeometry.fit(3168, 1440, 3168, 1440))
    }
    @Test fun nativePortraitUsesEveryEncoderPixel() {
        assertEquals(CaptureGeometry.Viewport(0, 0, 1440, 3168), CaptureGeometry.fit(1440, 3168, 1440, 3168))
    }
    @Test fun lowResolutionClientDoesNotDetermineTheSourceAspect() {
        assertEquals(CaptureGeometry.Viewport(0, 104, 1920, 872), CaptureGeometry.fit(3168, 1440, 1920, 1080))
        assertEquals(CaptureGeometry.Viewport(0, 69, 1280, 581), CaptureGeometry.fit(3168, 1440, 1280, 720))
    }
    @Test fun differentOrientationsKeepOneCorrectFit() {
        assertEquals(CaptureGeometry.Viewport(1257, 0, 654, 1440), CaptureGeometry.fit(1440, 3168, 3168, 1440))
    }
    @Test fun similarDeviceAspectOnlyNeedsSmallBars() {
        assertEquals(CaptureGeometry.Viewport(16, 0, 3168, 1440), CaptureGeometry.fit(3168, 1440, 3200, 1440))
    }
    @Test fun transposedEngineReportDoesNotShrinkTheLandscapeCanvas() {
        assertEquals(2400 to 1080, CaptureGeometry.logicalSize(1080, 2400, 2400, 1080))
        assertEquals(1600 to 2560, CaptureGeometry.logicalSize(2560, 1600, 1600, 2560))
        assertEquals(2399f, CaptureGeometry.mapPosition(1920f, 1080f, 2400, 1080, 1920, 1080).first, 1f)
        assertEquals(1079f, CaptureGeometry.mapPosition(1920f, 540f, 1080, 2400, 1920, 1080).first, 1f)
    }
    @Test fun unrelatedDisplaySizeStillReplacesTheCanvas() {
        assertEquals(2400 to 1080, CaptureGeometry.logicalSize(2400, 1080, 2400, 1080))
        assertEquals(1920 to 1080, CaptureGeometry.logicalSize(1920, 1080, 1440, 3168))
        assertEquals(1080 to 2400, CaptureGeometry.logicalSize(1080, 2400, 1, 1))
    }
    @Test fun landscapePanelIsNotLeftAtItsNaturalWidth() {
        // Phone rotated to landscape, while getRealSize still reports the natural panel.
        // The stream canvas (1920x1080) is not a transpose of 1080x2400, so logicalSize cannot fix this.
        assertEquals(1080 to 2400, CaptureGeometry.logicalSize(1080, 2400, 1920, 1080))
        assertEquals(2400 to 1080, CaptureGeometry.logicalDisplaySize(1080, 2400, 1, 1080, 2400))
        assertEquals(2400 to 1080, CaptureGeometry.logicalDisplaySize(1080, 2400, 3, 1080, 2400))
        assertEquals(2399f, CaptureGeometry.mapPosition(1920f, 1080f, 2400, 1080, 1920, 1080).first, 1f)
    }
    @Test fun reportedLogicalSizeAndOverridesStayPut() {
        assertEquals(2400 to 1080, CaptureGeometry.logicalDisplaySize(1080, 2400, 1, 2400, 1080))
        assertEquals(1920 to 1080, CaptureGeometry.logicalDisplaySize(1080, 2400, 1, 1920, 1080))
        assertEquals(1600 to 2560, CaptureGeometry.logicalDisplaySize(2560, 1600, 1, 1600, 2560))
        assertEquals(2560 to 1600, CaptureGeometry.logicalDisplaySize(2560, 1600, 0, 2560, 1600))
        assertEquals(1920 to 1080, CaptureGeometry.logicalDisplaySize(1080, 2400, 1, 1080, 1920))
        assertEquals(1080 to 2400, CaptureGeometry.logicalDisplaySize(1080, 2400, 0, 1080, 2400))
    }
    @Test fun touchCoordinatesFollowPortraitAndLandscapeCanvases() {
        assertEquals(720f to 1600f, CaptureGeometry.mapPosition(360f, 640f, 1440, 3200, 720, 1280))
        assertEquals(1600f to 720f, CaptureGeometry.mapPosition(640f, 360f, 3200, 1440, 1280, 720))
        assertEquals(0f to 0f, CaptureGeometry.mapPosition(0f, 0f, 3200, 1440, 1280, 720))
        assertEquals(3199f to 1439f, CaptureGeometry.mapPosition(1280f, 720f, 3200, 1440, 1280, 720))
        assertEquals(1439f to 3199f, CaptureGeometry.mapPosition(720f, 1280f, 1440, 3200, 720, 1280))
    }
}
