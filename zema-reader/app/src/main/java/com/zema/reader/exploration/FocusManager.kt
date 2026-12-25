package com.zema.reader.exploration

import android.view.accessibility.AccessibilityNodeInfo

/**
 * FocusManager tracks and manages accessibility focus for Zema Reader.
 */
class FocusManager {
    private var focusedNode: AccessibilityNodeInfo? = null

    fun setFocus(node: AccessibilityNodeInfo?) {
        focusedNode?.recycle()
        focusedNode = node
    }

    fun getFocus(): AccessibilityNodeInfo? = focusedNode

    fun clearFocus() {
        focusedNode?.recycle()
        focusedNode = null
    }

    fun moveFocusNext(): AccessibilityNodeInfo? {
        // Traverse to next focusable node
        return focusedNode
    }

    fun moveFocusPrevious(): AccessibilityNodeInfo? {
        return focusedNode
    }
}
