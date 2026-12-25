package com.zema.reader.gestures

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path

/**
 * GestureHandler manages custom gestures for Zema Reader.
 * Supports swipe navigation, double-tap activation, and custom shortcuts.
 */
class GestureHandler(private val service: AccessibilityService) {

    fun performSwipeLeft() {
        val path = Path().apply {
            moveTo(500f, 500f)
            lineTo(100f, 500f)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, 300)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        service.dispatchGesture(gesture, null, null)
    }

    fun performSwipeRight() {
        val path = Path().apply {
            moveTo(100f, 500f)
            lineTo(500f, 500f)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, 300)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        service.dispatchGesture(gesture, null, null)
    }

    fun performSwipeUp() {
        val path = Path().apply {
            moveTo(500f, 800f)
            lineTo(500f, 200f)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, 300)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        service.dispatchGesture(gesture, null, null)
    }

    fun performSwipeDown() {
        val path = Path().apply {
            moveTo(500f, 200f)
            lineTo(500f, 800f)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, 300)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        service.dispatchGesture(gesture, null, null)
    }

    fun performDoubleTap(x: Float, y: Float) {
        val path = Path().apply {
            moveTo(x, y)
        }
        val stroke1 = GestureDescription.StrokeDescription(path, 0, 50)
        val stroke2 = GestureDescription.StrokeDescription(path, 100, 50)
        val gesture = GestureDescription.Builder()
            .addStroke(stroke1)
            .addStroke(stroke2)
            .build()
        service.dispatchGesture(gesture, null, null)
    }
}
