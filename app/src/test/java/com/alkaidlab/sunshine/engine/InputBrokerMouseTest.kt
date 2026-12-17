package com.alkaidlab.sunshine.engine

import android.app.Application
import android.view.InputDevice
import android.view.MotionEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [34])
class InputBrokerMouseTest {
    private val injected = mutableListOf<MotionEvent>()
    private val original = InputBroker.deliverPointer

    @Before fun capturePointer() {
        injected.clear()
        InputBroker.deliverPointer = { injected += it }
        InputBroker.setSourceDisplay(0, 1000, 500)
    }

    @After fun restorePointer() {
        InputBroker.deliverPointer = { it.recycle() }
        InputBroker.mouseButton(1, 0)
        InputBroker.mouseButton(3, 0)
        injected.forEach { it.recycle() }
        injected.clear()
        InputBroker.deliverPointer = original
    }

    private fun discard() {
        injected.forEach { it.recycle() }
        injected.clear()
    }

    @Test fun moveWithoutAButtonInjectsHover() {
        InputBroker.absoluteMouse(100f, 200f, 1000, 500)
        InputBroker.relativeMouse(10, -20)
        val move = injected.single { it.actionMasked == MotionEvent.ACTION_HOVER_MOVE && it.x == 110f }
        assertEquals(InputDevice.SOURCE_MOUSE, move.source)
        assertEquals(MotionEvent.TOOL_TYPE_MOUSE, move.getToolType(0))
        assertEquals(0, move.buttonState)
        assertEquals(180f, move.y, 0f)
        assertEquals(0, injected.count { it.actionMasked == MotionEvent.ACTION_DOWN })
    }

    @Test fun leftButtonIsPrimaryMouseAndDoesNotBlockLaterHover() {
        InputBroker.absoluteMouse(40f, 50f, 1000, 500)
        discard()
        InputBroker.mouseButton(1, 1)
        assertEquals(listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_BUTTON_PRESS), injected.map { it.actionMasked })
        assertEquals(MotionEvent.BUTTON_PRIMARY, injected[0].buttonState)
        assertEquals(MotionEvent.BUTTON_PRIMARY, injected[1].actionButton)
        val downTime = injected[0].downTime
        injected.clear()
        InputBroker.relativeMouse(5, 0)
        assertEquals(MotionEvent.ACTION_MOVE, injected.single().actionMasked)
        assertEquals(MotionEvent.BUTTON_PRIMARY, injected.single().buttonState)
        assertEquals(downTime, injected.single().downTime)
        discard()
        InputBroker.mouseButton(1, 0)
        assertEquals(listOf(MotionEvent.ACTION_BUTTON_RELEASE, MotionEvent.ACTION_UP, MotionEvent.ACTION_HOVER_MOVE), injected.map { it.actionMasked })
        assertEquals(0, injected.last().buttonState)
    }

    @Test fun rightButtonIsSecondaryMouse() {
        InputBroker.absoluteMouse(10f, 20f, 1000, 500)
        discard()
        InputBroker.mouseButton(3, 1)
        assertEquals(listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_BUTTON_PRESS), injected.map { it.actionMasked })
        assertEquals(MotionEvent.BUTTON_SECONDARY, injected[0].buttonState)
        assertEquals(MotionEvent.BUTTON_SECONDARY, injected[1].buttonState)
        assertEquals(MotionEvent.BUTTON_SECONDARY, injected[1].actionButton)
        assertEquals(InputDevice.SOURCE_MOUSE, injected[1].source)
        discard()
        InputBroker.mouseButton(3, 0)
        assertEquals(MotionEvent.BUTTON_SECONDARY, injected[0].actionButton)
        assertEquals(0, injected[1].buttonState)
    }
}
