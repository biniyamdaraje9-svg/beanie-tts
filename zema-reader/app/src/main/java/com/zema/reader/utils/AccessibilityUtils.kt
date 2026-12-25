package com.zema.reader.utils

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityNodeInfo

object AccessibilityUtils {
    fun getNodeText(node: AccessibilityNodeInfo?): String {
        if (node == null) return ""
        val sb = StringBuilder()
        if (node.text != null) sb.append(node.text)
        if (node.contentDescription != null) {
            if (sb.isNotEmpty()) sb.append(", ")
            sb.append(node.contentDescription)
        }
        return sb.toString()
    }

    fun isEditable(node: AccessibilityNodeInfo?): Boolean {
        return node?.isEditable == true
    }

    fun isClickable(node: AccessibilityNodeInfo?): Boolean {
        return node?.isClickable == true
    }

    fun findNodeByViewId(root: AccessibilityNodeInfo?, viewId: String): AccessibilityNodeInfo? {
        if (root == null) return null
        if (root.viewIdResourceName == viewId) return root
        for (i in 0 until root.childCount) {
            val result = findNodeByViewId(root.getChild(i), viewId)
            if (result != null) return result
        }
        return null
    }
}
